package com.kyro.game.space.gs.feature

import android.content.Context
import android.os.Build
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.service.BoostSession
import com.kyro.game.space.gs.shell.Shell
import com.kyro.game.space.gs.shell.ShellResult
import com.kyro.game.space.gs.shell.shq
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class AppliedFeature(val id: String, val title: String, val value: String, val ok: Boolean, val note: String? = null)

/** [undoById]: the undo commands of each feature, so one feature can be reverted on its own. */
data class ApplyResult(val applied: List<AppliedFeature>, val undo: List<String>, val undoById: Map<String, List<String>> = emptyMap())

/** Records how to undo every change it makes, so everything can be restored when the game closes. */
class Tx(private val sh: Shell, private val base: List<String> = emptyList()) {
    val undo = ArrayList<String>()
    var failures = 0
        private set

    /** The command ran but did not take effect (e.g. refused by the system). */
    fun markFailed() { failures++ }

    // The crash journal always holds every change still in effect: [base] (kept from earlier) + this Tx.
    private fun journal() {
        Prefs.pendingRevert = base + undo
    }

    suspend fun run(cmd: String, revert: String? = null, timeout: Long = 15_000): ShellResult {
        val r = sh.exec(cmd, timeout)
        if (!r.ok || r.out.contains("Exception") || r.out.startsWith("Unknown") || r.out.contains("not found")) failures++
        else if (revert != null) {
            undo += revert; journal()
        }
        return r
    }

    suspend fun setting(ns: String, key: String, value: String) {
        val old = sh.exec("settings get $ns $key").out.lines().lastOrNull()?.trim().orEmpty()
        val r = sh.exec("settings put $ns $key ${shq(value)}")
        if (r.ok && !r.out.contains("Exception")) {
            undo += if (old.isEmpty() || old == "null") "settings delete $ns $key" else "settings put $ns $key ${shq(old)}"
            journal()
        } else failures++
    }

    /** Like [setting], but only when the phone already has this key (vendor keys such as Xiaomi's). */
    suspend fun settingIfPresent(ns: String, key: String, value: String): Boolean {
        val old = sh.exec("settings get $ns $key").out.lines().lastOrNull()?.trim().orEmpty()
        if (old.isEmpty() || old == "null") return false
        setting(ns, key, value)
        return true
    }

    suspend fun prop(key: String, value: String) {
        val old = sh.exec("getprop $key").out.trim()
        val r = sh.exec("setprop $key ${shq(value)}")
        if (r.ok) {
            undo += "setprop $key ${shq(old)}"; journal()
        } else failures++
    }

    /** Writes a sysfs/procfs node (root only), remembering the old value. Missing nodes are skipped. */
    suspend fun node(path: String, value: String): Boolean {
        if (!sh.isRoot) return false
        val old = sh.exec("cat $path 2>/dev/null")
        if (!old.ok || old.out.isEmpty()) return false
        val oldVal = old.out.lines().first().trim().removeSurrounding("[", "]")
        val r = sh.exec("chmod 0644 $path 2>/dev/null; echo ${shq(value)} > $path")
        if (r.ok) {
            undo += "echo ${shq(oldVal)} > $path"; journal(); return true
        }
        return false
    }

    suspend fun glob(pattern: String): List<String> =
        sh.exec("for f in $pattern; do [ -e \"\$f\" ] && echo \"\$f\"; done").out.lines().map { it.trim() }.filter { it.startsWith("/") }
}

object FeatureEngine {
    private val mutex = Mutex()
    private val sdk = Build.VERSION.SDK_INT

    fun isSupported(f: Feature, hasRoot: Boolean): Boolean = sdk >= f.minSdk && (!f.root || hasRoot)

