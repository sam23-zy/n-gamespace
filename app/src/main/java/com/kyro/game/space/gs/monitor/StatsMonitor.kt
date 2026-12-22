package com.kyro.game.space.gs.monitor

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.kyro.game.space.gs.shell.ShellManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

data class Stats(
    val fps: Int? = null,
    val cpu: Int? = null,
    val cpuMhz: Int? = null,
    val gpu: Int? = null,
    val gpuMhz: Int? = null,
    val ramPct: Int = 0,
    val ramUsedMb: Long = 0,
    val ramTotalMb: Long = 0,
    val battery: Int = 0,
    val batTemp: Float = 0f,
    val cpuTemp: Float? = null,
    val currentMa: Int? = null,
    val voltage: Float = 0f,
    val charging: Boolean = false,
    val ping: Int? = null,
    val cpuMaxMhz: Int? = null,
    val health: String = "—",
    val plugged: String? = null,
    val remainingMin: Int? = null,
    val chargeWatts: Float? = null,
    /** True when the phone does not let us read GPU load (checked for a few seconds with a core). */
    val gpuHidden: Boolean = false,
    /** Refresh rate the screen runs at right now (Hz). */
    val screenHz: Int? = null,
) {
    /**
     * Game readiness score 0–100, from what slows a game down right now: heat (40 %), free RAM (25 %),
     * CPU load (20 %) and battery level (15 %). 100 = cool, free and ready; under 50 = expect drops.
     */
    val score: Int
        get() = scoreOf(cpuTemp ?: batTemp, ramPct, cpu, battery, charging)
}

internal fun scoreOf(temp: Float, ramPct: Int, cpu: Int?, battery: Int, charging: Boolean): Int {
    fun lin(v: Float, good: Float, bad: Float) = ((bad - v) / (bad - good)).coerceIn(0f, 1f)
    val heat = if (temp <= 0f) 1f else lin(temp, 36f, 48f)
    val ram = lin(ramPct.toFloat(), 60f, 95f)
    val load = cpu?.let { lin(it.toFloat(), 50f, 100f) } ?: 1f
    val bat = if (charging) 1f else lin(battery.toFloat(), 30f, 5f)
    return Math.round(100f * (0.40f * heat + 0.25f * ram + 0.20f * load + 0.15f * bat)).coerceIn(0, 100)
}

/** Collects live device stats. One shell round-trip per sample keeps the overhead tiny. */
class StatsMonitor(private val ctx: Context, private val focus: () -> String? = { null }) {
    private var gpuMisses = 0
    private var sfBroken = false
    private var sfSame = 0
    private var layer: String? = null
    private var layerPkg: String? = null
    private var layerAge = 0
    private var lastFrames = -1L
    private var lastFramesT = 0L
    private var lastIdle = 0L
    private var lastTotal = 0L
    private var tick = 0
    private var lastPing: Int? = null
    private var last = Stats()

