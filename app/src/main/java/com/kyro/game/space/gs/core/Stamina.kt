package com.kyro.game.space.gs.core

import android.content.Context
import android.os.Debug
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.edit
import com.kyro.game.space.BuildConfig
import com.kyro.game.space.data.energy.NoxEnergyManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.security.MessageDigest

/**
 * @param nextInMs time until the daily refill, 0 when the countdown is stopped (stamina at [Stamina.REGEN_CAP] or more).
 * @param locked a reason when stamina is locked by the anti-hack checks, null when it is fine.
 */
data class StaminaInfo(val value: Int, val max: Int, val nextInMs: Long, val fullInMs: Long, val locked: String? = null) {
    val canRun: Boolean get() = locked == null && value >= Stamina.COST
    val full: Boolean get() = value >= max
}

/**
 * Stamina: max 120, every game run costs 60. The countdown refills it once a day, up to 60 only
 * ([REGEN_CAP]); going above 60 (up to 120) is only possible by watching ads. While stamina is at 60 or
 * more the 24-hour countdown is stopped; it starts again from the moment stamina drops below 60.
 *
 * Anti-hack / anti-mod:
 * - The balance lives in Nox's signed energy vault ([NoxEnergyManager]): SHA-256 signature tied to the
 *   device, masked in memory, penalty lock when the stored value is edited.
 * - The regen countdown is signed too, and counts *trusted* time: within one boot it uses the
 *   system uptime clock, which cannot be changed by the user, so moving the date/time forward gives
 *   nothing. Across a reboot the wall clock is only trusted with automatic date & time on.
 * - While a hooking framework (Xposed/LSPosed, Frida, Substrate) or a debugger is attached to the app,
 *   stamina is locked: it cannot be spent, refilled or regenerated.
 */
object Stamina {
    const val MAX = NoxEnergyManager.MAX_ENERGY
    const val COST = 60
    const val REGEN_AMOUNT = 60
    /** The daily refill never takes stamina above this; only ads go higher, up to [MAX]. */
    const val REGEN_CAP = 60
    const val REGEN_MS = 24 * 3_600_000L

    /** Reward for watching an ad (Nox's rewarded ad amount). */
    const val AD_REWARD = NoxEnergyManager.AD_REWARD_ENERGY