    suspend fun apply(
        ctx: Context, sh: Shell, pkg: String, sel: Map<String, String>,
        onStep: (done: Int, total: Int, title: String) -> Unit = { _, _, _ -> },
    ): ApplyResult = mutex.withLock {
        val out = ArrayList<AppliedFeature>()
        val tx = Tx(sh)
        val byId = LinkedHashMap<String, List<String>>()
        val selected = Features.all.filter { sel.containsKey(it.id) }
        val work = selected.filter { it.cat != Cat.MONITOR && it.id != "lt_sharp" && it.id != "lt_steps" }
        var done = 0
        for (f in selected) {
            val v = sel[f.id] ?: continue
            if (f.id == "lt_sharp" || f.id == "lt_steps") continue // part of light_texture
            if (f.cat == Cat.MONITOR) {
                out += AppliedFeature(f.id, f.title, v, true); continue
            }
            if (!isSupported(f, sh.isRoot)) {
                out += AppliedFeature(f.id, f.title, v, false, if (f.root) "needs root" else "Android too old"); continue
            }
            onStep(done, work.size, f.title)
            val before = tx.failures
            val start = tx.undo.size
            val note = try {
                applyOne(ctx, tx, sh, f.id, v, pkg, sel)
            } catch (t: Throwable) {
                t.message
            }
            byId[f.id] = tx.undo.subList(start, tx.undo.size).toList()
            out += AppliedFeature(f.id, f.title, v, tx.failures == before, note)
            done++
        }
        onStep(work.size, work.size, "")
        Prefs.pendingRevert = tx.undo.toList()
        ApplyResult(out, tx.undo.toList(), byId)
    }

    /** Features whose new value simply replaces the old one: no revert in between (see [update]). */
    private val IN_PLACE = setOf("game_filter", "night_light")

    /** Features that are applied together: changing one re-applies the others of its group. */
    private val GROUPS = listOf(
        setOf("light_texture", "lt_sharp", "lt_steps", "gpu_driver", "msaa"),
        setOf("lw_texture", "fps_target"),
    )

    /**
     * Live update while a game runs: only the features whose choice changed are reverted and applied
     * again, everything else stays as it is. [undoById] is updated in place.
     */
    suspend fun update(
        ctx: Context, sh: Shell, pkg: String,
        old: Map<String, String>, new: Map<String, String>,
        undoById: MutableMap<String, List<String>>, applied: List<AppliedFeature>,
    ): List<AppliedFeature> = mutex.withLock {
        val changed = (old.keys + new.keys).filter { old[it] != new[it] }.toMutableSet()
        GROUPS.forEach { g -> if (changed.any { it in g }) changed += g }
        if (changed.isEmpty()) return@withLock applied

        // 1. revert what changed (newest first). Features set in place (a new color grade, another warmth)
        // keep their first undo, so the screen does not flash back to normal between two values.
        val inPlace = HashMap<String, List<String>>()
        for (id in changed) {
            if (id in IN_PLACE && old.containsKey(id) && new.containsKey(id)) { undoById.remove(id)?.let { inPlace[id] = it }; continue }
            undoById.remove(id)?.asReversed()?.forEach { sh.exec(it) }
        }
        Prefs.pendingRevert = undoById.values.flatten() + inPlace.values.flatten()

        // 2. apply the new choices
        val fresh = LinkedHashMap<String, AppliedFeature>()
        for (f in Features.all.filter { it.id in changed && new.containsKey(it.id) }) {
            val v = new[f.id] ?: continue
            if (f.id == "lt_sharp" || f.id == "lt_steps") continue
            if (f.cat == Cat.MONITOR) {
                fresh[f.id] = AppliedFeature(f.id, f.title, v, true); continue
            }
            if (!isSupported(f, sh.isRoot)) {
                fresh[f.id] = AppliedFeature(f.id, f.title, v, false, if (f.root) "needs root" else "Android too old"); continue
            }
            val tx = Tx(sh, undoById.values.flatten())
            val note = try {
                applyOne(ctx, tx, sh, f.id, v, pkg, new)
            } catch (t: Throwable) {
                t.message
            }
            undoById[f.id] = inPlace[f.id]?.takeIf { it.isNotEmpty() } ?: tx.undo.toList()
            fresh[f.id] = AppliedFeature(f.id, f.title, v, tx.failures == 0, note)
        }
        inPlace.forEach { (id, u) -> if (!undoById.containsKey(id)) undoById[id] = u }
        Prefs.pendingRevert = undoById.values.flatten()

        // 3. same order as the feature list
        val kept = applied.filter { it.id !in changed }.associateBy { it.id }
        Features.all.mapNotNull { kept[it.id] ?: fresh[it.id] }
    }