    suspend fun sample(): Stats = withContext(Dispatchers.IO) {
        tick++
        val am = ctx.getSystemService(ActivityManager::class.java)
        val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        val bm = ctx.getSystemService(BatteryManager::class.java)
        val bi = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val temp = (bi?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val volt = (bi?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0) / 1000f
        val status = bi?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val health = when (bi?.getIntExtra(BatteryManager.EXTRA_HEALTH, 0)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Failure"
            else -> "—"
        }
        val plugged = when (bi?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            8 -> "Dock"
            else -> null
        }
        val curRaw = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val currentMa = if (curRaw == Int.MIN_VALUE || curRaw == 0) null
        else (if (kotlin.math.abs(curRaw) > 20_000) curRaw / 1000 else curRaw)

        var fps: Int? = null
        var cpu: Int? = null
        var gpu: Int? = null
        var gpuMhz: Int? = null
        var cpuTemp: Float? = null
        var cpuMhz: Int? = readCpuFreqDirect()

        val st = ShellManager.status.value
        if (st.anyGranted) {
            val r = ShellManager.exec(PROBE, 4_000)
            if (r.code >= 0) {
                val parts = (r.out + "\n").split("#--#")
                // 0: SurfaceFlinger page-flip counter (code 1013). Some ROMs answer with an error or a frozen value:
                // then the frame timestamps of the focused layer are used instead.
                val sf = parts.getOrNull(0).orEmpty()
                val frames = if (sfBroken || sf.contains("Error", true)) null
                else Regex("Parcel\\(\\s*([0-9a-fA-F]{8})[\\s')]").find(sf)?.groupValues?.get(1)?.toLongOrNull(16)?.takeIf { it > 0 }
                if (frames != null) {
                    val now = System.nanoTime()
                    if (lastFrames >= 0 && frames >= lastFrames) {
                        val dt = (now - lastFramesT) / 1e9
                        if (dt > 0.2) fps = ((frames - lastFrames) / dt).toInt().coerceIn(0, 240)
                    }
                    sfSame = if (frames == lastFrames) sfSame + 1 else 0
                    if (sfSame >= 5) sfBroken = latencyFps() != null
                    lastFrames = frames; lastFramesT = now
                } else {
                    if (!sfBroken && tick > 1) sfBroken = true
                    fps = fallbackFps()
                }
                // 1: /proc/stat
                parts.getOrNull(1)?.trim()?.split(Regex("\\s+"))?.drop(1)?.mapNotNull { it.toLongOrNull() }?.let { v ->
                    if (v.size >= 4) {
                        val idle = v[3] + (v.getOrNull(4) ?: 0)
                        val total = v.sum()
                        if (lastTotal > 0 && total > lastTotal) cpu = (100 * (1 - (idle - lastIdle).toDouble() / (total - lastTotal))).toInt().coerceIn(0, 100)
                        lastIdle = idle; lastTotal = total
                    }
                }
                // 2: GPU busy (Adreno / Mali / Exynos / MediaTek / devfreq), tagged lines
                gpu = parseGpu(parts.getOrNull(2).orEmpty())
                // 3: GPU clock
                parts.getOrNull(3)?.lines()?.firstNotNullOfOrNull { Regex("^\\s*(\\d+)").find(it)?.groupValues?.get(1)?.toLongOrNull()?.takeIf { v -> v > 0 } }?.let {
                    gpuMhz = (if (it > 10_000_000) it / 1_000_000 else if (it > 10_000) it / 1000 else it).toInt()
                }
                // 4: CPU freqs
                parts.getOrNull(4)?.lines()?.mapNotNull { it.trim().toLongOrNull() }?.maxOrNull()?.let { cpuMhz = (it / 1000).toInt() }
                // 5: CPU temp
                parts.getOrNull(5)?.lines()?.mapNotNull { it.trim().toLongOrNull() }?.filter { it in 1..200_000 }?.maxOrNull()?.let {
                    cpuTemp = if (it > 1000) it / 1000f else it.toFloat()
                }
            }
        }

        if (gpu == null) gpu = readGpuDirect()
        if (gpu == null && st.anyGranted) gpuMisses++ else if (gpu != null) gpuMisses = 0
        if (tick % 3 == 1) lastPing = ping()

        // Time remaining: discharge estimate from the charge counter, or Android's charge-time estimate.
        val counter = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) // µAh
        val remaining = when {
            charging && android.os.Build.VERSION.SDK_INT >= 28 ->
                bm.computeChargeTimeRemaining().takeIf { it > 0 }?.let { (it / 60000).toInt() }
            !charging && currentMa != null && kotlin.math.abs(currentMa) > 50 && counter > 0 && counter != Int.MIN_VALUE ->
                (counter / 1000.0 / kotlin.math.abs(currentMa) * 60).toInt().coerceAtMost(48 * 60)
            else -> null
        }
        val watts = if (charging && currentMa != null) kotlin.math.abs(currentMa) / 1000f * volt else null

        Stats(
            fps = fps ?: last.fps.takeIf { lastFrames >= 0 },
            cpu = cpu ?: last.cpu,
            cpuMhz = cpuMhz,
            gpu = gpu,
            gpuMhz = gpuMhz,
            ramPct = (100 * (mi.totalMem - mi.availMem) / mi.totalMem.coerceAtLeast(1)).toInt(),
            ramUsedMb = (mi.totalMem - mi.availMem) / 1048576,
            ramTotalMb = mi.totalMem / 1048576,
            battery = level,
            batTemp = temp,
            cpuTemp = cpuTemp,
            currentMa = currentMa,
            voltage = volt,
            charging = charging,
            ping = lastPing,
            cpuMaxMhz = cpuMax,
            health = health,
            plugged = plugged,
            remainingMin = remaining,
            chargeWatts = watts,
            gpuHidden = gpu == null && gpuMisses >= 3,
            screenHz = try {
                ctx.getSystemService(android.hardware.display.DisplayManager::class.java)
                    .getDisplay(android.view.Display.DEFAULT_DISPLAY)?.refreshRate?.let { Math.round(it) }
            } catch (_: Throwable) {
                null
            },
        ).also { last = it }
    }

