package com.kyro.game.space.gs.service

import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.kyro.game.space.gs.core.AppRepo
import com.kyro.game.space.gs.core.DataUsage
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.core.SessionLog
import com.kyro.game.space.gs.feature.FeatureEngine
import com.kyro.game.space.gs.monitor.StatsMonitor
import com.kyro.game.space.gs.shell.ShellManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Foreground service that owns a game session:
 * applies the selected features, shows the notification (with DISABLE ALL), runs the HUD,
 * watches the game process and restores everything automatically when the game is closed.
 */
class GameBoostService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lifecycle = Mutex()
    private var sessionJob: Job? = null
    private var hud: HudOverlay? = null
    private var floating: FloatingWindow? = null
    private var floatJob: Job? = null
    private var currentPkg: String? = null

    // Live session state, so feature changes made in Game Space apply while the game runs.
    private var liveJob: Job? = null
    private var undoById = LinkedHashMap<String, List<String>>()
    private var appliedNow: List<com.kyro.game.space.gs.feature.AppliedFeature> = emptyList()
    private var sessionSince = 0L
    private var currentLabel = ""
    private var pidExtras: List<String> = emptyList()

    // One sampler per session feeds the HUD, the session report and the heat guard.
    private var statsJob: Job? = null
    private var meter: SessionMeter? = null
    @Volatile private var hot = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val pkg = intent.getStringExtra(EXTRA_PKG) ?: return START_NOT_STICKY
                goForeground(Notifs.preparing(this, AppRepo.label(this, pkg)))
                scope.launch { startSession(pkg) }
            }
            ACTION_STOP -> {
                goForeground(Notifs.preparing(this, "Restoring"))
                scope.launch { stopSession("Disabled", "All features turned off and settings restored.") }
            }
            ACTION_RESTORE -> {
                // From the notification (after the user confirmed): close the game, then revert everything.
                val pkg = currentPkg ?: (BoostSession.state.value as? SessionState.Active)?.pkg
                goForeground(Notifs.preparing(this, "Restoring"))
                scope.launch {
                    if (pkg != null) ShellManager.exec("am force-stop $pkg")
                    stopSession("Restored", "All features reset and the game was closed.")
                }
            }
            else -> {
                // Restarted by the system without a session: clean up and leave.
                goForeground(Notifs.preparing(this, "Restoring"))
                scope.launch { stopSession(null, null) }
            }
        }
        return START_NOT_STICKY
    }

    private fun goForeground(n: android.app.Notification) {
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        ServiceCompat.startForeground(this, Notifs.ID_BOOST, n, type)
    }

    private suspend fun startSession(pkg: String) = lifecycle.withLock {
        if (currentPkg != null) {
            saveReport()?.let { Notifs.report(this, currentLabel, it, null) }
            teardown()
        }
        val label = AppRepo.label(this, pkg)
        BoostSession.set(SessionState.Applying(pkg))
        val sh = ShellManager.shell()
        if (sh == null) {
            BoostSession.set(SessionState.Failed(pkg, "No core permission (Shizuku / Root / LibADB) is available."))
            finish(); return@withLock
        }
        // Leftovers from a previous crash are restored first.
        val leftovers = Prefs.pendingRevert
        if (leftovers.isNotEmpty()) FeatureEngine.revert(sh, leftovers)

        // Usage access lets the session report read the game's data usage (no-op when already granted).
        if (!DataUsage.hasAccess(this)) sh.exec("appops set $packageName GET_USAGE_STATS allow")

        val sel = Prefs.settingsFor(pkg)
        val result = FeatureEngine.apply(this, sh, pkg, sel) { done, total, title ->
            BoostSession.set(SessionState.Applying(pkg, done, total, title.ifBlank { null }))
        }
        currentPkg = pkg
        currentLabel = label
        meter = if (!Prefs.recordSessions.value) null
        else withContext(Dispatchers.IO) { runCatching { SessionMeter(this@GameBoostService, pkg) }.getOrNull() }
        undoById = LinkedHashMap(result.undoById)
        appliedNow = result.applied
        sessionSince = System.currentTimeMillis()
        BoostSession.set(SessionState.Active(pkg, label, appliedNow, sessionSince))
        notifyActive(label, appliedNow)

        // The overlays are built on the main thread: a moment later, once the game is opening, so Game Space's
        // own screen does not stutter right as it hands over to the game.
        delay(600)
        if (currentPkg != pkg) return@withLock
        sel["hud"]?.let { style -> showHud(style == "compact") }
        showFloating(pkg, label)
        statsJob = scope.launch { sampleLoop(pkg, label) }
        sessionJob = scope.launch { watch(pkg, label) }
        liveJob = scope.launch { followChanges(pkg, label, sel) }
        // Turning the floating window on or off in Game Space shows or hides it right away.
        floatJob = scope.launch {
            Prefs.floating.collect { on ->
                if (currentPkg != pkg) return@collect
                if (on && floating == null) showFloating(pkg, label) else if (!on && floating != null) hideFloating()
            }
        }
    }

    /** Applies feature changes made in Game Space (Tuning, Light Texture…) to the running game. */
    @OptIn(kotlinx.coroutines.FlowPreview::class)
    private suspend fun followChanges(pkg: String, label: String, start: Map<String, String>) {
        var last = start
        Prefs.gameSettings
            .map { it[pkg] ?: Prefs.settingsFor(pkg) }
            .distinctUntilChanged()
            .debounce(600)
            .collect { now ->
                if (now == last) return@collect
                lifecycle.withLock {
                    if (currentPkg != pkg) return@withLock
                    val sh = ShellManager.shell() ?: return@withLock
                    // The heat guard's temporary changes are lifted around the update and put back after it.
                    val wasHot = hot
                    if (wasHot) {
                        FeatureEngine.heatOff(this, sh, pkg, last, undoById); hot = false
                    }
                    appliedNow = FeatureEngine.update(this, sh, pkg, last, now, undoById, appliedNow)
                    if (wasHot) {
                        if (now.containsKey("heat_guard") && FeatureEngine.heatOn(sh, undoById)) hot = true
                        else Notifs.cancelHeat(this)
                    }
                    if (last["hud"] != now["hud"]) {
                        hideHud()
                        now["hud"]?.let { showHud(it == "compact") }
                    }
                    last = now
                    BoostSession.set(SessionState.Active(pkg, label, appliedNow, sessionSince))
                    notifyActive(label, appliedNow)
                }
            }
    }

    private fun notifyActive(label: String, applied: List<com.kyro.game.space.gs.feature.AppliedFeature>) {
        val extra = pidExtras + (if (hot) listOf("Heat guard: cooling down at 60 Hz") else emptyList())
        try {
            getSystemService(NotificationManager::class.java).notify(Notifs.ID_BOOST, Notifs.active(this, label, applied, extra))
        } catch (_: SecurityException) {
        }
    }

    /** The in-game bubble and live panel, when turned on and "Display over other apps" is allowed. */
    private suspend fun showFloating(pkg: String, label: String) = withContext(Dispatchers.Main) {
        floating?.hide(); floating = null
        if (!Prefs.floating.value) return@withContext
        val f = FloatingWindow(this@GameBoostService, pkg, label)
        if (f.show()) floating = f
    }

    private suspend fun hideFloating() = withContext(Dispatchers.Main) {
        floating?.hide(); floating = null
        LiveStats.clear()
    }

    private suspend fun showHud(compact: Boolean) = withContext(Dispatchers.Main) {
        val h = HudOverlay(this@GameBoostService, compact)
        if (h.show()) hud = h
    }

    /** Samples the device every second while the HUD is shown, every 3 s otherwise. */
    private suspend fun sampleLoop(pkg: String, label: String) {
        val mon = StatsMonitor(this) { currentPkg }
        try {
            while (kotlinx.coroutines.currentCoroutineContext().isActive) {
                val s = mon.sample()
                hud?.let { h -> withContext(Dispatchers.Main) { h.update(s) } }
                LiveStats.push(s)
                meter?.add(s)
                heatCheck(pkg, label, s.batTemp)
                delay(if (hud != null || LiveStats.fast) 1000 else 3000)
            }
        } finally {
            withContext(kotlinx.coroutines.NonCancellable) { mon.close() }
        }
    }

    /** Heat guard: 60 Hz from [HOT] °C, back to normal at [COOL] °C (or when the guard is turned off). */
    private suspend fun heatCheck(pkg: String, label: String, temp: Float) {
        if (temp <= 0f) return
        val guard = Prefs.settingsFor(pkg).containsKey("heat_guard")
        if (!hot && guard && temp >= HOT) lifecycle.withLock {
            if (currentPkg != pkg) return@withLock
            val sh = ShellManager.shell() ?: return@withLock
            if (FeatureEngine.heatOn(sh, undoById)) {
                hot = true
                meter?.let { it.heatEvents++ }
                Notifs.heat(this, label, temp)
                notifyActive(label, appliedNow)
            }
        } else if (hot && (temp <= COOL || !guard)) lifecycle.withLock {
            if (currentPkg != pkg || !hot) return@withLock
            val sh = ShellManager.shell() ?: return@withLock
            FeatureEngine.heatOff(this, sh, pkg, Prefs.settingsFor(pkg), undoById)
            hot = false
            Notifs.cancelHeat(this)
            notifyActive(label, appliedNow)
        }
    }

    /** Watches the game process; the session ends by itself when the game is closed. */
    private suspend fun watch(pkg: String, label: String) {
        val started = System.currentTimeMillis()
        var seen = false
        var pidApplied = false
        var bgSince = 0L
        var tick = 0
        var unsaved = 0L
        var lastT = System.currentTimeMillis()
        while (scope.isActive) {
            delay(2000)
            tick++
            val now = System.currentTimeMillis()
            if (seen) unsaved += now - lastT
            lastT = now
            if (unsaved >= 30_000) {
                Prefs.addPlaytime(pkg, unsaved); unsaved = 0
            }
            val sh = ShellManager.shell() ?: continue
            val r = sh.exec("pidof $pkg", 5_000)
            val pid = r.out.trim().split(Regex("\\s+")).firstOrNull()?.toIntOrNull()
            when {
                r.ok && pid != null -> {
                    seen = true
                    if (!pidApplied) {
                        pidApplied = true
                        val extra = FeatureEngine.applyPidTweaks(sh, pid, Prefs.settingsFor(pkg))
                        if (extra.isNotEmpty()) {
                            pidExtras = extra
                            notifyActive(label, appliedNow)
                        }
                    }
                }
                r.code == 1 || (r.ok && pid == null) -> {
                    if (seen || System.currentTimeMillis() - started > 30_000) {
                        if (unsaved > 0) Prefs.addPlaytime(pkg, unsaved)
                        stopSession("Game closed • $label", "Game Space turned every feature off and restored your settings.")
                        return
                    }
                }
                // negative codes: shell hiccup, try again next tick
            }
            if (seen && Prefs.autoStopBackground && tick % 2 == 0) {
                val top = sh.exec("dumpsys activity activities | grep -m 1 -E 'topResumedActivity|mResumedActivity'", 5_000).out
                if (top.isNotBlank() && !top.contains(pkg)) {
                    if (bgSince == 0L) bgSince = System.currentTimeMillis()
                    else if (System.currentTimeMillis() - bgSince > 30_000) {
                        stopSession("Game in background • $label", "Features disabled after 30s in the background.")
                        return
                    }
                } else bgSince = 0L
            }
        }
    }

    private suspend fun hideHud() {
        withContext(Dispatchers.Main) { hud?.hide(); hud = null }
    }

    /** Saves the finished session to the report history. Returns it when it was long enough to keep. */
    private suspend fun saveReport(): com.kyro.game.space.gs.core.SessionRecord? {
        val m = meter ?: return null
        meter = null
        val rec = withContext(Dispatchers.IO) { runCatching { m.finish(this@GameBoostService) }.getOrNull() } ?: return null
        if (rec.durationMs < SessionLog.minMs) return null
        SessionLog.add(rec)
        return rec
    }

    private suspend fun teardown() {
        liveJob?.cancel(); liveJob = null
        statsJob?.cancel(); statsJob = null
        if (hot) Notifs.cancelHeat(this)
        hot = false
        hideHud()
        floatJob?.cancel(); floatJob = null
        hideFloating()
        val undo = Prefs.pendingRevert
        if (undo.isNotEmpty()) {
            val sh = ShellManager.shell()
            if (sh != null) FeatureEngine.revert(sh, undo)
        }
        currentPkg = null
        undoById.clear(); appliedNow = emptyList(); pidExtras = emptyList()
    }

    private suspend fun stopSession(title: String?, text: String?) {
        val self = sessionJob
        lifecycle.withLock {
            val label = currentLabel
            val report = saveReport()
            teardown()
            BoostSession.set(SessionState.Idle)
            when {
                report != null -> Notifs.report(this, label, report, text)
                title != null && text != null -> Notifs.done(this, title, text)
            }
            finish()
        }
        if (self != null && self != kotlinx.coroutines.currentCoroutineContext()[Job]) self.cancel()
    }

    private fun finish() {
        if (BoostSession.state.value !is SessionState.Failed) BoostSession.set(SessionState.Idle)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        hud?.hide()
        floating?.hide()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.kyro.game.space.gs.START"
        const val ACTION_STOP = "com.kyro.game.space.gs.STOP"
        const val ACTION_RESTORE = "com.kyro.game.space.gs.RESTORE"
        const val EXTRA_PKG = "pkg"
        const val HOT = 43f
        const val COOL = 40f

        fun start(ctx: Context, pkg: String) {
            ContextCompat.startForegroundService(
                ctx, Intent(ctx, GameBoostService::class.java).setAction(ACTION_START).putExtra(EXTRA_PKG, pkg)
            )
        }

        fun restore(ctx: Context) {
            ctx.startService(Intent(ctx, GameBoostService::class.java).setAction(ACTION_RESTORE))
        }

        fun stop(ctx: Context) {
            ctx.startService(Intent(ctx, GameBoostService::class.java).setAction(ACTION_STOP))
        }
    }
}