    private suspend fun applyOne(ctx: Context, tx: Tx, sh: Shell, id: String, v: String, pkg: String, sel: Map<String, String>): String? {
        when (id) {
            "game_mode" -> if (v != "standard") tx.run("cmd game mode $v $pkg", "cmd game mode standard $pkg")
            "perf_mode" -> tx.run("cmd power set-fixed-performance-mode-enabled true", "cmd power set-fixed-performance-mode-enabled false")
            "thermal" -> tx.run("cmd thermalservice override-status 0", "cmd thermalservice reset")
            "heat_guard" -> return "43°C → 60 Hz"
            "bg_restrict" -> return restrictOp(ctx, tx, sh, pkg, "RUN_ANY_IN_BACKGROUND")
            "wakelock_off" -> return restrictOp(ctx, tx, sh, pkg, "WAKE_LOCK")
            "ram_trim" -> return softTrim(ctx, sh, pkg)
            "kill_bg" -> tx.run("am kill-all")
            "protect" -> {
                tx.run("dumpsys deviceidle whitelist +$pkg", "dumpsys deviceidle whitelist -$pkg")
                tx.run("am set-inactive $pkg false")
                if (sdk >= 28) tx.run("am set-standby-bucket $pkg active")
            }
            "doze_off" -> tx.run("dumpsys deviceidle disable", "dumpsys deviceidle enable")
            "battery_saver" -> tx.setting("global", "low_power", "1")
            "saver_off" -> {
                tx.setting("global", "low_power", "0")
                if (sdk >= 29) tx.run("cmd power set-mode 0")
            }

            "lw_texture", "fps_target" -> return applyIntervention(tx, sh, id, pkg, sel)
            "refresh" -> {
                val hz = minOf(v.toFloat(), maxRefresh(ctx)).let { if (it < 30f) v.toFloat() else it }
                lockRefresh(tx, hz)
                kotlinx.coroutines.delay(1200)
                val now = currentRefresh(ctx)
                return if (now != null && kotlin.math.abs(now - hz) > 3f) "${hz.toInt()}Hz set, phone shows ${now.toInt()}Hz" else "${hz.toInt()}Hz"
            }
            "msaa" -> tx.prop("debug.egl.force_msaa", "true")
            "gpu_driver" -> if (v == "angle") routeAngle(tx, pkg)
            else tx.setting("global", "updatable_driver_production_opt_in_apps", pkg)
            "saturation" -> {
                val f = v.toFloatOrNull()?.coerceIn(0.5f, 2.5f) ?: 1f
                tx.run("service call SurfaceFlinger 1022 f $f", "service call SurfaceFlinger 1022 f 1.0")
                return "${f}x"
            }
            "game_filter" -> {
                val g = ColorGrade.decode(v) ?: return "unknown filter"
                val r = tx.run(ColorGrade.command(g), ColorGrade.OFF)
                if (ColorGrade.refused(r.out)) {
                    tx.markFailed()
                    Prefs.setColorSupport(Prefs.COLOR_BLOCKED)
                    return "blocked on this phone"
                }
                Prefs.setColorSupport(Prefs.COLOR_FULL)
                return null
            }
            "color_mode" -> tx.setting("system", "display_color_mode", v)
            "night_light" -> {
                // 0 = a light warm tint, 100 = the warmest; the phone keeps it within what its screen allows.
                val k = 4500 - (v.toIntOrNull() ?: 50).coerceIn(0, 100) * 19
                tx.setting("secure", "night_display_color_temperature", "$k")
                tx.setting("secure", "night_display_auto_mode", "0")
                tx.setting("secure", "night_display_activated", "1")
                return "${k}K"
            }
            "light_texture" -> {
                val lvl = v.toIntOrNull()?.coerceIn(1, 4) ?: 1
                if (sel["gpu_driver"] != "angle") routeAngle(tx, pkg)
                val feats = buildList {
                    add("forceTextureLodOffset$lvl")
                    if (sel.containsKey("lt_sharp")) add("forceNearestFiltering")
                    if (sel.containsKey("lt_steps")) add("forceNearestMipFiltering")
                }
                tx.prop("debug.angle.feature_overrides_enabled", feats.joinToString(":"))
                tx.prop("debug.egl.force_msaa", "false")
                return Features.TEXTURE_LEVELS.firstOrNull { it.value == v }?.label + " via ANGLE"
            }
            "skiavk" -> tx.prop("debug.hwui.renderer", "skiavk")
            "anim" -> {
                tx.setting("global", "window_animation_scale", v)
                tx.setting("global", "transition_animation_scale", v)
                tx.setting("global", "animator_duration_scale", v)
            }
            "landscape" -> {
                tx.setting("system", "accelerometer_rotation", "0")
                tx.setting("system", "user_rotation", "1")
            }
            "brightness" -> {
                tx.setting("system", "screen_brightness_mode", "0")
                tx.setting("system", "screen_brightness", v)
            }

            "low_latency" -> {
                tx.run("cmd wifi force-low-latency-mode enabled", "cmd wifi force-low-latency-mode disabled")
                tx.run("cmd wifi force-hi-perf-mode enabled", "cmd wifi force-hi-perf-mode disabled")
            }
            "scan_off" -> {
                tx.setting("global", "wifi_scan_always_enabled", "0")
                tx.setting("global", "ble_scan_always_enabled", "0")
            }
            "dns" -> {
                tx.setting("global", "private_dns_mode", "hostname")
                tx.setting("global", "private_dns_specifier", v)
            }
            "mobile_boost" -> tx.setting("global", "mobile_data_always_on", "1")
            "bg_data" -> return blockBackgroundData(ctx, tx, sh, pkg)
            "data_saver_off" -> {
                val was = sh.exec("cmd netpolicy get restrict-background").out.contains("enabled")
                tx.run("cmd netpolicy set restrict-background false", if (was) "cmd netpolicy set restrict-background true" else null)
            }

            "dnd" -> {
                val zen = sh.exec("settings get global zen_mode").out.trim()
                tx.run("cmd notification set_dnd priority", if (zen == "0" || zen == "null") "cmd notification set_dnd off" else null)
            }
            "headsup_off" -> tx.setting("global", "heads_up_notifications_enabled", "0")
            "screen_on" -> tx.setting("system", "screen_off_timeout", "1800000")
            "touch" -> {
                tx.setting("secure", "long_press_timeout", "300")
                tx.setting("secure", "multi_press_timeout", "200")
                if (sh.isRoot) {
                    tx.node("/proc/touchpanel/game_switch_enable", "1")
                    tx.node("/proc/touchpanel/oplus_tp_limit_enable", "0")
                    tx.node("/sys/devices/virtual/touch/touch_dev/bump_sample_rate", "1")
                }
            }
            "app_block" -> return blockApps(ctx, tx, sh, pkg, v)
            "panel_lock" -> {
                val r = tx.run("cmd statusbar send-disable-flag statusbar-expansion", "cmd statusbar send-disable-flag none")
                return if (r.ok && !r.out.contains("Unknown", true) && !r.out.contains("Error", true)) null else "not supported on this phone"
            }
            "popup_block" -> {
                if (sdk >= 30) tx.setting("secure", "notification_bubbles", "0") else if (sdk >= 29) tx.setting("global", "notification_bubbles", "0")
                return restrictOp(ctx, tx, sh, pkg, "SYSTEM_ALERT_WINDOW", onlyAllowed = true)
            }
            "haptic_off" -> tx.setting("system", "haptic_feedback_enabled", "0")

            // ---- root ----
            "cpu_gov" -> {
                var n = 0
                val nodes = tx.glob("/sys/devices/system/cpu/cpufreq/policy*/scaling_governor")
                    .ifEmpty { tx.glob("/sys/devices/system/cpu/cpu*/cpufreq/scaling_governor") }
                for (p in nodes) if (tx.node(p, "performance")) n++
                return "$n clusters"
            }
            "gpu_boost" -> {
                var n = 0
                for (p in tx.glob("/sys/class/kgsl/kgsl-3d0/devfreq/governor /sys/class/devfreq/*gpu*/governor /sys/class/devfreq/*mali*/governor /sys/class/devfreq/*.gpu/governor"))
                    if (tx.node(p, "performance")) n++
                if (tx.node("/sys/class/kgsl/kgsl-3d0/force_clk_on", "1")) n++
                if (tx.node("/sys/class/kgsl/kgsl-3d0/force_bus_on", "1")) n++
                if (tx.node("/sys/class/kgsl/kgsl-3d0/force_rail_on", "1")) n++
                return if (n == 0) "no GPU nodes found" else "$n nodes"
            }
            "top_app" -> {
                val a = tx.node("/dev/stune/top-app/schedtune.boost", "20")
                val b = tx.node("/dev/cpuctl/top-app/cpu.uclamp.min", "50")
                tx.node("/dev/cpuctl/top-app/cpu.uclamp.latency_sensitive", "1")
                return if (a || b) null else "kernel has no stune/uclamp"
            }
            "affinity", "priority" -> return "applied when the game starts"
            "drop_caches" -> {
                tx.run("sync; echo 3 > /proc/sys/vm/drop_caches; echo 1 > /proc/sys/vm/compact_memory 2>/dev/null; true")
            }
            "io_boost" -> {
                for (p in tx.glob("/sys/block/sd*/queue/read_ahead_kb /sys/block/mmcblk0/queue/read_ahead_kb")) tx.node(p, "2048")
                for (p in tx.glob("/sys/block/sd*/queue/iostats /sys/block/mmcblk0/queue/iostats")) tx.node(p, "0")
            }
        }
        return null
    }