    /** First usable GPU load from the tagged probe output: P = percent file, B = kgsl "busy total", L = devfreq "45@…Hz". */
    private fun parseGpu(out: String): Int? {
        val lines = out.lines().map { it.trim() }
        fun firstInt(t: String) = Regex("(\\d+)").find(t)?.groupValues?.get(1)?.toIntOrNull()
        lines.filter { it.startsWith("P ") }.firstNotNullOfOrNull { firstInt(it.substring(2))?.takeIf { v -> v in 0..100 } }?.let { return it }
        lines.firstOrNull { it.startsWith("B ") }?.substring(2)?.trim()?.split(Regex("\\s+"))?.mapNotNull { it.toLongOrNull() }?.let { v ->
            if (v.size >= 2 && v[1] > 0) return (v[0] * 100 / v[1]).toInt().coerceIn(0, 100)
        }
        return lines.filter { it.startsWith("L ") }.firstNotNullOfOrNull { firstInt(it.substring(2))?.takeIf { v -> v in 0..100 } }
    }

    /** Some phones let any app read the GPU load: no core needed then. */
    private fun readGpuDirect(): Int? = try {
        GPU_FILES.firstNotNullOfOrNull { p ->
            File(p).takeIf { it.canRead() }?.readText()?.let { Regex("(\\d+)").find(it)?.groupValues?.get(1)?.toIntOrNull()?.takeIf { v -> v in 0..100 } }
        }
    } catch (_: Throwable) {
        null
    }

    /** A fallback FPS source and how often in a row it gave nothing. */
    private class Src(val name: String, val retryEvery: Int, val run: suspend () -> Int?) { var miss = 0 }

    private val sources = listOf(
        Src("timeline", 3) { timelineFps() },   // Android 12+ FrameTimeline: works where the others are locked (Android 17)
        Src("latency", 30) { latencyFps() },
        Src("timestats", 30) { timeStatsFps() },
    )
    private var current: Src? = null

    /**
     * When the page-flip counter does not work. The SurfaceFlinger FPS listener first (exact, cheap),
     * then the first source that answers is kept; one that keeps failing is only retried now and then,
     * so each sample stays cheap.
     */
    private suspend fun fallbackFps(): Int? {
        if (flState != FL_DEAD) {
            val f = listenerFps()
            if (flState == FL_OK) return f
        }
        current?.let { s ->
            val f = s.run()
            if (f != null) { s.miss = 0; return f }
            if (++s.miss < 10) return null
            current = null
        }
        for (s in sources) {
            if (s.miss >= 4 && tick % s.retryEvery != 0) continue
            val f = s.run()
            if (f != null) { s.miss = 0; current = s; return f }
            s.miss++
        }
        return null
    }

    private var tlPkg: String? = null
    private var tlPids: Set<Int> = emptySet()
    private var tlAge = 0
    private var tlSeen = false
    private var tlLastHash = 0

    /**
     * FPS from SurfaceFlinger's FrameTimeline (`--frametimeline -all`): the frames of the game's
     * process (by pid) that were really presented, over the last ~128 display frames.
     */
    private suspend fun timelineFps(): Int? {
        val pkg = focus() ?: ctx.packageName
        if (tlPkg != pkg || tlAge++ > 20 || tlPids.isEmpty()) {
            if (tlPkg != pkg) tlSeen = false
            tlAge = 0; tlPkg = pkg
            tlPids = ShellManager.exec("pidof $pkg", 3_000).out.trim().split(Regex("\\s+")).mapNotNull { it.toIntOrNull() }.toSet()
            if (pkg == ctx.packageName) tlPids = tlPids + android.os.Process.myPid()
        }
        val t0 = System.currentTimeMillis()
        val r = ShellManager.exec(
            "dumpsys SurfaceFlinger --frametimeline -all 2>/dev/null | grep -E '^ *(Layer - |Owner Pid|Present State|Actual)'", 8_000,
        )
        val ms = System.currentTimeMillis() - t0
        val t = timelineFrames(r.out, tlPids, pkg)
        val fps = when {
            t == null -> null
            // The game has drawn before but has no frame in the window now: it is paused or in the background.
            !t.found -> if (tlSeen) 0 else null
            else -> {
                tlSeen = true
                // The very same dump as last time: nothing at all was drawn in between.
                val h = r.out.hashCode()
                val same = h == tlLastHash
                tlLastHash = h
                if (same) 0 else t.fps
            }
        }
        logTimeline(
            "$pkg pids=${tlPids.joinToString(",")} exit=${r.code} ${ms}ms ${r.out.length}ch " +
                timelineSummary(r.out, tlPids) + " -> ${fps ?: "null"}",
            fail = fps == null, raw = r.out,
        )
        return fps
    }

    private var flPkg: String? = null
    private var flState = FL_NEW
    private var flTries = 0

