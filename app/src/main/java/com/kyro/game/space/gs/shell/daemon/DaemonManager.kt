package com.kyro.game.space.gs.shell.daemon

import android.content.Context
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.shell.Shell
import kotlinx.coroutines.delay
import java.security.SecureRandom

/**
 * Keeps the LibADB daemon running and hands out a connection to it.
 *
 * The daemon is planted once, through an open ADB (wireless debugging) shell. After that the app
 * talks to it directly over localhost, so it keeps working even when wireless debugging is turned
 * off — until the phone reboots, when it has to be planted again. Everything here is best-effort:
 * if the daemon cannot be planted or reached, callers fall back to a plain `adb shell`.
 */
object DaemonManager {

    /** A connection to a daemon that is already running, or null if none answers. */
    suspend fun connectExisting(): Shell? {
        if (!Prefs.adbDaemon) return null
        val token = Prefs.adbDaemonToken
        val port = Prefs.adbDaemonPort
        if (token.isEmpty() || port == 0) return null
        return DaemonShell.connect(port, token)
    }

    /** True if a daemon is already running and answering. Opens and closes a probe connection. */
    suspend fun pingExisting(): Boolean {
        val s = connectExisting() ?: return false
        s.close()
        return true
    }

    /**
     * Returns a daemon connection, planting the daemon through [adbShell] first if needed.
     * Falls back to null (caller uses the raw adb shell) when the daemon cannot be reached.
     */
    suspend fun ensure(ctx: Context, adbShell: Shell): Shell? {
        if (!Prefs.adbDaemon) return null
        connectExisting()?.let { return it }

        val apk = ctx.applicationInfo.sourceDir ?: return null
        val token = Prefs.adbDaemonToken.ifEmpty { newToken().also { Prefs.adbDaemonToken = it } }
        val port = Prefs.adbDaemonPort.takeIf { it in 1024..65535 } ?: newPort().also { Prefs.adbDaemonPort = it }

        val r = adbShell.exec(DaemonProtocol.launchCommand(apk, token, port), 12_000)
        if (!r.out.contains("NOXD_LAUNCHED")) return null
        // Give app_process a moment to start and bind the port, then connect.
        repeat(12) {
            delay(400)
            DaemonShell.connect(port, token)?.let { return it }
        }
        return null
    }

    /** Stops the running daemon, if we can reach it (used when the user disconnects LibADB). */
    suspend fun stop() {
        (connectExisting() as? DaemonShell)?.stopDaemon()
    }

    private fun newToken(): String {
        val b = ByteArray(16); SecureRandom().nextBytes(b)
        return b.joinToString("") { "%02x".format(it) }
    }

    /** A stable-per-install high port, away from the common ranges. */
    private fun newPort(): Int = 28000 + SecureRandom().nextInt(20000)
}