    /**
     * Restricts background data (the per-app "Background data" switch of Android) for every other
     * installed app while the game runs. Keyboards, Game Space, Shizuku and the game stay free; apps
     * with a foreground service (music, VPN, calls) are never blocked by Android itself.
     */
    private suspend fun blockBackgroundData(ctx: Context, tx: Tx, sh: Shell, pkg: String): String? {
        val keep = hashSetOf(pkg, ctx.packageName, "moe.shizuku.privileged.api")
        sh.exec("settings get secure enabled_input_methods").out.split(':')
            .mapTo(keep) { it.substringBefore('/').trim() }
        keep += sh.exec("settings get secure default_input_method").out.substringBefore('/').trim()
        val apps = sh.exec("pm list packages -3 -U", 20_000).out.lines().mapNotNull { line ->
            Regex("""^package:(\S+)\s+uid:(\d+)""").find(line.trim())?.let { it.groupValues[1] to it.groupValues[2].toInt() }
        }
        if (apps.isEmpty()) return "could not list apps"
        val keepUids = apps.filter { it.first in keep }.map { it.second }.toSet()
        val listOut = sh.exec("cmd netpolicy list restrict-background-blacklist").out
        val word = if (listOut.contains("Unknown", true) || listOut.contains("Error", true)) "restrict-background-denylist" else "restrict-background-blacklist"
        val already = Regex("""\d+""").findAll(listOut.substringAfter(':', "")).mapNotNull { it.value.toIntOrNull() }.toSet()
        val uids = apps.map { it.second }.filter { it >= 10_000 && it !in keepUids && it !in already }.distinct()
        if (uids.isEmpty()) return "no other apps"
        // Chunks keep every command (and its undo) short.
        for (chunk in uids.chunked(25)) {
            val list = chunk.joinToString(" ")
            tx.run(
                "for u in $list; do cmd netpolicy add $word \$u; done",
                "for u in $list; do cmd netpolicy remove $word \$u; done",
                timeout = 30_000,
            )
        }
        return "${uids.size} apps"
    }