    /**
     * FPS from the SurfaceFlinger FPS listener, through [FpsHelper] started with the active core.
     * [taskId] is given by the FPS check (NOX's own task); in game it is looked up from the package.
     */
    private suspend fun listenerFps(taskId: Int? = null): Int? {
        if (android.os.Build.VERSION.SDK_INT < 31) { flState = FL_DEAD; return null }
        val pkg = focus() ?: ctx.packageName
        if (flPkg != pkg) {
            flPkg = pkg; flState = FL_NEW; flTries = 0
            val task = taskId ?: FpsHelper.taskIdOf(
                ShellManager.exec("am stack list 2>/dev/null; dumpsys activity recents 2>/dev/null | grep 'Task{'", 6_000).out, pkg,
            )
            if (task == null) { flPkg = null; return null }
            ShellManager.exec(FpsHelper.launchCommand(ctx.applicationInfo.sourceDir, task), 6_000)
            flStarted = true
            return null
        }
        val r = ShellManager.exec("touch ${FpsHelper.ALIVE}; cat ${FpsHelper.OUT} 2>/dev/null", 3_000)
        val (fps, state) = FpsHelper.parse(r.out, System.currentTimeMillis())
        flNote = state
        flStale = if (state == "stale") flStale + 1 else 0
        if (flStale >= 15) { flStale = 0; flPkg = null } // game restarted in a new task: start over
        when {
            state == "ok" -> flState = FL_OK
            state.startsWith("err") -> flState = FL_DEAD
            flState == FL_NEW && ++flTries > 8 -> flState = FL_DEAD // never answered
        }
        return fps
    }

    private var flStarted = false
    private var flStale = 0
    private var flNote = ""

    private var tsOn = false
    private var tsLayer: String? = null
    private var tsLast = -1L
    private var tsLastT = 0L

    /**
     * FPS from SurfaceFlinger TimeStats: the frame count of the game's layer, read every sample; the
     * difference over time is the frame rate. Only for a game session (never for NOX's own screens).
     * Turned off again by [close].
     */
    private suspend fun timeStatsFps(): Int? {
        val pkg = focus() ?: return null
        if (!tsOn) {
            ShellManager.exec("dumpsys SurfaceFlinger --timestats -enable", 4_000)
            tsOn = true
        }
        val r = ShellManager.exec("dumpsys SurfaceFlinger --timestats -dump -maxlayers 12", 4_000)
        val now = System.nanoTime()
        val (name, n) = timeStatsFrames(r.out, pkg) ?: run { tsLast = -1; return null }
        var fps: Int? = null
        if (tsLast >= 0 && name == tsLayer && n >= tsLast) {
            val dt = (now - tsLastT) / 1e9
            if (dt > 0.2) fps = Math.round((n - tsLast) / dt).toInt().coerceIn(0, 240)
        }
        tsLayer = name; tsLast = n; tsLastT = now
        return fps
    }

    /** One FPS source tried by [diagnose]: its result (null = no reading) and why. */
    data class FpsProbe(val source: String, val fps: Int?, val note: String)

