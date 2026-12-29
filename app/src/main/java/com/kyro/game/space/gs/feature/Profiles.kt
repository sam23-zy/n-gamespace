package com.kyro.game.space.gs.feature

import android.os.Build
import org.json.JSONObject

/**
 * One-tap presets. A preset replaces the game's Graphics, Performance, Network and Root choices;
 * Focus (DND, App blocker…), the monitor and Light Texture stay as the user set them.
 */
enum class Preset(val title: String, val sub: String) {
    COOL("Cool", "Least heat, 60 Hz"),
    BALANCED("Balanced", "Smooth and warm"),
    MAX("Max FPS", "Highest Hz, more heat"),
    SAVER("Saver", "Longest battery"),
}

object Profiles {
    /** Categories a preset does not touch. */
    private val KEPT = setOf(Cat.FOCUS, Cat.MONITOR, Cat.TEXTURE)

    private fun kept(id: String) = Features[id]?.cat in KEPT

    /** Highest refresh option the screen supports, up to [cap]. */
    private fun hz(maxHz: Float, cap: Int): String =
        listOf(165, 144, 120, 90, 60).first { it <= cap && it <= maxHz + 1 }.toString()

    /** Feature values of [p] for this phone (only what it supports). */
    fun values(p: Preset, maxHz: Float, hasRoot: Boolean, sdk: Int = Build.VERSION.SDK_INT): Map<String, String> {
        val m = LinkedHashMap<String, String>()
        m["heat_guard"] = "1"
        when (p) {
            Preset.COOL -> {
                m["refresh"] = "60"
                m["fps_target"] = "60"
                m["game_mode"] = "standard"
                m["anim"] = "0.5"
                m["ram_trim"] = "1"
                m["bg_restrict"] = "1"
                m["wakelock_off"] = "1"
                m["scan_off"] = "1"
            }
            Preset.BALANCED -> {
                m["refresh"] = hz(maxHz, 90)
                m["game_mode"] = "performance"
                m["anim"] = "0.5"
                m["ram_trim"] = "1"
                m["bg_restrict"] = "1"
                m["protect"] = "1"
                m["scan_off"] = "1"
                m["low_latency"] = "1"
            }
            Preset.MAX -> {
                m["refresh"] = hz(maxHz, 165)
                m["game_mode"] = "performance"
                m["anim"] = "0"
                m["kill_bg"] = "1"
                m["bg_restrict"] = "1"
                m["wakelock_off"] = "1"
                m["protect"] = "1"
                m["doze_off"] = "1"
                m["saver_off"] = "1"
                m["scan_off"] = "1"
                m["low_latency"] = "1"
                m["touch"] = "1"
                if (hasRoot) {
                    m["cpu_gov"] = "1"
                    m["gpu_boost"] = "1"
                    m["top_app"] = "1"
                }
            }
            Preset.SAVER -> {
                m["refresh"] = "60"
                m["fps_target"] = "60"
                m["lw_texture"] = "0.80"
                m["game_mode"] = "battery"
                m["battery_saver"] = "1"
                m["anim"] = "0.5"
                m["bg_restrict"] = "1"
                m["wakelock_off"] = "1"
                m["scan_off"] = "1"
            }
        }
        m["game_mode"]?.let { if (it == "standard") m.remove("game_mode") }
        return m.filterKeys { id -> Features[id]?.let { sdk >= it.minSdk && (!it.root || hasRoot) } ?: false }
    }

    /** The game's settings with [p] applied: the preset part is replaced, Focus/monitor/texture kept. */
    fun apply(current: Map<String, String>, p: Preset, maxHz: Float, hasRoot: Boolean): Map<String, String> =
        current.filterKeys { kept(it) } + values(p, maxHz, hasRoot)

    /** The preset the game's settings match right now, if any. */
    fun match(current: Map<String, String>, maxHz: Float, hasRoot: Boolean): Preset? {
        val own = current.filterKeys { !kept(it) }
        return Preset.entries.firstOrNull { p -> values(p, maxHz, hasRoot).filterKeys { !kept(it) } == own }
    }

    // ---------------- profile codes ----------------

    private const val PREFIX = "NOX1-"

    /**
     * A short text code with the game's features, to share or move to another phone. App blocker is
     * left out: its list holds this phone's own apps.
     */
    fun encode(settings: Map<String, String>): String {
        val o = JSONObject()
        settings.filterKeys { it != "app_block" && Features[it] != null }.toSortedMap().forEach { (k, v) -> o.put(k, v) }
        val b = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(o.toString().toByteArray())
        return PREFIX + b
    }

    /**
     * Reads a profile code. Only known features and allowed values are kept, so a code can never carry
     * anything else into the shell commands. Null when the text is not a profile code.
     */
    fun decode(code: String): Map<String, String>? {
        val t = code.trim().substringAfter(PREFIX, "").filter { !it.isWhitespace() }
        if (t.isEmpty() || t.length > 4000) return null
        val json = try {
            JSONObject(String(java.util.Base64.getUrlDecoder().decode(t)))
        } catch (_: Throwable) {
            return null
        }
        val out = LinkedHashMap<String, String>()
        json.keys().forEach { id ->
            val f = Features[id] ?: return@forEach
            if (id == "app_block") return@forEach
            val v = json.optString(id)
            safeValue(f, v)?.let { out[id] = it }
        }
        return out
    }

    internal fun safeValue(f: Feature, v: String): String? = when {
        f.id == "game_filter" -> ColorGrade.decode(v)?.let { ColorGrade.encode(it) }
        f.id == "night_light" -> v.toIntOrNull()?.coerceIn(0, 100)?.toString()
        f.options.isNotEmpty() -> v.takeIf { x -> f.options.any { it.value == x } }
        f.id == "saturation" -> v.toFloatOrNull()?.takeIf { it in 0.5f..2.5f }?.let { "%.1f".format(java.util.Locale.US, it) }
        f.id == "lw_texture" -> v.toFloatOrNull()?.takeIf { it in 0.3f..1f }?.let { "%.2f".format(java.util.Locale.US, it) }
        else -> "1"
    }
}
