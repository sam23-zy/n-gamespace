package com.kyro.game.space.gs.shell.daemon

import java.util.Base64

/**
 * The tiny line protocol between the app and the LibADB daemon, over a localhost TCP socket.
 *
 * Handshake : the client's first line is the shared token. The server replies "OK" or "ERR".
 * Request   : "EXEC <timeoutMs> <base64(command)>", or "PING", or "STOP".
 * Response  : "OK <exitCode> <base64(output)>" for EXEC/PING, or "ERR <base64(message)>".
 *
 * Base64 keeps commands and output on a single line (no newline/space trouble) and never touches
 * disk. The token stops any other app on the device from using the daemon's shell access.
 *
 * This file has no Android dependencies on purpose: the server half runs under `app_process`.
 */
object DaemonProtocol {
    const val NICE_NAME = "nox_gs_daemon"
    const val DAEMON_CLASS = "com.kyro.game.space.gs.shell.daemon.NoxDaemon"

    const val OK = "OK"
    const val ERR = "ERR"
    const val EXEC = "EXEC"
    const val PING = "PING"
    const val STOP = "STOP"

    fun enc(s: String): String = Base64.getEncoder().encodeToString(s.toByteArray(Charsets.UTF_8))
    fun dec(s: String): String = String(Base64.getDecoder().decode(s), Charsets.UTF_8)

    /** The command the app runs through the ADB shell to plant the daemon, detached from the shell. */
    fun launchCommand(apkPath: String, token: String, port: Int): String {
        // CLASSPATH points at the app's own apk so app_process can load the daemon class.
        // nohup + background + full fd redirect so it survives the adb shell closing.
        val cp = "CLASSPATH=${shq(apkPath)}"
        val proc = "/system/bin/app_process /system/bin --nice-name=$NICE_NAME $DAEMON_CLASS ${shq(token)} $port"
        return "($cp nohup $proc >/dev/null 2>&1 &) ; echo NOXD_LAUNCHED"
    }

    private fun shq(s: String): String = "'" + s.replace("'", "'\\''") + "'"
}