    /**
     * Tries every FPS source on the focused app (NOX itself when nothing is focused) for about 3 s,
     * for the FPS check in Settings. Something must be moving on screen meanwhile.
     */
    suspend fun diagnose(taskId: Int? = null): List<FpsProbe> = withContext(Dispatchers.IO) {
        fun counter(s: String) = Regex("Parcel\\(\\s*([0-9a-fA-F]{8})[\\s')]").find(s)?.groupValues?.get(1)?.toLongOrNull(16)
        val out = ArrayList<FpsProbe>()
        val a = ShellManager.exec("service call SurfaceFlinger 1013", 4_000); val t0 = System.nanoTime()
        kotlinx.coroutines.delay(1_500)
        val b = ShellManager.exec("service call SurfaceFlinger 1013", 4_000); val t1 = System.nanoTime()
        val ca = counter(a.out); val cb = counter(b.out)
        out += FpsProbe(
            "Page-flip counter",
            if (ca != null && cb != null && cb > ca) Math.round((cb - ca) / ((t1 - t0) / 1e9)).toInt() else null,
            when {
                a.out.contains("Error", true) -> "Not supported on this phone"
                ca == null || ca == 0L -> "No answer"
                cb == ca -> "The counter does not move"
                else -> "Working"
            },
        )
        layerPkg = null
        val lat = latencyFps()
        out += FpsProbe(
            "Frame timestamps", lat?.takeIf { it > 0 },
            when {
                layers.isEmpty() -> "No layer found"
                lat == null -> "The layer has no frame times"
                lat == 0 -> "Nothing drawn"
                else -> "Working"
            },
        )
        timelineFps()
        kotlinx.coroutines.delay(300)
        val tl = timelineFps()
        out += FpsProbe(
            "Frame timeline", tl?.takeIf { it > 0 },
            when {
                tl == null -> "No data"
                tl == 0 -> "Nothing drawn"
                else -> "Working"
            },
        )
        timeStatsFps()
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            listenerFps(taskId)
            var fl: Int? = null
            for (i in 0 until 6) {
                kotlinx.coroutines.delay(500)
                fl = listenerFps(taskId)
                if (fl != null || flState == FL_DEAD) break
            }
            out += FpsProbe(
                "FPS listener", fl?.takeIf { it > 0 },
                when {
                    fl != null && fl > 0 -> "Working"
                    flNote.startsWith("err") -> flNote.removePrefix("err:").trim().take(140)
                    fl == 0 -> "Nothing drawn"
                    else -> "No answer"
                },
            )
        } else {
            kotlinx.coroutines.delay(1_500)
        }
        val ts = timeStatsFps()
        close()
        out += FpsProbe("TimeStats", ts?.takeIf { it > 0 }, if (tsLayer == null) "No data" else if (ts == null || ts == 0) "Nothing drawn" else "Working")
        out
    }

    /**
     * Raw output of every FPS source on this phone, for the "Copy details" button of the FPS check:
     * sent to the developer when no source works, so the right one can be added.
     */
    suspend fun debugReport(taskId: Int?): String = withContext(Dispatchers.IO) {
        val pkg = focus() ?: ctx.packageName
        val apk = ctx.applicationInfo.sourceDir.replace("'", "'\\''")
        val dbg = "/data/local/tmp/nox_fps_dbg"
        val cmds = listOf(
            "device" to "getprop ro.product.manufacturer; getprop ro.product.model; getprop ro.build.version.release; getprop ro.build.version.sdk; getprop ro.build.display.id; getprop ro.board.platform; id",
            "sf 1013" to "service call SurfaceFlinger 1013 2>&1 | head -n 3",
            "layers" to "dumpsys SurfaceFlinger --list 2>&1 | grep -F '$pkg' | head -n 12",
            "latency" to "L=\$(dumpsys SurfaceFlinger --list 2>/dev/null | grep -F '$pkg' | grep -F BLAST | head -n 1); echo \"layer: \$L\"; dumpsys SurfaceFlinger --latency \"\$L\" 2>&1 | head -n 6",
            "fps listener" to (if (taskId != null && android.os.Build.VERSION.SDK_INT >= 31)
                "rm -f $dbg; touch $dbg.alive; CLASSPATH='$apk' timeout 5 /system/bin/app_process /system/bin ${FpsHelper::class.java.name} $taskId $dbg 2>&1 | tail -n 15; echo \"file: \$(cat $dbg 2>&1)\"; rm -f $dbg $dbg.alive $dbg.tmp"
            else "echo 'not run (task ${taskId ?: "?"}, sdk ${android.os.Build.VERSION.SDK_INT})'"),
            "timestats" to "dumpsys SurfaceFlinger --timestats -enable 2>&1; sleep 2; dumpsys SurfaceFlinger --timestats -dump -maxlayers 5 2>&1 | head -n 45; dumpsys SurfaceFlinger --timestats -disable 2>&1",
            "frametimeline" to "dumpsys SurfaceFlinger --frametimeline -all 2>&1 | head -n 70",
            "mtk fpsgo" to "ls /sys/kernel/fpsgo/fstb 2>&1 | head -n 20; cat /sys/kernel/fpsgo/fstb/fpsgo_status 2>&1 | head -n 10",
            "mtk ged" to "ls /sys/kernel/ged/hal 2>&1 | head -n 40; cat /sys/kernel/ged/hal/current_fps /sys/kernel/ged/hal/fps 2>&1 | head -n 4",
            "drm" to "cat /sys/class/drm/sde-crtc-0/measured_fps /sys/class/graphics/fb0/measured_fps 2>&1 | head -n 4",
            "sf fps lines" to "dumpsys SurfaceFlinger 2>/dev/null | grep -i -E 'fps|frame ?rate' | head -n 20",
        )
        buildString {
            append("NOX FPS details • ${com.kyro.game.space.BuildConfig.VERSION_NAME} • core ${ShellManager.status.value.active}\n")
            append("\n== in-game frame timeline\n").append(timelineLog()).append('\n')
            for ((name, cmd) in cmds) {
                append("\n== ").append(name).append('\n')
                val r = try { ShellManager.exec(cmd, 15_000) } catch (t: Throwable) { null }
                append(r?.let { "[exit ${it.code}] " + it.out.trim().take(6_000) } ?: "(no result)").append('\n')
            }
        }
    }

    /** Puts SurfaceFlinger back as it was (TimeStats off) when sampling ends. */
    suspend fun close() {
        try {
            if (flStarted) { flStarted = false; flPkg = null; ShellManager.exec(FpsHelper.STOP, 4_000) }
            if (tsOn) { tsOn = false; ShellManager.exec("dumpsys SurfaceFlinger --timestats -disable", 4_000) }
        } catch (_: Throwable) {
        }
    }

    /**
     * FPS of the focused app from SurfaceFlinger frame timestamps (`--latency`), for ROMs where code 1013
     * does not work. The game draws into the "SurfaceView[…](BLAST)" layer: the plain "SurfaceView[…]" one is
     * only a container and never has frames, so every layer of the game is tried until one has frames.
     */
    private suspend fun latencyFps(): Int? {
        val pkg = focus() ?: ctx.packageName
        if (layerPkg != pkg || layerAge++ > 15) {
            layerAge = 0; layerPkg = pkg; layer = null
            val list = ShellManager.exec("dumpsys SurfaceFlinger --list", 4_000).out.lines().map { layerName(it.trim()) }
                .filter { it.contains(pkg) && !it.startsWith("Bounds") && !it.startsWith("Background") && !it.startsWith("Input") && !it.contains("ActivityRecord") }
            layers = rankLayers(list)
        }
        layer?.let { l -> framesOf(l)?.let { return it }; layer = null }
        // Find the layer that actually receives frames (at most 4 tries per sample).
        for (l in layers.take(4)) {
            val f = framesOf(l) ?: continue
            layer = l
            layers = listOf(l) + (layers - l)
            return f
        }
        return null
    }

    private var layers: List<String> = emptyList()

    /** Frames presented in the last second by [l], or null when the layer has no frame timestamps. */
    private suspend fun framesOf(l: String): Int? {
        val r = ShellManager.exec("dumpsys SurfaceFlinger --latency '${l.replace("'", "'\\''")}'", 4_000)
        val now = System.nanoTime()
        val ts = r.out.lines().drop(1).mapNotNull { line ->
            line.trim().split(Regex("\\s+")).getOrNull(1)?.toLongOrNull()?.takeIf { it in 1 until Long.MAX_VALUE }
        }.sorted()
        if (ts.size < 2) return null
        return fpsFromTimestamps(ts, now)
    }

    companion object {
        private const val FL_NEW = 0
        private const val FL_OK = 1
        private const val FL_DEAD = 2

        /**
         * The layer of [pkg] with the most frames in a `--timestats -dump`, and that frame count. Each layer can
         * be listed once per refresh-rate bucket, so its counts are added up.
         */
        internal fun timeStatsFrames(out: String, pkg: String): Pair<String, Long>? {
            val sums = LinkedHashMap<String, Long>()
            var name: String? = null
            var mine = false
            for (raw in out.lineSequence()) {
                val line = raw.trim()
                when {
                    line.startsWith("layerName =") -> {
                        name = line.substringAfter('=').trim()
                        mine = name.contains(pkg)
                    }
                    line.startsWith("packageName =") -> if (name != null && line.substringAfter('=').trim() == pkg) mine = true
                    line.startsWith("displayRefreshRate") || line.startsWith("renderRate") -> name = null
                    line.startsWith("totalFrames =") && name != null && mine ->
                        line.substringAfter('=').trim().toLongOrNull()?.let { sums[name!!] = (sums[name!!] ?: 0L) + it }
                }
            }
            return sums.maxByOrNull { it.value }?.toPair()
        }

        /** Orders the game's layers so the one that draws frames comes first. */
        internal fun rankLayers(list: List<String>): List<String> = list.sortedBy {
            when {
                it.startsWith("SurfaceView") && it.contains("BLAST") -> 0
                it.contains("BLAST") -> 1
                it.startsWith("SurfaceView") -> 2
                it.startsWith("VRI-") -> 2
                else -> 3
            }
        }

        /**
         * A layer name from `dumpsys SurfaceFlinger --list`. Newer Android (17) prints
         * `RequestedLayerState{4f6a144 com.app/com.app.Main#89759 parentId=89750}`: the name is the part
         * ending in `#id`.
         */
        internal fun layerName(line: String): String {
            if (!line.startsWith("RequestedLayerState{")) return line
            val body = line.removePrefix("RequestedLayerState{").removeSuffix("}")
            val m = Regex("^(?:[0-9a-f]{5,8} )?(.*?#\\d+)(?: |$)").find(body) ?: return body
            return m.groupValues[1]
        }

        private val tlLog = ArrayDeque<String>()
        private val tlFails = ArrayDeque<String>()
        private var tlRaw = ""

        /** Keeps the last FrameTimeline samples (and failures apart, with the newest failed output) for the FPS details. */
        private fun logTimeline(line: String, fail: Boolean, raw: String) = synchronized(tlLog) {
            val e = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) + " " + line
            tlLog.addLast(e); while (tlLog.size > 20) tlLog.removeFirst()
            if (fail) {
                tlFails.addLast(e); while (tlFails.size > 15) tlFails.removeFirst()
                tlRaw = raw.take(1_500)
            }
        }

        /** The FrameTimeline samples taken in game, for "Copy details". */
        fun timelineLog(): String = synchronized(tlLog) {
            buildString {
                append("last samples:\n"); tlLog.forEach { append(it).append('\n') }
                append("failed samples:\n"); tlFails.forEach { append(it).append('\n') }
                append("newest failed output:\n").append(tlRaw.ifBlank { "(none)" })
            }
        }

        /** Counts in a filtered FrameTimeline dump: display frames, surface frames, and frames per owner pid. */
        internal fun timelineSummary(out: String, pids: Set<Int>): String {
            var disp = 0; var surf = 0
            val byPid = HashMap<Int, Int>()
            for (raw in out.lineSequence()) {
                val line = raw.trim()
                when {
                    line.startsWith("Actual") && !raw.startsWith(" ") -> disp++
                    line.startsWith("Layer - ") -> surf++
                    line.startsWith("Owner Pid") -> line.substringAfter(':').trim().toIntOrNull()?.let { byPid[it] = (byPid[it] ?: 0) + 1 }
                }
            }
            val mine = pids.sumOf { byPid[it] ?: 0 }
            val top = byPid.entries.sortedByDescending { it.value }.take(4).joinToString(",") { "${it.key}:${it.value}" }
            return "disp=$disp surf=$surf mine=$mine top=[$top]"
        }

        /** What a FrameTimeline dump says about the game: its FPS, and whether it has frames in it at all. */
        internal data class Timeline(val fps: Int, val found: Boolean)

        /**
         * FPS of [pids] (or of layers named after [pkg]) from a filtered `--frametimeline -all` dump.
         * Games that draw straight to a SurfaceView (Unity, Unreal) have no vsync token (`Token: -1`), so
         * frames are matched by owner pid only. The layer with the most presented frames wins; only its
         * last second counts. When its newest frame is well behind the newest frame on screen, the game
         * has stopped drawing: 0. Times in the dump share one base, in ms. Null when the dump is empty.
         */
        internal fun timelineFrames(out: String, pids: Set<Int>, pkg: String): Timeline? {
            class F(val layer: String) { var pid = -1; var presented = false }
            val byLayer = HashMap<String, MutableList<Double>>()
            var found = false
            var screenNewest = -1.0
            var cur: F? = null
            fun last(line: String) = line.split('|').lastOrNull()?.trim()?.toDoubleOrNull()
            for (raw in out.lineSequence()) {
                val line = raw.trim()
                when {
                    line.startsWith("Layer - ") -> cur = F(line.removePrefix("Layer - "))
                    line.startsWith("Actual") && !raw.startsWith(" ") -> last(line)?.let { if (it > screenNewest) screenNewest = it }
                    cur == null -> {}
                    line.startsWith("Owner Pid") -> cur.pid = line.substringAfter(':').trim().toIntOrNull() ?: -1
                    line.startsWith("Present State") -> cur.presented = line.contains("Presented")
                    line.startsWith("Actual") -> {
                        val f = cur
                        cur = null
                        val mine = if (pids.isNotEmpty()) f.pid in pids else f.layer.contains(pkg)
                        if (!mine) continue
                        found = true
                        val present = last(line) ?: continue
                        if (present > 0) {
                            if (present > screenNewest) screenNewest = present
                            if (f.presented) byLayer.getOrPut(f.layer) { ArrayList() } += present
                        }
                    }
                }
            }
            if (!found) return if (screenNewest < 0) null else Timeline(0, false)
            val times = byLayer.values.maxByOrNull { it.size }?.sorted() ?: return Timeline(0, true)
            val newest = times.last()
            if (times.size < 2 || screenNewest - newest > 1_500) return Timeline(0, true)
            val recent = times.filter { it > newest - 1_000 }
            val fps = if (times.first() <= newest - 1_000) recent.size
            else Math.round((times.size - 1) * 1000.0 / (newest - times.first()).coerceAtLeast(1.0)).toInt()
            return Timeline(fps.coerceIn(0, 240), true)
        }

        /**
         * FPS from sorted present timestamps (ns). SurfaceFlinger keeps only the last ~128 frames, which is
         * less than one second at 144 Hz: then the rate is measured over the frames it has.
         */
        internal fun fpsFromTimestamps(ts: List<Long>, now: Long): Int {
            val newest = ts.last()
            if (now - newest > 1_500_000_000L) return 0 // nothing drawn for 1.5 s (paused / menu)
            val recent = ts.filter { it > now - 1_000_000_000L }
            if (recent.size >= 2 && ts.first() <= now - 1_000_000_000L) return recent.size.coerceIn(0, 240)
            val span = (newest - ts.first()).coerceAtLeast(1)
            return ((ts.size - 1) * 1e9 / span).let { Math.round(it).toInt() }.coerceIn(0, 240)
        }

    private val cpuMax: Int? by lazy {
        try {
            (0 until 16).mapNotNull { File("/sys/devices/system/cpu/cpu$it/cpufreq/cpuinfo_max_freq").takeIf { f -> f.canRead() }?.readText()?.trim()?.toLongOrNull() }
                .maxOrNull()?.let { (it / 1000).toInt() }
        } catch (_: Throwable) {
            null
        }
    }

    private fun readCpuFreqDirect(): Int? = try {
        (0 until 16).mapNotNull { File("/sys/devices/system/cpu/cpu$it/cpufreq/scaling_cur_freq").takeIf { f -> f.canRead() }?.readText()?.trim()?.toLongOrNull() }
            .maxOrNull()?.let { (it / 1000).toInt() }
    } catch (_: Throwable) {
        null
    }

    private fun ping(): Int? = try {
        val t = System.nanoTime()
        Socket().use { it.connect(InetSocketAddress("1.1.1.1", 443), 1500) }
        ((System.nanoTime() - t) / 1_000_000).toInt()
    } catch (_: Throwable) {
        null
    }

        private const val SEP = "echo '#--#'"
        private val GPU_FILES = listOf(
            "/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage", "/sys/kernel/gpu/gpu_busy", "/sys/class/misc/mali0/device/utilization",
            "/sys/devices/platform/mali.0/utilization", "/sys/kernel/ged/hal/gpu_utilization", "/sys/module/ged/parameters/gpu_loading",
            "/proc/mtk_mali/utilization", "/sys/class/kgsl/kgsl-3d0/devfreq/gpu_load",
        )
        private const val GPU_DEVFREQ = "*gpu*|*mali*|*kgsl*|*g3d*|*sgpu*|*.gpu"
        private val GPU_LOAD = (
            "for f in ${GPU_FILES.joinToString(" ")} /sys/devices/platform/*.mali/utilization /sys/devices/platform/*/*.mali/utilization; do " +
                "[ -r \"§f\" ] && echo \"P §(head -n 1 \"§f\" 2>/dev/null)\"; done; " +
                "[ -r /sys/class/kgsl/kgsl-3d0/gpubusy ] && echo \"B §(cat /sys/class/kgsl/kgsl-3d0/gpubusy 2>/dev/null)\"; " +
                "for d in /sys/class/devfreq/*; do case \"§d\" in $GPU_DEVFREQ) [ -r \"§d/load\" ] && echo \"L §(cat \"§d/load\" 2>/dev/null)\";; esac; done"
            ).replace('§', '$')
        private val GPU_CLOCK = (
            "for f in /sys/class/kgsl/kgsl-3d0/gpuclk /sys/kernel/gpu/gpu_clock /sys/class/misc/mali0/device/clock /sys/kernel/ged/hal/current_freqency; do " +
                "[ -r \"§f\" ] && head -n 1 \"§f\" 2>/dev/null; done; " +
                "for d in /sys/class/devfreq/*; do case \"§d\" in $GPU_DEVFREQ) cat \"§d/cur_freq\" 2>/dev/null;; esac; done"
            ).replace('§', '$')
        private val PROBE = listOf(
            "service call SurfaceFlinger 1013 2>/dev/null | head -n 1",
            "head -n 1 /proc/stat 2>/dev/null",
            GPU_LOAD,
            GPU_CLOCK,
            "cat /sys/devices/system/cpu/cpu*/cpufreq/scaling_cur_freq 2>/dev/null",
            "for z in /sys/class/thermal/thermal_zone*; do case \"\$(cat \$z/type 2>/dev/null)\" in *cpu*|*CPU*|*tsens_tz_sensor*|*soc_max*|*mtktscpu*|*cpu-*) cat \$z/temp 2>/dev/null;; esac; done",
        ).joinToString("; $SEP; ")
    }
}
