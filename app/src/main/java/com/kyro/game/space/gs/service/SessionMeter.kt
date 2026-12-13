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

    fun add(s: Stats) {
        if (s.battery in 0..100) {
            if (batStart < 0) batStart = s.battery
            batEnd = s.battery
        }
        if (s.charging) charging = true
        if (s.batTemp > maxTemp) maxTemp = s.batTemp
        // The first seconds are the game loading: not counted in the average FPS.
        s.fps?.takeIf { it > 0 && System.currentTimeMillis() - start > 10_000 }?.let { fpsSum += it; fpsN++ }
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
        )
    }
}
