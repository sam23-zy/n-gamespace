package com.kyro.game.space.gs.core

import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.os.Build
import android.os.Process
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

/** One finished game session, shown in the session report on Home. */
data class SessionRecord(
    val pkg: String,
    val start: Long,
    val durationMs: Long,
    val avgFps: Int?,
    val maxTemp: Float,
    val batStart: Int,
    val batEnd: Int,
    val charging: Boolean,
    val avgPing: Int?,
    /** Wi-Fi + mobile bytes used by the game during the session, -1 when Android did not allow reading it. */
    val dataBytes: Long,
    val heatEvents: Int,
    /** The game's feature settings during the session (featureId -> value), to use them again later. */
    val features: Map<String, String> = emptyMap(),
    /** FPS of the slowest 1 % of samples (null for old sessions or without FPS). */
    val fpsLow: Int? = null,
    /** Share of samples within 10 % of the usual (median) FPS, 0–100. */
    val fpsStable: Int? = null,
    /** FPS over the session, about 60 points. */
    val fpsSeries: List<Int> = emptyList(),
    /** Battery temperature over the session, same points as [fpsSeries]. */
    val tempSeries: List<Float> = emptyList(),
) {
    val batteryUsed: Int get() = batStart - batEnd

    fun toJson(): JSONObject = JSONObject()
        .put("pkg", pkg).put("start", start).put("dur", durationMs)
        .put("fps", avgFps ?: -1).put("temp", maxTemp.toDouble())
        .put("b0", batStart).put("b1", batEnd).put("chg", charging)
        .put("ping", avgPing ?: -1).put("data", dataBytes).put("heat", heatEvents)
        .put("feat", JSONObject(features))
        .put("fl", fpsLow ?: -1).put("fs", fpsStable ?: -1)
        .put("fser", fpsSeries.joinToString(","))
        .put("tser", tempSeries.joinToString(",") { "%.1f".format(java.util.Locale.US, it) })

    companion object {
        fun fromJson(o: JSONObject) = SessionRecord(
            pkg = o.getString("pkg"),
            start = o.optLong("start"),
            durationMs = o.optLong("dur"),
            avgFps = o.optInt("fps", -1).takeIf { it >= 0 },
            maxTemp = o.optDouble("temp", 0.0).toFloat(),
            batStart = o.optInt("b0"),
            batEnd = o.optInt("b1"),
            charging = o.optBoolean("chg"),
            avgPing = o.optInt("ping", -1).takeIf { it >= 0 },
            dataBytes = o.optLong("data", -1),
            heatEvents = o.optInt("heat"),
            features = o.optJSONObject("feat")?.let { f -> f.keys().asSequence().associateWith { f.getString(it) } } ?: emptyMap(),
            fpsLow = o.optInt("fl", -1).takeIf { it >= 0 },
            fpsStable = o.optInt("fs", -1).takeIf { it >= 0 },
            fpsSeries = o.optString("fser").split(',').mapNotNull { it.trim().toIntOrNull() },
            tempSeries = o.optString("tser").split(',').mapNotNull { it.trim().toFloatOrNull() },
        )
    }
}

/** History of finished sessions (newest first), kept on the phone only. */
object SessionLog {
    const val MAX = 60
    /** Sessions shorter than this are not saved (Settings › Session, 5 minutes by default). */
    val minMinutes: Int get() = Prefs.sessionMinMinutes.value
    val minMs: Long get() = minMinutes * 60_000L
    private var sp: SharedPreferences? = null
    private val _records = MutableStateFlow<List<SessionRecord>>(emptyList())
    val records: StateFlow<List<SessionRecord>> = _records

    fun init(ctx: Context) {
        val p = ctx.applicationContext.getSharedPreferences("game_space_sessions", Context.MODE_PRIVATE)
        sp = p
        _records.value = try {
            val a = JSONArray(p.getString("records", "[]"))
            List(a.length()) { SessionRecord.fromJson(a.getJSONObject(it)) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun add(r: SessionRecord) {
        val l = (listOf(r) + _records.value).take(MAX)
        _records.value = l
        sp?.edit { putString("records", JSONArray(l.map { it.toJson() }).toString()) }
    }

    fun clear() {
        _records.value = emptyList()
        sp?.edit { remove("records") }
    }

    fun forGame(pkg: String) = _records.value.filter { it.pkg == pkg }

    // ---------------- formatting ----------------

    fun fmtDuration(ms: Long): String {
        val s = ms / 1000
        return when {
            s >= 3600 -> "${s / 3600}h ${s % 3600 / 60}m"
            s >= 60 -> "${s / 60}m ${s % 60}s"
            else -> "${s}s"
        }
    }

    fun fmtBytes(b: Long): String = when {
        b < 0 -> "—"
        b < 1024 * 1024 -> "${(b / 1024).coerceAtLeast(if (b > 0) 1 else 0)} KB"
        b < 1024L * 1024 * 1024 -> "%.1f MB".format(java.util.Locale.US, b / 1048576.0)
        else -> "%.2f GB".format(java.util.Locale.US, b / 1073741824.0)
    }
}

/**
 * Data used by one app (Wi-Fi + mobile), read from Android's own network statistics.
 * Needs usage access; Game Space grants it to itself through the core when it can.
 */
object DataUsage {
    fun hasAccess(ctx: Context): Boolean = try {
        val ops = ctx.getSystemService(AppOpsManager::class.java)
        val mode = if (Build.VERSION.SDK_INT >= 29) ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        else @Suppress("DEPRECATION") ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        mode == AppOpsManager.MODE_ALLOWED
    } catch (_: Throwable) {
        false
    }

    fun uidOf(ctx: Context, pkg: String): Int? = try {
        ctx.packageManager.getApplicationInfo(pkg, 0).uid
    } catch (_: Throwable) {
        null
    }

    /**
     * Total bytes the uid has used since [origin], up to now. Two calls with the same origin give the
     * usage in between, without the rounding of Android's 2-hour history buckets.
     */
    fun total(ctx: Context, uid: Int, origin: Long): Long? {
        if (!hasAccess(ctx)) return null
        val nsm = ctx.getSystemService(NetworkStatsManager::class.java) ?: return null
        val end = System.currentTimeMillis() + 3_600_000L
        var sum = 0L
        var any = false
        @Suppress("DEPRECATION")
        for (type in intArrayOf(ConnectivityManager.TYPE_WIFI, ConnectivityManager.TYPE_MOBILE)) {
            try {
                val stats = nsm.queryDetailsForUid(type, null, origin, end, uid)
                val b = NetworkStats.Bucket()
                while (stats.hasNextBucket()) {
                    stats.getNextBucket(b)
                    sum += b.rxBytes + b.txBytes
                }
                stats.close()
                any = true
            } catch (_: Throwable) {
            }
        }
        return if (any) sum else null
    }
}
