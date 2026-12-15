package com.kyro.game.space.gs.service

import android.content.Context
import com.kyro.game.space.gs.core.DataUsage
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.core.SessionRecord
import com.kyro.game.space.gs.monitor.Stats

/** Collects the numbers of one game session for the session report. */
class SessionMeter(ctx: Context, val pkg: String) {
    val start = System.currentTimeMillis()
    private val uid = DataUsage.uidOf(ctx, pkg)
    // Fixed origin for both data readings, so their difference is exactly the session's usage.
    private val dataOrigin = start - 6 * 3_600_000L
    private val dataAtStart: Long? = uid?.let { DataUsage.total(ctx, it, dataOrigin) }

    private var fpsSum = 0L
    private var fpsN = 0
    private var pingSum = 0L
    private var pingN = 0
    var maxTemp = 0f
        private set
    private var batStart = -1
    private var batEnd = -1
    private var charging = false
    var heatEvents = 0
    private val fpsAll = ArrayList<Int>()
    private val points = ArrayList<Pair<Int?, Float>>()

    fun add(s: Stats) {
        if (s.battery in 0..100) {
            if (batStart < 0) batStart = s.battery
            batEnd = s.battery
        }
        if (s.charging) charging = true
        if (s.batTemp > maxTemp) maxTemp = s.batTemp
        // The first seconds are the game loading: not counted in the average FPS.
        val loaded = System.currentTimeMillis() - start > 10_000
        s.fps?.takeIf { it > 0 && loaded }?.let { fpsSum += it; fpsN++; if (fpsAll.size < 20_000) fpsAll += it }
        if (loaded && points.size < 20_000) points += s.fps?.takeIf { it > 0 } to s.batTemp
        s.ping?.takeIf { it > 0 }?.let { pingSum += it; pingN++ }
    }

    fun finish(ctx: Context): SessionRecord {
        val data = if (uid != null && dataAtStart != null) DataUsage.total(ctx, uid, dataOrigin)?.let { (it - dataAtStart).coerceAtLeast(0) } else null
        return SessionRecord(
            pkg = pkg,
            start = start,
            durationMs = System.currentTimeMillis() - start,
            avgFps = if (fpsN > 0) (fpsSum / fpsN).toInt() else null,
            maxTemp = maxTemp,
            batStart = batStart.coerceAtLeast(0),
            batEnd = batEnd.coerceAtLeast(0),
            charging = charging,
            avgPing = if (pingN > 0) (pingSum / pingN).toInt() else null,
            dataBytes = data ?: -1,
            heatEvents = heatEvents,
            features = Prefs.settingsFor(pkg),
            fpsLow = FpsStats.low1(fpsAll),
            fpsStable = FpsStats.stability(fpsAll),
            fpsSeries = FpsStats.series(points.map { it.first }, 60).map { it?.toInt() ?: 0 },
            tempSeries = FpsStats.series(points.map { it.second }, 60).map { it ?: 0f },
        )
    }
}

/** FPS numbers for the session report. */
object FpsStats {
    /** Average of the slowest 1 % of samples (at least one sample). */
    fun low1(fps: List<Int>): Int? {
        if (fps.size < 5) return null
        val n = (fps.size / 100).coerceAtLeast(1)
        return fps.sorted().take(n).average().toInt()
    }

    /** Share of samples within 10 % of the median, 0–100. */
    fun stability(fps: List<Int>): Int? {
        if (fps.size < 5) return null
        val med = fps.sorted()[fps.size / 2]
        if (med <= 0) return null
        return (100 * fps.count { kotlin.math.abs(it - med) <= med * 0.10 } / fps.size)
    }

    /** [values] squeezed into at most [n] points, each the average of its slice (nulls skipped). */
    fun <T : Number> series(values: List<T?>, n: Int): List<Float?> {
        if (values.isEmpty()) return emptyList()
        val k = minOf(n, values.size)
        return List(k) { i ->
            val a = i * values.size / k
            val b = ((i + 1) * values.size / k).coerceAtLeast(a + 1)
            values.subList(a, b).filterNotNull().takeIf { it.isNotEmpty() }?.map { it.toFloat() }?.average()?.toFloat()
        }
    }
}
