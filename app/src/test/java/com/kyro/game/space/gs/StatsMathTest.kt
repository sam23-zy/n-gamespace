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

    @Test
    fun timeStatsFrames_picks_the_games_busiest_layer() {
        val dump = """
            SurfaceFlinger TimeStats:
            statsStart = 100
            totalFrames = 99999
            displayRefreshRate = 120 fps
            renderRate = 60 fps
            layerName = com.other.app/com.other.Main#12
            packageName = com.other.app
            totalFrames = 5000
            layerName = com.game/com.game.Main#20
            packageName = com.game
            totalFrames = 30
            layerName = SurfaceView[com.game/com.game.Main]@0(BLAST)#21
            packageName = com.game
            totalFrames = 1200
            averageFPS = 59.900
            displayRefreshRate = 120 fps
            renderRate = 120 fps
            layerName = SurfaceView[com.game/com.game.Main]@0(BLAST)#21
            packageName = com.game
            totalFrames = 300
        """.trimIndent()
        assertEquals("SurfaceView[com.game/com.game.Main]@0(BLAST)#21" to 1500L, StatsMonitor.timeStatsFrames(dump, "com.game"))
        assertEquals(null, StatsMonitor.timeStatsFrames(dump, "com.missing"))
    }

    @Test
    fun fpsHelper_task_id_and_parse() {
        val stack = """
            RootTask id=31 bounds=[0,0][1268,2756] displayId=0 userId=0
              taskId=31: com.activision.callofduty.shooter/com.unity3d.player.UnityPlayerActivity bounds=[0,0][1268,2756] userId=0 visible=true
            RootTask id=1 bounds=[0,0][1268,2756] displayId=0 userId=0
              taskId=2: com.miui.home/.launcher.Launcher bounds=[0,0][1268,2756] userId=0 visible=false
        """.trimIndent()
        assertEquals(31, com.kyro.game.space.gs.monitor.FpsHelper.taskIdOf(stack, "com.activision.callofduty.shooter"))
        val recents = "  * Recent #0: Task{8a1b2c3 #47 type=standard A=10234:com.game.x}\n  * Recent #1: Task{1 #3 type=home I=com.miui.home/.launcher.Launcher}"
        assertEquals(47, com.kyro.game.space.gs.monitor.FpsHelper.taskIdOf(recents, "com.game.x"))
        assertEquals(null, com.kyro.game.space.gs.monitor.FpsHelper.taskIdOf(recents, "com.game"))

        val now = 1_000_000L
        assertEquals(60 to "ok", com.kyro.game.space.gs.monitor.FpsHelper.parse("${now - 500} 59.7", now))
        assertEquals(null to "stale", com.kyro.game.space.gs.monitor.FpsHelper.parse("${now - 9_000} 59.7", now))
        assertEquals(null to "wait", com.kyro.game.space.gs.monitor.FpsHelper.parse("READY 123", now))
        assertEquals(null to "wait", com.kyro.game.space.gs.monitor.FpsHelper.parse("", now))
        assertTrue(com.kyro.game.space.gs.monitor.FpsHelper.parse("ERR NoSuchMethodError: x", now).second.startsWith("err"))
    }

    @Test
    fun layerName_android17_form() {
        assertEquals("com.nox.gamespace/com.kyro.game.space.MainActivity#89759",
            StatsMonitor.layerName("RequestedLayerState{4f6a144 com.nox.gamespace/com.kyro.game.space.MainActivity#89759 parentId=89750}"))
        assertEquals("VRI-com.nox.gamespace/com.kyro.game.space.MainActivity#89760",
            StatsMonitor.layerName("RequestedLayerState{VRI-com.nox.gamespace/com.kyro.game.space.MainActivity#89760 parentId=89759}"))
        assertEquals("SurfaceView[com.game/com.game.Main](BLAST)#122", StatsMonitor.layerName("SurfaceView[com.game/com.game.Main](BLAST)#122"))
    }

    private fun tlFrame(layer: String, token: Long, pid: Int, present: Double, state: String = "Presented") = listOf(
        "Display Frame $token",
        "Actual  \t|\t     ${present - 10}\t|\t     ${present - 8}\t|\t     $present",
        "    Layer - TX - $layer",
        "    Token: $token",
        "    Owner Pid : $pid",
        "    Present State : $state",
        "    Actual  \t|\t      0.00\t|\t      6.59\t|\t     $present",
    ).joinToString("\n")

    @Test
    fun timelineFrames_counts_the_games_presented_frames() {
        // Game (pid 500, Unity: Token -1) at 60 fps on a 120 Hz screen, keyboard (pid 9) at 120, one dropped frame.
        val sb = StringBuilder()
        var token = 1000L
        for (i in 0 until 120) {
            val t = 10.0 + i * 8.333
            sb.append(tlFrame("VRI-InputMethod#1", token++, 9, t)).append('\n')
            if (i % 2 == 0) sb.append(tlFrame("SurfaceView[com.game/com.game.Main]#7", -1, 500, t, if (i == 40) "Dropped" else "Presented")).append('\n')
        }
        val r = StatsMonitor.timelineFrames(sb.toString(), setOf(500), "com.game")!!
        assertTrue(r.found)
        assertEquals(60.0, r.fps.toDouble(), 2.0)
        // Another app: frames on screen but none of it.
        assertEquals(StatsMonitor.Companion.Timeline(0, false), StatsMonitor.timelineFrames(sb.toString(), setOf(77), "com.other"))
        assertEquals(null, StatsMonitor.timelineFrames("", setOf(500), "com.game"))
    }

    @Test
    fun timelineFrames_paused_game_is_zero() {
        // The game drew until 500 ms, then only the overlay kept drawing for 2 more seconds.
        val sb = StringBuilder()
        for (i in 0 until 30) sb.append(tlFrame("SurfaceView[com.game/com.game.Main]#7", -1, 500, 10.0 + i * 16.6)).append('\n')
        for (i in 0 until 3) sb.append(tlFrame("VRI-com.nox.gamespace#3", 5000L + i, 9, 1500.0 + i * 1000)).append('\n')
        val r = StatsMonitor.timelineFrames(sb.toString(), setOf(500), "com.game")!!
        assertEquals(StatsMonitor.Companion.Timeline(0, true), r)
    }
}
