package com.kyro.game.space.gs.monitor

import android.view.SurfaceControlFpsListener
import java.io.File

/**
 * Small helper run by `app_process` as the shell (or root) user, through the active core.
 * It registers a SurfaceFlinger FPS listener on the game's task, the same source Android's own
 * game dashboard uses, and keeps the latest value in a file: "<epoch ms> <fps>".
 *
 * It stops by itself when the app stops touching the `.alive` file (session over, app killed),
 * so it can never be left running.
 *
 * args: taskId, output file
 */
object FpsHelper {
    const val NICE_NAME = "nox_fps"
    const val OUT = "/data/local/tmp/nox_fps"
    const val ALIVE = "$OUT.alive"
    private const val IDLE_MS = 20_000L

    @JvmStatic
    fun main(args: Array<String>) {
        val out = File(args.getOrNull(1) ?: OUT)
        val alive = File(out.path + ".alive")
        try {
            val task = args[0].toInt()
            val listener = object : SurfaceControlFpsListener() {
                override fun onFpsReported(fps: Float) {
                    write(out, "${System.currentTimeMillis()} $fps")
                }
            }
            listener.register(task)
            write(out, "READY ${System.currentTimeMillis()}")
            while (System.currentTimeMillis() - alive.lastModified() < IDLE_MS) Thread.sleep(2_000)
            listener.unregister()
        } catch (t: Throwable) {
            write(out, "ERR ${t.javaClass.simpleName}: ${t.message}")
        }
        System.exit(0)
    }

    private fun write(f: File, s: String) {
        try {
            val tmp = File(f.path + ".tmp")
            tmp.writeText(s)
            tmp.renameTo(f)
        } catch (_: Throwable) {
        }
    }

    /** Shell command that starts the helper for [taskId], detached, replacing any older one. */
    fun launchCommand(apkPath: String, taskId: Int): String {
        val cp = "CLASSPATH='" + apkPath.replace("'", "'\\''") + "'"
        val proc = "/system/bin/app_process /system/bin --nice-name=$NICE_NAME ${FpsHelper::class.java.name} $taskId $OUT"
        return "pkill $NICE_NAME 2>/dev/null; rm -f $OUT; touch $ALIVE; ($cp nohup $proc >/dev/null 2>&1 &); echo OK"
    }

    const val STOP = "rm -f $ALIVE; pkill $NICE_NAME 2>/dev/null; rm -f $OUT"

    /** Task id of [pkg] from `am stack list` or `dumpsys activity recents` output. */
    fun taskIdOf(out: String, pkg: String): Int? {
        val p = Regex.escape(pkg)
        Regex("taskId=(\\d+):\\s*$p/").find(out)?.let { return it.groupValues[1].toInt() }
        return Regex("#(\\d+) type=\\w+ [AI]=(?:\\d+:)?$p[ /}]").find(out)?.groupValues?.get(1)?.toInt()
    }

    /**
     * Reads the helper's file. Returns the FPS, or null when there is no fresh value.
     * [state] tells why: "ok", "wait" (started, no report yet), "stale", "err: …".
     */
    fun parse(text: String, now: Long): Pair<Int?, String> {
        val t = text.trim()
        if (t.isEmpty()) return null to "wait"
        if (t.startsWith("ERR")) return null to "err: " + t.removePrefix("ERR").trim()
        if (t.startsWith("READY")) return null to "wait"
        val parts = t.split(Regex("\\s+"))
        val at = parts.getOrNull(0)?.toLongOrNull() ?: return null to "wait"
        val fps = parts.getOrNull(1)?.toFloatOrNull() ?: return null to "wait"
        if (now - at > 4_000) return null to "stale"
        return Math.round(fps).coerceIn(0, 240) to "ok"
    }
}
