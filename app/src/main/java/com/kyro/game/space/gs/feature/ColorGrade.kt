package com.kyro.game.space.gs.feature

import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.shell.ShellManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Screen color grading for Game filter: saturation, contrast, warmth and shadow lift, turned into one
 * SurfaceFlinger color matrix (`service call SurfaceFlinger 1015`). The matrix is linear: it cannot
 * bend a tone curve like real HDR or a film LUT, so every slider is limited to a range that keeps
 * highlights from washing out.
 *
 * Game filter's value is a preset id ("hdr", "vivid"…) or a custom grade, "c:sat,contrast,warmth,shadow".
 */
object ColorGrade {
    data class Grade(val sat: Float = 1f, val contrast: Float = 1f, val warmth: Float = 0f, val shadow: Float = 0f) {
        fun clamped() = Grade(sat.coerceIn(SAT), contrast.coerceIn(CONTRAST), warmth.coerceIn(WARMTH), shadow.coerceIn(SHADOW))
        val neutral: Boolean get() = this == Grade()
    }

    val SAT = 0.6f..1.6f
    val CONTRAST = 0.8f..1.35f
    val WARMTH = -1f..1f
    val SHADOW = 0f..0.15f

    /** Preset id, label and grade, in the order they are shown. */
    val PRESETS: List<Triple<String, String, Grade>> = listOf(
        Triple("hdr", "HDR look", Grade(1.22f, 1.15f, 0.05f, 0.04f)),
        Triple("cinematic", "Cinematic", Grade(0.88f, 1.12f, 0.25f, 0.02f)),
        Triple("vivid", "Vivid", Grade(1.35f, 1.05f, 0f, 0f)),
        Triple("shadow", "Bright shadows", Grade(1.05f, 0.92f, 0f, 0.09f)),
        Triple("contrast", "HD contrast", Grade(1.1f, 1.2f, 0f, 0f)),
        Triple("warm", "Warm", Grade(1f, 1f, 0.55f, 0f)),
        Triple("cool", "Cool", Grade(1.05f, 1.02f, -0.5f, 0f)),
        Triple("night", "Night", Grade(0.9f, 0.95f, 1f, 0f)),
    )

    fun preset(id: String?): Grade? = PRESETS.firstOrNull { it.first == id }?.third

    /** The grade of a Game filter value; null when it is not one. */
    fun decode(v: String?): Grade? {
        if (v == null) return null
        preset(v)?.let { return it }
        if (!v.startsWith("c:")) return null
        val p = v.removePrefix("c:").split(',').map { it.trim().toFloatOrNull() ?: return null }
        if (p.size != 4) return null
        return Grade(p[0], p[1], p[2], p[3]).clamped()
    }

    /** The value to save: a preset id when the grade is exactly a preset, else a custom grade. */
    fun encode(g: Grade): String {
        val c = g.clamped()
        PRESETS.firstOrNull { close(it.third, c) }?.let { return it.first }
        return "c:" + listOf(c.sat, c.contrast, c.warmth, c.shadow).joinToString(",") { "%.2f".format(Locale.US, it) }
    }

    private fun close(a: Grade, b: Grade) =
        kotlin.math.abs(a.sat - b.sat) < 0.005f && kotlin.math.abs(a.contrast - b.contrast) < 0.005f &&
            kotlin.math.abs(a.warmth - b.warmth) < 0.005f && kotlin.math.abs(a.shadow - b.shadow) < 0.005f

    /**
     * The 4×4 matrix, column by column as SurfaceFlinger takes it (the last column adds a constant).
     * Order: saturation (keeps brightness, Rec.709 weights) → warmth → contrast around mid grey → shadow lift.
     */
    fun matrix(g0: Grade): FloatArray {
        val g = g0.clamped()
        val s = g.sat
        val lr = 0.2126f * (1 - s); val lg = 0.7152f * (1 - s); val lb = 0.0722f * (1 - s)
        val sat = arrayOf(
            floatArrayOf(lr + s, lg, lb),
            floatArrayOf(lr, lg + s, lb),
            floatArrayOf(lr, lg, lb + s),
        )
        // Warm: less blue (and a touch less green); cool: less red. Gains stay ≤ 1, so nothing clips.
        val w = g.warmth
        val gain = if (w >= 0) floatArrayOf(1f, 1f - 0.07f * w, 1f - 0.24f * w)
        else floatArrayOf(1f + 0.16f * w, 1f + 0.03f * w, 1f)
        // Contrast c around 0.5, then lift l: y = x·a + b
        val c = g.contrast
        val l = g.shadow
        val a = c * (1 - l)
        val b = 0.5f * (1 - c) * (1 - l) + l
        val rows = Array(3) { i -> FloatArray(3) { j -> sat[i][j] * gain[i] * a } }
        return floatArrayOf(
            rows[0][0], rows[1][0], rows[2][0], 0f,
            rows[0][1], rows[1][1], rows[2][1], 0f,
            rows[0][2], rows[1][2], rows[2][2], 0f,
            b, b, b, 1f,
        )
    }

    fun command(g: Grade): String =
        "service call SurfaceFlinger 1015 i32 1 " + matrix(g).joinToString(" ") { "f " + "%.4f".format(Locale.US, it) }

    const val OFF = "service call SurfaceFlinger 1015 i32 0"

    /** SurfaceFlinger refused the call (newer Android limits these calls to the system). */
    fun refused(out: String): Boolean =
        out.contains("Error", true) || out.contains("not permitted", true) || out.contains("Exception") || !out.contains("Parcel")

    // ---------------- live preview while a slider moves ----------------

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val queue = Channel<Grade?>(Channel.CONFLATED)
    @Volatile private var started = false

    /** Shows [g] on screen right away (null = filter off), at most ~6 times a second; the newest wins. */
    fun preview(g: Grade?) {
        if (!started) synchronized(this) {
            if (!started) {
                started = true
                scope.launch {
                    for (next in queue) {
                        val sh = ShellManager.shell() ?: continue
                        val r = sh.exec(if (next == null || next.neutral) OFF else command(next), 4_000)
                        if (next != null && !next.neutral) Prefs.setColorSupport(if (refused(r.out)) Prefs.COLOR_BLOCKED else Prefs.COLOR_FULL)
                        delay(150)
                    }
                }
            }
        }
        queue.trySend(g)
    }
}
