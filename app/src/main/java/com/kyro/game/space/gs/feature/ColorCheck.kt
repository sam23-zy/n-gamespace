package com.kyro.game.space.gs.feature

import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.service.BoostSession
import com.kyro.game.space.gs.shell.ShellManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Settings › Color check: which ways of changing the screen colors this phone allows. Only neutral
 * values are sent (an identity matrix, saturation 1.0), so the screen does not change while it runs.
 */
object ColorCheck {
    /** [ok]: works (true), refused (false) or not tested (null). */
    data class Probe(val name: String, val ok: Boolean?, val note: String)
    data class Result(val probes: List<Probe>, val details: String)

    private val VENDOR = Regex("color|saturat|contrast|screen_optimize|screen_paper|vivid|hdr|sharp|gamut|tone", RegexOption.IGNORE_CASE)

    suspend fun run(): Result? = withContext(Dispatchers.IO) {
        val sh = ShellManager.shell() ?: return@withContext null
        val probes = ArrayList<Probe>()
        val log = StringBuilder("NOX color details • ${com.kyro.game.space.BuildConfig.VERSION_NAME} • core ${ShellManager.status.value.active}\n")
        suspend fun ex(name: String, cmd: String): String {
            val r = sh.exec(cmd, 10_000)
            log.append("\n== ").append(name).append("\n[exit ${r.code}] ").append(r.out.trim().take(3_000)).append('\n')
            return r.out
        }
        ex("device", "getprop ro.product.manufacturer; getprop ro.product.model; getprop ro.build.version.release; getprop ro.build.version.sdk; getprop ro.build.display.id")

        // 1. Color matrix: full grading. Not tested while a game session runs, so its filter is left alone.
        if (BoostSession.isRunning) probes += Probe("Color matrix (full grading)", null, "Not tested while a game session runs")
        else {
            val out = ex("color matrix", ColorGrade.command(ColorGrade.Grade()))
            ex("color matrix off", ColorGrade.OFF)
            val ok = !ColorGrade.refused(out)
            Prefs.setColorSupport(if (ok) Prefs.COLOR_FULL else Prefs.COLOR_BLOCKED)
            probes += Probe("Color matrix (full grading)", ok, if (ok) "Working" else "Blocked by Android on this phone")
        }
        // 2. Saturation only.
        val sat = ex("saturation", "service call SurfaceFlinger 1022 f 1.0")
        probes += (!ColorGrade.refused(sat)).let { Probe("Saturation", it, if (it) "Working" else "Blocked by Android on this phone") }
        // 3. Color mode (Natural / Vivid / Saturated): a normal Android setting.
        val mode = ex("color mode", "settings get system display_color_mode; dumpsys display 2>/dev/null | grep -i -m 4 'colormode'")
        val modeOk = !mode.contains("Exception") && !mode.contains("denied", true)
        probes += Probe("Color mode", modeOk, if (modeOk) "Available • the screen decides which modes it shows" else "Not available")
        // 4. Night light (warm screen).
        val night = ex("night light", "settings get secure night_display_activated; dumpsys color_display 2>&1 | head -n 25")
        val nightOk = night.contains("night", true) && !night.contains("Can't find service", true)
        probes += Probe("Night light (warm screen)", nightOk, if (nightOk) "Available" else "Not found on this phone")
        // 5. The phone maker's own color settings, listed for the details.
        val all = ex(
            "phone color settings",
            "for n in system secure global; do settings list \$n 2>/dev/null | sed \"s/^/\$n: /\"; done | grep -i -E '${VENDOR.pattern}' | head -n 40",
        )
        val n = all.lines().count { it.isNotBlank() && it.contains(':') }
        probes += Probe("Phone color settings", n > 0, if (n > 0) "{0} found • in Copy details".replace("{0}", "$n") else "None found")
        Result(probes, log.toString())
    }
}