    /**
     * Pauses ("suspends") the chosen apps with `pm suspend`, the same switch Digital Wellbeing uses:
     * no notifications, the icon greys out and opening it shows "App paused". `pm unsuspend` undoes it.
     * The game, Game Space, Shizuku and keyboards are never paused.
     */
    private suspend fun blockApps(ctx: Context, tx: Tx, sh: Shell, pkg: String, v: String): String? {
        val keep = hashSetOf(pkg, ctx.packageName, "moe.shizuku.privileged.api", "com.android.settings", "com.android.systemui")
        sh.exec("settings get secure enabled_input_methods").out.split(':').mapTo(keep) { it.substringBefore('/').trim() }
        val apps = blockedApps(v).filter { it !in keep && Regex("""^[A-Za-z0-9_.]+$""").matches(it) }
        if (apps.isEmpty()) return "no apps chosen"
        var n = 0
        for (a in apps) {
            val r = tx.run("pm suspend --user 0 $a", "pm unsuspend --user 0 $a")
            if (r.ok && !r.out.contains("Exception") && !r.out.contains("Error", true)) n++
        }
        return "$n apps"
    }

    /**
     * Other installed apps that may be limited while [pkg] runs: third-party apps except the game,
     * Game Space, Shizuku, keyboards and every app running a foreground service (music, VPN, calls,
     * navigation), so nothing the user is listening to or relying on stops.
     */
    private suspend fun otherApps(ctx: Context, sh: Shell, pkg: String, spareServices: Boolean = true): List<String> {
        val keep = hashSetOf(pkg, ctx.packageName, "moe.shizuku.privileged.api")
        sh.exec("settings get secure enabled_input_methods").out.split(':').mapTo(keep) { it.substringBefore('/').trim() }
        keep += sh.exec("settings get secure default_input_method").out.substringBefore('/').trim()
        if (spareServices) sh.exec("dumpsys activity services", 20_000).out.split("* ServiceRecord{").drop(1)
            .filter { it.contains("isForeground=true") }
            .mapNotNullTo(keep) { Regex("""u\d+\s+([\w.]+)/""").find(it.substringBefore('\n'))?.groupValues?.get(1) }
        return sh.exec("pm list packages -3", 20_000).out.lines()
            .map { it.trim().removePrefix("package:").substringBefore(' ') }
            .filter { it.contains('.') && it !in keep && Regex("""^[A-Za-z0-9_.]+$""").matches(it) }
            .distinct()
    }

