package com.kyro.game.space.gs

import com.kyro.game.space.gs.feature.ColorGrade
import com.kyro.game.space.gs.feature.ColorGrade.Grade
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorGradeTest {
    /** Applies a column-major 4x4 SurfaceFlinger matrix to an RGB color. */
    private fun apply(m: FloatArray, r: Float, g: Float, b: Float) = FloatArray(3) { i -> m[i] * r + m[4 + i] * g + m[8 + i] * b + m[12 + i] }

    @Test
    fun neutral_grade_is_identity() {
        val id = floatArrayOf(1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f)
        assertArrayEquals(id, ColorGrade.matrix(Grade()), 1e-5f)
    }

    @Test
    fun grey_stays_grey_and_sliders_do_what_they_say() {
        // Saturation alone keeps greys grey.
        val grey = apply(ColorGrade.matrix(Grade(sat = 1.5f)), .4f, .4f, .4f)
        assertEquals(grey[0], grey[2], 1e-4f)
        // Warm: less blue than red on white; cool: the other way round.
        val warm = apply(ColorGrade.matrix(Grade(warmth = 1f)), 1f, 1f, 1f)
        assertTrue(warm[2] < warm[0])
        val cool = apply(ColorGrade.matrix(Grade(warmth = -1f)), 1f, 1f, 1f)
        assertTrue(cool[0] < cool[2])
        // Shadow lift raises black, contrast keeps mid grey where it is.
        assertTrue(apply(ColorGrade.matrix(Grade(shadow = .1f)), 0f, 0f, 0f)[0] > .09f)
        assertEquals(.5f, apply(ColorGrade.matrix(Grade(contrast = 1.3f)), .5f, .5f, .5f)[1], 1e-4f)
        // Every preset keeps white within reach (no wild blow-out).
        ColorGrade.PRESETS.forEach { (_, _, g) -> apply(ColorGrade.matrix(g), 1f, 1f, 1f).forEach { assertTrue(it < 1.25f) } }
    }

    @Test
    fun values_round_trip_and_are_clamped() {
        assertEquals("hdr", ColorGrade.encode(ColorGrade.preset("hdr")!!))
        val c = Grade(1.3f, 1.1f, -0.4f, 0.05f)
        val v = ColorGrade.encode(c)
        assertTrue(v.startsWith("c:"))
        assertEquals(c, ColorGrade.decode(v))
        assertEquals(Grade(1.6f, 0.8f, 1f, 0.15f), ColorGrade.decode("c:9,0,5,1"))
        assertNull(ColorGrade.decode("c:1,2"))
        assertNull(ColorGrade.decode("unknown"))
    }

    @Test
    fun refusal_is_detected() {
        assertTrue(ColorGrade.refused("Result: Parcel(Error: 0xffffffffffffffff \"Operation not permitted\")"))
        assertFalse(ColorGrade.refused("Result: Parcel(NULL)"))
        assertTrue(ColorGrade.refused(""))
    }
}
