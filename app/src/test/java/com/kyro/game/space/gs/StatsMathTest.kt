package com.kyro.game.space.gs

import com.kyro.game.space.gs.monitor.StatsMonitor
import com.kyro.game.space.gs.monitor.scoreOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsMathTest {
    private val sec = 1_000_000_000L

    private fun frames(fps: Int, seconds: Double, end: Long, keep: Int = 128): List<Long> {
        val n = (fps * seconds).toInt()
        val step = sec / fps
        return (0 until n).map { end - (n - 1 - it) * step }.takeLast(keep)
    }

    @Test
    fun fpsFromTimestamps_60_and_120() {
        val now = 100 * sec
        assertEquals(60, StatsMonitor.fpsFromTimestamps(frames(60, 3.0, now - 5_000_000), now).toDouble(), 1.0)
        // 128 frames at 120 fps cover only ~1.06 s
        val f120 = StatsMonitor.fpsFromTimestamps(frames(120, 3.0, now - 2_000_000), now)
        assertTrue("got $f120", f120 in 118..121)
        // 144 fps: buffer covers < 1 s
        val f144 = StatsMonitor.fpsFromTimestamps(frames(144, 3.0, now - 2_000_000), now)
        assertTrue("got $f144", f144 in 142..146)
    }

    @Test
    fun fpsFromTimestamps_paused_is_zero() {
        val now = 100 * sec
        assertEquals(0, StatsMonitor.fpsFromTimestamps(frames(60, 2.0, now - 3 * sec), now))
    }

    private fun assertEquals(expected: Int, actual: Double, delta: Double) = org.junit.Assert.assertEquals(expected.toDouble(), actual, delta)

    @Test
    fun blastSurfaceViewIsTriedFirst() {
        val list = listOf(
            "com.game/com.game.Main#120",
            "SurfaceView[com.game/com.game.Main]#121",
            "SurfaceView[com.game/com.game.Main](BLAST)#122",
        )
        assertEquals("SurfaceView[com.game/com.game.Main](BLAST)#122", StatsMonitor.rankLayers(list).first())
    }

    @Test
    fun score() {
        assertEquals(100, scoreOf(33f, 40, 20, 90, false))
        assertTrue(scoreOf(46f, 92, 95, 10, false) < 30)
        val mid = scoreOf(41f, 75, 70, 50, false)
        assertTrue("got $mid", mid in 45..75)
    }
}
