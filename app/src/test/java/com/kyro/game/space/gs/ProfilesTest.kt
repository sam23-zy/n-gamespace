package com.kyro.game.space.gs

import com.kyro.game.space.gs.feature.Preset
import com.kyro.game.space.gs.feature.Profiles
import com.kyro.game.space.gs.service.FpsStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProfilesTest {
    @Test
    fun codeRoundTrip_dropsAppBlocker() {
        val m = mapOf("refresh" to "90", "game_mode" to "performance", "saturation" to "1.2", "dnd" to "1", "app_block" to "com.a,com.b")
        val code = Profiles.encode(m)
        assertTrue(code.startsWith("NOX1-"))
        assertEquals(m - "app_block", Profiles.decode(code))
        assertEquals(m - "app_block", Profiles.decode("  \n$code\n"))
    }

    @Test
    fun codeRejectsUnsafeValues() {
        val evil = """{"game_mode":"performance; rm -rf /","dns":"evil.com","refresh":"60","unknown":"1","saturation":"9","bg_restrict":"x; reboot"}"""
        val code = "NOX1-" + java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(evil.toByteArray())
        assertEquals(mapOf("refresh" to "60", "bg_restrict" to "1"), Profiles.decode(code))
        assertNull(Profiles.decode("hello"))
        assertNull(Profiles.decode("NOX1-!!!"))
    }

    @Test
    fun presetKeepsFocusAndIsDetected() {
        val cur = mapOf("dnd" to "1", "hud" to "full", "perf_mode" to "1", "refresh" to "120", "light_texture" to "2")
        val cool = Profiles.apply(cur, Preset.COOL, 120f, false)
        assertEquals("1", cool["dnd"]); assertEquals("full", cool["hud"]); assertEquals("2", cool["light_texture"])
        assertFalse(cool.containsKey("perf_mode"))
        assertEquals("60", cool["refresh"])
        assertEquals(Preset.COOL, Profiles.match(cool, 120f, false))
        val max = Profiles.apply(cur, Preset.MAX, 120f, false)
        assertEquals("120", max["refresh"])
        assertFalse(max.containsKey("cpu_gov")) // no root
        assertEquals(Preset.MAX, Profiles.match(max, 120f, false))
        assertEquals("90", Profiles.values(Preset.BALANCED, 144f, false)["refresh"])
        assertEquals("60", Profiles.values(Preset.BALANCED, 60f, false)["refresh"])
        assertNull(Profiles.match(cur, 120f, false))
    }

    @Test
    fun fpsStats() {
        val fps = List(97) { 60 } + listOf(20, 25, 30)
        assertEquals(20, FpsStats.low1(fps))
        assertEquals(97, FpsStats.stability(fps))
        val s = FpsStats.series(List(600) { it % 2 * 60 }, 60)
        assertEquals(60, s.size)
        assertEquals(30f, s[0]!!, 0.01f)
        assertEquals(listOf(1f, null), FpsStats.series(listOf(1, null), 60))
    }
}
