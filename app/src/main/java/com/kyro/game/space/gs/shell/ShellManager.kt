package com.kyro.game.space.gs.shell

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.feature.FeatureEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean
import rikka.shizuku.Shizuku

data class CoreStatus(
    val shizukuInstalled: Boolean = false,
    val shizukuRunning: Boolean = false,
    val shizukuGranted: Boolean = false,
    val shizukuUid: Int = -1,
    val shizukuOld: Boolean = false,
    val rootGranted: Boolean = false,
    val rootBusy: Boolean = false,
    val rootDenied: Boolean = false,
    val adbBundled: Boolean = false,
    val adbSerial: String? = null,
    val adbBusy: Boolean = false,
    val adbMessage: String? = null,
    val active: Backend? = null,
    val checking: Boolean = false,
    val activeIsRoot: Boolean = false,
    /** The core the user picked in settings, or null for Auto. Only this one is used when set. */
    val selected: Backend? = null,
    /** A planted LibADB daemon is reachable: LibADB works even with wireless debugging off. */
    val adbDaemonUp: Boolean = false,
) {
    val shizukuReady get() = shizukuRunning && shizukuGranted
    // LibADB is ready either through a live daemon (no debugging needed) or a bundled-adb connection.
    val adbReady get() = adbDaemonUp || (adbSerial != null && adbBundled)
    val adbConnected get() = adbSerial != null
    /** True for a single backend, ignoring the user's choice. */
    fun grantedOf(b: Backend) = when (b) {
        Backend.ROOT -> rootGranted
        Backend.SHIZUKU -> shizukuReady
        Backend.ADB -> adbReady
    }
    /**
     * The gate: a core must be ready before Game Space can run.
     * When the user has picked a specific core, ONLY that core counts — if it is not ready the app
     * stays "no permission" even if another core is granted. The choice is the user's.
     */
    val anyGranted get() = selected?.let { grantedOf(it) } ?: (shizukuReady || rootGranted || adbReady)
    val hasRoot get() = when (selected) {
        Backend.ROOT -> rootGranted
        Backend.SHIZUKU -> shizukuReady && shizukuUid == 0
        Backend.ADB -> false
        null -> rootGranted || (shizukuReady && shizukuUid == 0)
    }
}

object ShellManager {
    private const val SHIZUKU_PKG = "moe.shizuku.privileged.api"
    private const val REQ_SHIZUKU = 7101

    private lateinit var app: Context
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _status = MutableStateFlow(CoreStatus())
    val status: StateFlow<CoreStatus> = _status

    private val lock = Mutex()
    private var shell: Shell? = null

    fun init(ctx: Context) {
        app = ctx.applicationContext
        _status.update { it.copy(adbBundled = AdbManager.binary(app) != null, selected = selectedBackend()) }
        try {
            Shizuku.addBinderReceivedListenerSticky { refreshShizuku(); if (_status.value.shizukuReady) onCoreChanged() }
            Shizuku.addBinderDeadListener { refreshShizuku(); dropShell(Backend.SHIZUKU) }
            Shizuku.addRequestPermissionResultListener { _, _ -> refreshShizuku(); onCoreChanged() }
        } catch (_: Throwable) {
        }
        refreshShizuku()
        scope.launch {
            if (Prefs.rootAllowed) {
                val ok = RootShell.test()
                _status.update { it.copy(rootGranted = ok) }
            }
            // A daemon planted earlier may still be alive (even with wireless debugging now off).
            if (Prefs.adbPaired || Prefs.adbDaemonToken.isNotEmpty()) probeDaemon()
            if (Prefs.adbPaired && _status.value.adbBundled && !_status.value.adbDaemonUp) connectAdb(silent = true)
            onCoreChanged()
        }
    }