    /** Packages that have [op] in [mode] now (`cmd appops query-op`); empty when the phone does not support it. */
    private suspend fun opIn(sh: Shell, op: String, mode: String): Set<String> {
        val out = sh.exec("cmd appops query-op $op $mode").out
        if (out.contains("Error", true) || out.contains("Unknown", true)) return emptySet()
        return out.lines().map { it.trim() }.filter { it.contains('.') && !it.contains(' ') }.toSet()
    }

    /**
     * Sets the app-op [op] to "ignore" for the other apps ([otherApps]) and remembers each app's
     * previous mode: apps the user had already restricted are skipped, the rest go back to exactly
     * what they had (explicit "allow" or the default) when the game closes.
     */
    private suspend fun restrictOp(ctx: Context, tx: Tx, sh: Shell, pkg: String, op: String, onlyAllowed: Boolean = false): String? {
        // Floating windows are blocked even for apps with a running service (chat heads run as one).
        val apps = otherApps(ctx, sh, pkg, spareServices = !onlyAllowed)
        if (apps.isEmpty()) return "no other apps"
        val already = opIn(sh, op, "ignore") + opIn(sh, op, "deny")
        val allowed = opIn(sh, op, "allow")
        // [onlyAllowed]: for permissions such as "draw over other apps" only the apps that have it matter.
        val todo = apps.filter { it !in already && (!onlyAllowed || it in allowed) }
        if (todo.isEmpty()) return "already limited"
        for ((wasAllow, group) in todo.groupBy { it in allowed }) {
            val back = if (wasAllow) "allow" else "default"
            for (chunk in group.chunked(25)) {
                val list = chunk.joinToString(" ")
                tx.run(
                    "for p in $list; do cmd appops set \$p $op ignore; done",
                    "for p in $list; do cmd appops set \$p $op $back; done",
                    timeout = 30_000,
                )
            }
        }
        return "${todo.size} apps"
    }