    const val LOCK_TAMPER = "tamper"
    const val LOCK_HOOK = "hook"
    /** Waiting a moment for the stamina backup to be checked (see [StaminaMirror]). */
    const val LOCK_SYNC = "sync"

    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO)
    private var syncJob: kotlinx.coroutines.Job? = null
    private var lastMirrored: Pair<Int, Boolean>? = null

    /** Called by [StaminaMirror] once the backup holds [s]. */
    internal fun mirrored(s: StaminaInfo) {
        lastMirrored = s.value to (s.nextInMs > 0)
    }

    private fun coreReady() = try {
        com.kyro.game.space.gs.shell.ShellManager.status.value.anyGranted
    } catch (_: Throwable) {
        false
    }

    /** Checks / updates the stamina backup through the core, in the background. */
    fun requestSync() {
        val ctx = app ?: return
        if (syncJob?.isActive == true) return
        syncJob = scope.launch {
            val sh = com.kyro.game.space.gs.shell.ShellManager.shell() ?: return@launch
            try {
                StaminaMirror.sync(ctx, sh)
            } catch (_: Throwable) {
            }
        }
    }

    private var app: Context? = null

    fun init(ctx: Context) {
        app = ctx.applicationContext
        NoxEnergyManager.init(ctx.applicationContext)
    }

    private val _state = MutableStateFlow(StaminaInfo(0, MAX, 0, 0))
    val state: StateFlow<StaminaInfo> = _state

    @Synchronized
    fun refresh(): StaminaInfo {
        val ctx = app ?: return _state.value
        val lock = lockReason(ctx)
        var v = NoxEnergyManager.getEnergy(ctx)
        val now = Tick.now(ctx)
        val clock = SignedClock.load(ctx)
        var progress = clock?.progress ?: 0L
        when {
            lock != null -> Unit // frozen: nothing is gained while locked
            v >= REGEN_CAP -> progress = 0 // at the daily cap or above (ads): the countdown is stopped
            else -> {
                progress += clock?.let { Tick.trustedDelta(ctx, it, now) } ?: 0L
                if (progress >= REGEN_MS) {
                    // Once a day, back up to 60 at most: a day missed is not made up for.
                    v = NoxEnergyManager.addEnergy(ctx, minOf(REGEN_AMOUNT, REGEN_CAP - v))
                    progress = 0
                }
                if (v >= REGEN_CAP) progress = 0
            }
        }
        SignedClock.save(ctx, progress.coerceIn(0, REGEN_MS), now)
        val shown = v.coerceIn(0, MAX)
        val counting = lock == null && shown < REGEN_CAP
        val next = if (counting) REGEN_MS - progress else 0
        val full = next
        val info = StaminaInfo(shown, MAX, next, full, lock)
        // Keep the backup outside the app data up to date when the balance or the countdown state changes.
        if (lock == null && StaminaMirror.checked(ctx) && lastMirrored != (shown to (next > 0)) && coreReady()) requestSync()
        return info.also { _state.value = it }
    }

    @Synchronized
    fun consume(): Boolean = consume(COST)

    @Synchronized
    fun consume(cost: Int): Boolean {
        val ctx = app ?: return false
        val s = refresh() // brings the countdown up to date first, so a full meter starts it from now
        if (s.locked != null || s.value < cost) return false
        val ok = NoxEnergyManager.consumeEnergy(ctx, cost)
        refresh()
        return ok
    }

    /** Ad reward. Never goes above [MAX]; refused while locked. */
    @Synchronized
    fun add(amount: Int) {
        val ctx = app ?: return
        if (refresh().locked != null) return
        NoxEnergyManager.addEnergy(ctx, amount)
        refresh()
    }

    // ---------------- anti-hack ----------------

    private var hookCheckedAt = 0L
    private var hookFound = false

    private fun lockReason(ctx: Context): String? {
        if (NoxEnergyManager.isTampered.value || NoxEnergyManager.getEnergy(ctx) < 0) return LOCK_TAMPER
        // Right after the app data was cleared (or on the first run) the backup is checked before stamina
        // can be used. Without a core nothing can be played anyway, so this only waits while it is checked.
        if (!StaminaMirror.checked(ctx) && coreReady()) {
            requestSync(); return LOCK_SYNC
        }
        val t = SystemClock.elapsedRealtime()
        if (hookCheckedAt == 0L || t - hookCheckedAt > 30_000) {
            hookFound = Integrity.hooked()
            hookCheckedAt = t
        }
        return if (hookFound) LOCK_HOOK else null
    }

    /** Debugger / hooking frameworks in this app's own process. */
    internal object Integrity {
        private val MARKERS = listOf("frida", "gum-js", "gadget", "libsubstrate", "xposedbridge", "liblspd", "libriru_edxp", "zygisk_lsposed")

        fun hooked(): Boolean {
            if (!BuildConfig.DEBUG && (Debug.isDebuggerConnected() || Debug.waitingForDebugger())) return true
            for (c in listOf("de.robv.android.xposed.XposedBridge", "com.saurik.substrate.MS")) {
                try {
                    Class.forName(c, false, Stamina::class.java.classLoader); return true
                } catch (_: Throwable) {
                }
            }
            if (Throwable().stackTrace.any { it.className.startsWith("de.robv.android.xposed") }) return true
            return try {
                File("/proc/self/maps").useLines { lines -> lines.any { l -> MARKERS.any { l.contains(it, ignoreCase = true) } } }
            } catch (_: Throwable) {
                false
            }
        }
    }

    // ---------------- trusted time ----------------

    data class Clock(val progress: Long, val wall: Long, val elapsed: Long, val boot: Int)

    object Tick {
        fun now(ctx: Context) = Clock(0, System.currentTimeMillis(), SystemClock.elapsedRealtime(), bootCount(ctx))

        private fun bootCount(ctx: Context) = try {
            Settings.Global.getInt(ctx.contentResolver, Settings.Global.BOOT_COUNT, -1)
        } catch (_: Throwable) {
            -1
        }

        private fun autoTime(ctx: Context) = try {
            Settings.Global.getInt(ctx.contentResolver, Settings.Global.AUTO_TIME, 0) == 1
        } catch (_: Throwable) {
            false
        }

        /** Real time passed since [last]; changing the phone's date or time does not count. */
        fun trustedDelta(ctx: Context, last: Clock, now: Clock): Long {
            val sameBoot = now.elapsed >= last.elapsed && (now.boot < 0 || last.boot < 0 || now.boot == last.boot)
            if (sameBoot) return now.elapsed - last.elapsed
            val wall = now.wall - last.wall
            return if (autoTime(ctx) && wall > 0) wall.coerceAtMost(2 * REGEN_MS) else 0
        }
    }

    /** The countdown, signed like the energy vault. An edited or missing record restarts the countdown. */
    internal object SignedClock {
        private const val PREFS = "nox_secure_clock"
        private const val SALT = "NOX_STAMINA_CLOCK_v2_12h"

        fun load(ctx: Context): Clock? {
            val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (!p.contains("s")) return null
            val c = Clock(p.getLong("p", 0), p.getLong("w", 0), p.getLong("e", 0), p.getInt("b", -1))
            return if (p.getString("s", "") == sign(ctx, c)) c else null
        }

        fun save(ctx: Context, progress: Long, now: Clock) {
            val c = now.copy(progress = progress)
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
                putLong("p", c.progress); putLong("w", c.wall); putLong("e", c.elapsed); putInt("b", c.boot)
                putString("s", sign(ctx, c))
            }
        }

        private fun sign(ctx: Context, c: Clock): String {
            val id = try {
                Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID)
            } catch (_: Throwable) {
                null
            } ?: "nox"
            val md = MessageDigest.getInstance("SHA-256")
            return md.digest("$SALT:${c.progress}:${c.wall}:${c.elapsed}:${c.boot}:$id".toByteArray()).joinToString("") { "%02x".format(it) }
        }
    }

    fun fmt(ms: Long): String {
        val total = ms / 1000
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return if (h > 0) "%dh %02dm".format(h, m) else "%02d:%02d".format(m, s)
    }
}