    fun refreshShizuku() {
        if (!::app.isInitialized) return
        val installed = try {
            app.packageManager.getPackageInfo(SHIZUKU_PKG, 0); true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
        val running = try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
        val old = running && try {
            Shizuku.isPreV11()
        } catch (_: Throwable) {
            false
        }
        val granted = running && !old && try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
        val uid = if (running) try {
            Shizuku.getUid()
        } catch (_: Throwable) {
            -1
        } else -1
        _status.update {
            it.copy(shizukuInstalled = installed || running, shizukuRunning = running, shizukuGranted = granted, shizukuUid = uid, shizukuOld = old)
        }
    }

    private val rechecking = AtomicBoolean(false)

    /**
     * Re-validates every core when a screen comes back to the foreground: re-reads Shizuku, re-tests root,
     * reconnects LibADB if its connection dropped, and makes sure the active shell really answers.
     * Without this a shell that died while the app was in the background looked "granted" but did nothing.
     */
    fun recheck() {
        if (!::app.isInitialized) return
        refreshShizuku()
        if (!rechecking.compareAndSet(false, true)) return
        scope.launch {
            try {
                _status.update { it.copy(checking = true) }
                if (Prefs.rootAllowed && !_status.value.rootGranted && !_status.value.rootBusy) {
                    val ok = RootShell.test()
                    _status.update { it.copy(rootGranted = ok) }
                }
                if (!probe()) {
                    // The shell is dead or its core went away: drop it and try every core again.
                    lock.withLock { shell?.close(); shell = null }
                    val st = _status.value
                    if (st.adbConnected) _status.update { it.copy(adbSerial = null) }
                    // A planted daemon may still be alive even if the adb connection dropped.
                    if ((Prefs.adbPaired || Prefs.adbDaemonToken.isNotEmpty()) && !st.adbBusy) probeDaemon()
                    if (st.adbBundled && Prefs.adbPaired && !st.adbBusy && !_status.value.adbDaemonUp) {
                        val serial = AdbManager.autoConnect(app, Prefs.adbLastPort)
                        serial?.substringAfterLast(':')?.toIntOrNull()?.let { Prefs.adbLastPort = it }
                        _status.update { it.copy(adbSerial = serial) }
                    }
                    if (Prefs.rootAllowed && st.rootGranted) {
                        _status.update { it.copy(rootGranted = RootShell.test()) }
                    }
                    probe()
                }
                shell()?.let { FeatureEngine.recoverPending(it) }
            } catch (_: Throwable) {
            } finally {
                _status.update { it.copy(checking = false) }
                rechecking.set(false)
            }
        }
    }

    /** True when a shell for a granted core opens and answers a trivial command. */
    private suspend fun probe(): Boolean {
        if (!_status.value.anyGranted) return false
        val sh = shell() ?: return false
        return sh.exec("echo ok", 6_000).out.contains("ok")
    }

    /** Opens Shizuku / Play Store when needed, otherwise shows the Shizuku permission dialog. */
    fun requestShizuku(ctx: Context) {
        refreshShizuku()
        val s = _status.value
        when {
            !s.shizukuInstalled -> openUrl(ctx, "https://play.google.com/store/apps/details?id=$SHIZUKU_PKG")
            !s.shizukuRunning -> {
                val i = ctx.packageManager.getLaunchIntentForPackage(SHIZUKU_PKG)
                if (i != null) ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            !s.shizukuGranted -> try {
                Shizuku.requestPermission(REQ_SHIZUKU)
            } catch (_: Throwable) {
            }
        }
    }

    fun requestRoot() {
        scope.launch {
            _status.update { it.copy(rootBusy = true, rootDenied = false) }
            val ok = RootShell.test()
            Prefs.rootAllowed = ok
            _status.update { it.copy(rootBusy = false, rootGranted = ok, rootDenied = !ok) }
            if (!ok) dropShell(Backend.ROOT)
            onCoreChanged()
        }
    }

    fun connectAdb(silent: Boolean = false) {
        scope.launch {
            _status.update { it.copy(adbBusy = true, adbMessage = if (silent) null else "Connecting…") }
            val serial = AdbManager.autoConnect(app, Prefs.adbLastPort)
            if (serial != null) {
                Prefs.adbPaired = true
                serial.substringAfterLast(':').toIntOrNull()?.let { Prefs.adbLastPort = it }
            }
            _status.update {
                it.copy(
                    adbBusy = false, adbSerial = serial,
                    adbMessage = when {
                        serial != null -> "Connected $serial"
                        silent -> null
                        else -> "Not connected. Enable Wireless debugging and pair first."
                    }
                )
            }
            onCoreChanged()
        }
    }

    fun setAdbMessage(msg: String?, busy: Boolean = false) = _status.update { it.copy(adbMessage = msg, adbBusy = busy) }

    fun disconnectAdb() {
        scope.launch {
            // Stop the daemon too: the user is turning LibADB off on purpose.
            runCatching { com.kyro.game.space.gs.shell.daemon.DaemonManager.stop() }
            _status.value.adbSerial?.let { AdbManager.run(app, 10, "disconnect", it) }
            dropShell(Backend.ADB)
            _status.update { it.copy(adbSerial = null, adbDaemonUp = false, adbMessage = "Disconnected") }
            onCoreChanged()
        }
    }

    private fun granted(b: Backend): Boolean = _status.value.grantedOf(b)

    /** The core the user picked, or null for Auto. */
    fun selectedBackend(): Backend? = when (Prefs.backend) {
        "root" -> Backend.ROOT
        "shizuku" -> Backend.SHIZUKU
        "adb" -> Backend.ADB
        else -> null
    }

    /** Change the chosen core. A specific choice is strict: only that core is used from then on. */
    fun setBackend(v: String) {
        Prefs.backend = v
        _status.update { it.copy(selected = selectedBackend()) }
        onCoreChanged()
    }

    /**
     * Which backends the active shell may use, in order.
     * Auto: whichever is granted (Root › Shizuku › LibADB). A specific choice: only that one.
     */
    private fun order(): List<Backend> {
        val sel = selectedBackend()
        val all = listOf(Backend.ROOT, Backend.SHIZUKU, Backend.ADB)
        return if (sel != null) listOf(sel).filter { granted(it) } else all.filter { granted(it) }
    }

    /** Returns a live shell for the best granted backend (preferred one first), reopening it if it died. */
    suspend fun shell(): Shell? = lock.withLock {
        val wanted = order()
        val cur = shell
        if (cur != null && cur.alive && wanted.firstOrNull() == cur.backend) return cur
        cur?.close(); shell = null
        for (b in wanted) {
            val s = when (b) {
                Backend.ROOT -> RootShell.open()
                Backend.SHIZUKU -> ShizukuShell.open()
                Backend.ADB -> openAdbShell()
            }
            if (s != null) {
                shell = s
                _status.update { it.copy(active = b, activeIsRoot = s.isRoot) }
                return s
            }
        }
        _status.update { it.copy(active = null, activeIsRoot = false) }
        null
    }

    /**
     * Opens the LibADB shell. Prefers a planted daemon (works even with wireless debugging off);
     * otherwise opens a raw `adb shell` and, if enabled, plants the daemon for next time.
     */
    private suspend fun openAdbShell(): Shell? {
        com.kyro.game.space.gs.shell.daemon.DaemonManager.connectExisting()?.let {
            _status.update { s -> s.copy(adbDaemonUp = true) }
            return it
        }
        val serial = _status.value.adbSerial ?: return null
        val raw = AdbManager.openShell(app, serial) ?: return null
        if (Prefs.adbDaemon) {
            com.kyro.game.space.gs.shell.daemon.DaemonManager.ensure(app, raw)?.let { d ->
                raw.close() // the daemon is detached and keeps running without this adb shell
                _status.update { s -> s.copy(adbDaemonUp = true) }
                return d
            }
        }
        return raw
    }

    /** Checks for an already-running daemon so LibADB can be ready before any ADB connection. */
    private suspend fun probeDaemon() {
        if (!Prefs.adbDaemon) return
        val up = com.kyro.game.space.gs.shell.daemon.DaemonManager.pingExisting()
        if (up) Prefs.adbPaired = true
        _status.update { it.copy(adbDaemonUp = up) }
    }

    private val adbAuto = AtomicBoolean(false)

    /**
     * LibADB setup in this order: (1) a daemon planted earlier that still answers, (2) the existing
     * pairing (this app's adb key, already in Paired devices), (3) a new pairing — [onNeedPairing] is
     * called only when the app has no pairing history. Nothing happens when LibADB already works.
     */
    fun autoAdb(onNeedPairing: () -> Unit) {
        if (!::app.isInitialized) return
        val st0 = _status.value
        if (!st0.adbBundled || st0.adbConnected || st0.adbDaemonUp || st0.adbBusy) return
        if (!adbAuto.compareAndSet(false, true)) return
        scope.launch {
            try {
                // 1. The daemon planted earlier (it keeps running until the phone restarts).
                if (Prefs.adbDaemon && Prefs.adbDaemonToken.isNotEmpty()) {
                    _status.update { it.copy(adbBusy = true, adbMessage = "Checking the LibADB daemon…") }
                    if (com.kyro.game.space.gs.shell.daemon.DaemonManager.pingExisting()) {
                        Prefs.adbPaired = true
                        _status.update { it.copy(adbBusy = false, adbDaemonUp = true, adbMessage = "Daemon running") }
                        onCoreChanged()
                        return@launch
                    }
                }
                // 2. The existing pairing: connect with this app's key (works when it is still in Paired devices).
                _status.update { it.copy(adbBusy = true, adbMessage = "Trying the existing pairing…") }
                val serial = AdbManager.autoConnect(app, Prefs.adbLastPort)
                if (serial != null) {
                    Prefs.adbPaired = true
                    serial.substringAfterLast(':').toIntOrNull()?.let { Prefs.adbLastPort = it }
                    _status.update { it.copy(adbBusy = false, adbSerial = serial, adbMessage = "Connected $serial") }
                    onCoreChanged()
                    return@launch
                }
                // 3. A new pairing, only when this app has never paired.
                if (Prefs.adbPaired) {
                    _status.update { it.copy(adbBusy = false, adbMessage = "Paired before. Turn on Wireless debugging, then tap CONNECT.") }
                } else {
                    _status.update { it.copy(adbBusy = false, adbMessage = null) }
                    kotlinx.coroutines.withContext(Dispatchers.Main) { onNeedPairing() }
                }
            } catch (_: Throwable) {
                _status.update { it.copy(adbBusy = false) }
            } finally {
                adbAuto.set(false)
            }
        }
    }

    suspend fun exec(cmd: String, timeoutMs: Long = 15_000): ShellResult =
        shell()?.exec(cmd, timeoutMs) ?: ShellResult(-1, "No core permission available (Shizuku, Root or LibADB)")

    private fun dropShell(b: Backend) {
        scope.launch {
            lock.withLock {
                if (shell?.backend == b) {
                    shell?.close(); shell = null
                    _status.update { it.copy(active = null) }
                }
            }
        }
    }

    /** Called whenever a backend becomes available: picks the shell and restores leftovers from a crash. */
    fun onCoreChanged() {
        scope.launch {
            val sh = shell() ?: return@launch
            FeatureEngine.recoverPending(sh)
        }
    }

    private fun openUrl(ctx: Context, url: String) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Throwable) {
        }
    }
}