    /**
     * Asks every running background app to free memory (`am send-trim-memory`), the same signal
     * Android sends when memory runs low, but without killing anything. Nothing to undo.
     */
    private suspend fun softTrim(ctx: Context, sh: Shell, pkg: String): String? {
        val apps = otherApps(ctx, sh, pkg)
        var n = 0
        for (chunk in apps.chunked(30)) {
            val r = sh.exec(
                "n=0; for p in ${chunk.joinToString(" ")}; do pidof \$p >/dev/null 2>&1 && am send-trim-memory \$p COMPLETE >/dev/null 2>&1 && n=\$((n+1)); done; echo \$n",
                30_000,
            )
            n += r.out.lines().lastOrNull()?.trim()?.toIntOrNull() ?: 0
        }
        return "$n apps"
    }

    /** Soft RAM trim on demand (floating window button). */
    suspend fun trimNow(ctx: Context, pkg: String): String? {
        val sh = com.kyro.game.space.gs.shell.ShellManager.shell() ?: return null
        return softTrim(ctx, sh, pkg)
    }

    /** Packages stored in the value of App blocker (comma separated). */
    fun blockedApps(v: String?): List<String> = v.orEmpty().split(',').map { it.trim() }.filter { it.contains('.') }.distinct()

    /** Key of the temporary changes made by the heat guard in a session's undo map. */
    const val HEAT = "heat_guard_on"

    /** Phone is hot: hold the screen at 60 Hz and lift Thermal limit unlock until it cools down. */
    suspend fun heatOn(sh: Shell, undoById: MutableMap<String, List<String>>): Boolean = mutex.withLock {
        if (undoById.containsKey(HEAT)) return@withLock false
        undoById.remove("thermal")?.asReversed()?.forEach { sh.exec(it) }
        val tx = Tx(sh, undoById.values.flatten())
        lockRefresh(tx, 60f)
        undoById[HEAT] = tx.undo.toList()
        Prefs.pendingRevert = undoById.values.flatten()
        true
    }

    /** Cooled down (or the guard was turned off): restore the refresh rate and Thermal limit unlock. */
    suspend fun heatOff(ctx: Context, sh: Shell, pkg: String, sel: Map<String, String>, undoById: MutableMap<String, List<String>>): Boolean = mutex.withLock {
        val undo = undoById.remove(HEAT) ?: return@withLock false
        undo.asReversed().forEach { sh.exec(it) }
        val thermal = Features["thermal"]
        if (sel.containsKey("thermal") && !undoById.containsKey("thermal") && thermal != null && isSupported(thermal, sh.isRoot)) {
            val tx = Tx(sh, undoById.values.flatten())
            applyOne(ctx, tx, sh, "thermal", sel["thermal"] ?: "1", pkg, sel)
            undoById["thermal"] = tx.undo.toList()
        }
        Prefs.pendingRevert = undoById.values.flatten()
        true
    }

    /**
     * Holds the screen at [hz]. Android's own keys work on most phones; Xiaomi/Redmi/POCO and Samsung keep
     * their own refresh setting that overrides them, so those keys are set too, but only where they exist.
     */
    private suspend fun lockRefresh(tx: Tx, hz: Float) {
        val f = "%.1f".format(java.util.Locale.US, hz)
        tx.setting("system", "peak_refresh_rate", f)
        tx.setting("system", "min_refresh_rate", f)
        val i = hz.toInt().toString()
        tx.settingIfPresent("secure", "user_refresh_rate", i) // Xiaomi
        tx.settingIfPresent("secure", "miui_refresh_rate", i) // Xiaomi
        if (hz <= 60.5f) tx.settingIfPresent("secure", "refresh_rate_mode", "0") // Samsung: 0 = standard 60 Hz
    }

    /** Refresh rate the screen is running at right now. */
    fun currentRefresh(ctx: Context): Float? = try {
        ctx.getSystemService(android.hardware.display.DisplayManager::class.java).getDisplay(android.view.Display.DEFAULT_DISPLAY).refreshRate
    } catch (_: Throwable) {
        null
    }

    private suspend fun routeAngle(tx: Tx, pkg: String) {
        tx.setting("global", "angle_gl_driver_selection_pkgs", pkg)
        tx.setting("global", "angle_gl_driver_selection_values", "angle")
    }

