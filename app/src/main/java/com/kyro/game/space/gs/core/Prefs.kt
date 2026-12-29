package com.kyro.game.space.gs.core

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

object Prefs {
    private lateinit var sp: SharedPreferences

    /** Feature values used for a game that has no settings of its own yet. */
    val DEFAULTS: Map<String, String> = mapOf(
        "game_mode" to "performance",
        "kill_bg" to "1",
        "headsup_off" to "1",
        "protect" to "1",
        "heat_guard" to "1",
        "hud" to "full",
    )

    private val _games = MutableStateFlow<List<String>>(emptyList())
    val games: StateFlow<List<String>> = _games

    /** package -> (featureId -> value). Missing feature = off. */
    private val _gameSettings = MutableStateFlow<Map<String, Map<String, String>>>(emptyMap())
    val gameSettings: StateFlow<Map<String, Map<String, String>>> = _gameSettings

    private val _playtime = MutableStateFlow<Map<String, Long>>(emptyMap())
    val playtime: StateFlow<Map<String, Long>> = _playtime

    private val _lastGame = MutableStateFlow<String?>(null)
    val lastGameFlow: StateFlow<String?> = _lastGame

    private val _effects = MutableStateFlow(true)
    val effects: StateFlow<Boolean> = _effects

    /** In-game floating window (bubble + live panel) during a session. */
    private val _floating = MutableStateFlow(true)
    val floating: StateFlow<Boolean> = _floating

    fun setFloating(v: Boolean) {
        _floating.value = v; sp.edit { putBoolean("floating", v) }
    }

    /** Opacity of the floating panel's background (0.7 – 0.94). */
    private val _panelAlpha = MutableStateFlow(0.86f)
    val panelAlpha: StateFlow<Float> = _panelAlpha

    fun setPanelAlpha(v: Float) {
        _panelAlpha.value = v; sp.edit { putFloat("panel_alpha", v) }
    }

    /** Feature tags the user turned off in Game Space settings (SOME PHONES, HEAT, EXP, ROOT, API). */
    private val _hiddenTags = MutableStateFlow<Set<String>>(emptySet())
    val hiddenTags: StateFlow<Set<String>> = _hiddenTags

    fun setTagShown(tag: String, shown: Boolean) {
        val v = if (shown) _hiddenTags.value - tag else _hiddenTags.value + tag
        _hiddenTags.value = v; sp.edit { putStringSet("hidden_tags", v) }
    }

    /** Apps last chosen for App blocker of [pkg], kept when the blocker is switched off. */
    fun lastBlocked(pkg: String): String? = sp.getString("app_block_last_$pkg", null)
    fun setLastBlocked(pkg: String, list: String?) = sp.edit { putString("app_block_last_$pkg", list) }

    /** Where the floating bubble was left (x, y in px; -1 = default). */
    var bubbleX: Int
        get() = sp.getInt("bubble_x", -1)
        set(v) = sp.edit { putInt("bubble_x", v) }
    var bubbleY: Int
        get() = sp.getInt("bubble_y", -1)
        set(v) = sp.edit { putInt("bubble_y", v) }

    fun init(ctx: Context) {
        sp = ctx.getSharedPreferences("game_space", Context.MODE_PRIVATE)
        _games.value = readArray("games")
        _gameSettings.value = readNested("game_settings")
        _playtime.value = readObject("playtime").mapValues { it.value.toLongOrNull() ?: 0L }
        _lastGame.value = sp.getString("last_game", null)
        _effects.value = sp.getBoolean("effects", true)
        _floating.value = sp.getBoolean("floating", true)
        _hiddenTags.value = sp.getStringSet("hidden_tags", emptySet())?.toSet() ?: emptySet()
        _recordSessions.value = sp.getBoolean("record_sessions", true)
        _colorSupport.value = sp.getString("color_support", "") ?: ""
        _sessionMinMinutes.value = sp.getInt("session_min_minutes", 5).let { if (it in SESSION_MIN_CHOICES) it else 5 }
        _panelAlpha.value = sp.getFloat("panel_alpha", 0.86f).let { if (it < 0.7f) 0.7f else it }
    }