    /** FPS limit + game resolution share one game-intervention command. */
    private suspend fun applyIntervention(tx: Tx, sh: Shell, id: String, pkg: String, sel: Map<String, String>): String? {
        val fps = sel["fps_target"]
        val scale = sel["lw_texture"]?.takeIf { (it.toFloatOrNull() ?: 1f) < 0.99f }
        if (scale == null && fps == null) return "native"
        if (sdk >= 33) {
            // Only run once (on the first of the two features)
            val first = if (scale != null) "lw_texture" else "fps_target"
            if (id != first) return null
            val args = buildString {
                if (scale != null) append(" --downscale $scale")
                if (fps != null) append(" --fps $fps")
            }
            tx.run("cmd game mode performance $pkg", "cmd game mode standard $pkg")
            val r = tx.run("cmd game set --mode 2$args $pkg", "cmd game reset $pkg")
            if (scale != null) tx.prop("debug.egl.force_msaa", "false")
            return if (r.ok) null else r.out.take(80)
        }
        if (id == "fps_target") return "Android 13+ only"
        // Android < 13: lower the global render resolution (restored when the game closes)
        val size = Regex("(\\d+)x(\\d+)").find(sh.exec("wm size").out.lines().first { it.contains("Physical") || it.contains("size") })
        val dens = Regex("(\\d+)").find(sh.exec("wm density").out.lines().first())
        val s = scale!!.toFloat()
        if (size != null) {
            val w = (size.groupValues[1].toInt() * s).toInt() and 1.inv()
            val h = (size.groupValues[2].toInt() * s).toInt() and 1.inv()
            tx.run("wm size ${w}x$h", "wm size reset")
        }
        if (dens != null) {
            val d = (dens.groupValues[1].toInt() * s).toInt()
            tx.run("wm density $d", "wm density reset")
        }
        tx.prop("debug.egl.force_msaa", "false")
        return "global ${(s * 100).toInt()}% resolution"
    }

    /** Root tweaks that need the running game's pid. */
    suspend fun applyPidTweaks(sh: Shell, pid: Int, sel: Map<String, String>): List<String> {
        if (!sh.isRoot) return emptyList()
        val done = ArrayList<String>()
        if (sel.containsKey("affinity")) {
            val freqs = sh.exec("for c in /sys/devices/system/cpu/cpu[0-9]*; do echo \"\${c##*cpu} \$(cat \$c/cpufreq/cpuinfo_max_freq 2>/dev/null)\"; done").out
                .lines().mapNotNull { l -> l.trim().split(" ").takeIf { it.size == 2 }?.let { (c, f) -> c.toIntOrNull()?.let { it to (f.toLongOrNull() ?: 0L) } } }
            val min = freqs.minOfOrNull { it.second } ?: 0L
            val big = freqs.filter { it.second > min }.map { it.first }
            if (big.isNotEmpty() && big.size < freqs.size) {
                val mask = big.fold(0L) { m, c -> m or (1L shl c) }
                if (sh.exec("taskset -ap ${java.lang.Long.toHexString(mask)} $pid >/dev/null").ok) done += "Big-Core Affinity"
            }
        }
        if (sel.containsKey("priority")) {
            sh.exec("renice -n -10 -p $pid")
            sh.exec("ionice -c 1 -n 0 -p $pid 2>/dev/null || true")
            done += "High Priority"
        }
        return done
    }

    suspend fun revert(sh: Shell, undo: List<String>) = mutex.withLock {
        for (cmd in undo.asReversed()) sh.exec(cmd)
        Prefs.pendingRevert = emptyList()
    }

    /** Restores settings left behind by a crash / force-stop while no session is running. */
    suspend fun recoverPending(sh: Shell) {
        if (BoostSession.isRunning) return
        val pending = Prefs.pendingRevert
        if (pending.isNotEmpty()) revert(sh, pending)
    }

    fun maxRefresh(ctx: Context): Float = try {
        val dm = ctx.getSystemService(android.hardware.display.DisplayManager::class.java)
        dm.getDisplay(android.view.Display.DEFAULT_DISPLAY).supportedModes.maxOf { it.refreshRate }
    } catch (_: Throwable) {
        60f
    }
}