    // ---- games ----
    const val MAX_GAMES = 20

    fun addGame(pkg: String): Boolean {
        if (pkg in _games.value) return true
        if (_games.value.size >= MAX_GAMES) return false
        val l = _games.value + pkg
        _games.value = l; writeArray("games", l)
        return true
    }

    fun removeGame(pkg: String) {
        val l = _games.value - pkg
        _games.value = l; writeArray("games", l)
        if (lastGame == pkg) lastGame = l.firstOrNull()
    }

    var lastGame: String?
        get() = _lastGame.value
        set(v) {
            _lastGame.value = v; sp.edit { putString("last_game", v) }
        }

    /** Game last selected in Game Space (not necessarily played). */
    var selectedGame: String?
        get() = sp.getString("selected_game", null)
        set(v) = sp.edit { putString("selected_game", v) }

    // ---- per-game feature settings ----
    fun settingsFor(pkg: String?): Map<String, String> =
        pkg?.let { _gameSettings.value[it] } ?: DEFAULTS

    fun setFeature(pkg: String, id: String, value: String?) {
        val m = settingsFor(pkg).toMutableMap()
        if (value == null) m.remove(id) else m[id] = value
        putGame(pkg, m)
    }

    fun putGame(pkg: String, map: Map<String, String>) {
        val all = _gameSettings.value.toMutableMap()
        all[pkg] = map
        _gameSettings.value = all
        sp.edit { putString("game_settings", JSONObject(all.mapValues { JSONObject(it.value) }).toString()) }
    }

    fun resetGame(pkg: String) = putGame(pkg, DEFAULTS)

    // ---- playtime ----
    fun addPlaytime(pkg: String, ms: Long) {
        val m = _playtime.value.toMutableMap()
        m[pkg] = (m[pkg] ?: 0L) + ms
        _playtime.value = m
        sp.edit { putString("playtime", JSONObject(m.mapValues { it.value.toString() }).toString()) }
    }

    // ---- settings ----
    /** auto | root | shizuku | adb */
    var backend: String
        get() = sp.getString("backend", "auto") ?: "auto"
        set(v) = sp.edit { putString("backend", v) }

    var autoStopBackground: Boolean
        get() = sp.getBoolean("auto_stop_bg", true)
        set(v) = sp.edit { putBoolean("auto_stop_bg", v) }

    fun setEffects(v: Boolean) {
        _effects.value = v; sp.edit { putBoolean("effects", v) }
    }

    var rootAllowed: Boolean
        get() = sp.getBoolean("root_allowed", false)
        set(v) = sp.edit { putBoolean("root_allowed", v) }

    var adbPaired: Boolean
        get() = sp.getBoolean("adb_paired", false)
        set(v) = sp.edit { putBoolean("adb_paired", v) }

    var adbLastPort: Int
        get() = sp.getInt("adb_port", 0)
        set(v) = sp.edit { putInt("adb_port", v) }

    /** Plant a persistent LibADB daemon so it keeps working after wireless debugging is turned off. */
    var adbDaemon: Boolean
        get() = sp.getBoolean("adb_daemon", true)
        set(v) = sp.edit { putBoolean("adb_daemon", v) }

    /** Shared secret the daemon requires, so no other app can use its shell access. Kept across restarts. */
    var adbDaemonToken: String
        get() = sp.getString("adb_daemon_token", "") ?: ""
        set(v) = sp.edit { putString("adb_daemon_token", v) }

    /** The localhost port the daemon listens on. Kept so the app can reconnect without re-pairing. */
    var adbDaemonPort: Int
        get() = sp.getInt("adb_daemon_port", 0)
        set(v) = sp.edit { putInt("adb_daemon_port", v) }

    /** The "Before you play" notice was confirmed. */
    var firstVisitSeen: Boolean
        get() = sp.getBoolean("first_visit_seen", false)
        set(v) = sp.edit { putBoolean("first_visit_seen", v) }

    /** The NOX intro animation when Game Space is opened from Home. */
    var introOn: Boolean
        get() = sp.getBoolean("intro_on", true)
        set(v) = sp.edit { putBoolean("intro_on", v) }

    /** The intro's sound (it is always silent when the phone is on silent or vibrate, or music is playing). */
    var introSound: Boolean
        get() = sp.getBoolean("intro_sound", true)
        set(v) = sp.edit { putBoolean("intro_sound", v) }

    /** Save a report (FPS, temperature, battery, data) for each game session. */
    private val _recordSessions = MutableStateFlow(true)
    val recordSessions: StateFlow<Boolean> = _recordSessions

    fun setRecordSessions(v: Boolean) {
        _recordSessions.value = v; sp.edit { putBoolean("record_sessions", v) }
    }

    /** Whether full color grading (SurfaceFlinger color matrix) works here: [COLOR_FULL], [COLOR_BLOCKED] or "" (not known yet). */
    const val COLOR_FULL = "full"
    const val COLOR_BLOCKED = "blocked"
    private val _colorSupport = MutableStateFlow("")
    val colorSupport: StateFlow<String> = _colorSupport

    fun setColorSupport(v: String) {
        if (_colorSupport.value == v) return
        _colorSupport.value = v; sp.edit { putString("color_support", v) }
    }

    /** Sessions shorter than this many minutes are not saved in the Session report. */
    val SESSION_MIN_CHOICES = listOf(1, 3, 5, 10, 15)
    private val _sessionMinMinutes = MutableStateFlow(5)
    val sessionMinMinutes: StateFlow<Int> = _sessionMinMinutes

    fun setSessionMinMinutes(v: Int) {
        _sessionMinMinutes.value = v; sp.edit { putInt("session_min_minutes", v) }
    }

    /** The one-time rating prompt (shown after Game Space is opened) was already shown. */
    var ratePromptShown: Boolean
        get() = sp.getBoolean("rate_prompt_shown", false)
        set(v) = sp.edit { putBoolean("rate_prompt_shown", v) }

    /** The user already chose to rate the app (from Settings or the prompt). */
    var rated: Boolean
        get() = sp.getBoolean("rated", false)
        set(v) = sp.edit { putBoolean("rated", v) }

    var textureTipSeen: Boolean
        get() = sp.getBoolean("texture_tip", false)
        set(v) = sp.edit { putBoolean("texture_tip", v) }

    // ---- crash-safe revert journal ----
    var pendingRevert: List<String>
        get() = readArray("revert")
        set(v) = writeArray("revert", v)

    // ---- helpers ----
    private fun readArray(key: String): List<String> = try {
        val a = JSONArray(sp.getString(key, "[]"))
        List(a.length()) { a.getString(it) }
    } catch (_: Exception) {
        emptyList()
    }

    private fun writeArray(key: String, list: List<String>) =
        sp.edit { putString(key, JSONArray(list).toString()) }

    private fun readObject(key: String): Map<String, String> = try {
        val o = JSONObject(sp.getString(key, "{}") ?: "{}")
        o.keys().asSequence().associateWith { o.getString(it) }
    } catch (_: Exception) {
        emptyMap()
    }

    private fun readNested(key: String): Map<String, Map<String, String>> = try {
        val o = JSONObject(sp.getString(key, "{}") ?: "{}")
        o.keys().asSequence().associateWith { k ->
            val inner = o.getJSONObject(k)
            inner.keys().asSequence().associateWith { inner.getString(it) }
        }
    } catch (_: Exception) {
        emptyMap()
    }

    fun fmtPlaytime(ms: Long): String {
        val m = ms / 60000
        return if (m >= 60) "${m / 60}h ${m % 60}m" else "${m}m"
    }
}
