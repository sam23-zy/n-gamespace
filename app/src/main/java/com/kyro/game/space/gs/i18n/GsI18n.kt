package com.kyro.game.space.gs.i18n

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Translates the Game Space UI into Nox's four languages (en, id, ms, fil).
 *
 * The English text in the code is the key, so screens keep their original strings and translation
 * happens where text is shown (Text, toasts, notifications). Keys may hold {0}, {1}… placeholders
 * for values that are filled in at runtime. The language is Nox's own `app_language` setting, so
 * changing it in Game Space or in NOX settings changes both.
 */
object GsI18n {
    const val PREFS = "kyro_game_space_prefs"
    const val KEY = "app_language"
    val CODES = listOf("en", "id", "ms", "fil")

    private val _lang = MutableStateFlow("en")
    val lang: StateFlow<String> = _lang

    private var prefs: SharedPreferences? = null
    // Kept as a field: SharedPreferences holds listeners weakly.
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { p, k ->
        if (k == KEY) _lang.value = normalize(p.getString(KEY, "en"))
    }

    fun init(ctx: Context) {
        val p = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        _lang.value = normalize(p.getString(KEY, "en"))
        p.registerOnSharedPreferenceChangeListener(listener)
    }

    fun set(code: String) {
        val c = normalize(code)
        _lang.value = c
        prefs?.edit()?.putString(KEY, c)?.apply()
    }

    private fun normalize(code: String?): String = when (code?.lowercase()) {
        "id", "in" -> "id"
        "ms" -> "ms"
        "fil", "tl" -> "fil"
        else -> "en"
    }

    private fun column(code: String) = when (code) {
        "id" -> 1
        "ms" -> 2
        "fil" -> 3
        else -> 0
    }

    // ---------------- tables ----------------

    private class Template(val regex: Regex, val holes: List<Int>, val row: Array<String>)

    private val exact = HashMap<String, Array<String>>()
    private val upper = HashMap<String, Array<String>>()
    private val templates = ArrayList<Template>()
    private val hole = Regex("""\{(\d+)\}""")

    init {
        for (row in GsStrings.rows()) {
            val en = row[0]
            if (hole.containsMatchIn(en)) {
                val order = hole.findAll(en).map { it.groupValues[1].toInt() }.toList()
                val pattern = StringBuilder("^")
                var last = 0
                for (m in hole.findAll(en)) {
                    pattern.append(Regex.escape(en.substring(last, m.range.first)))
                    pattern.append("(.+?)")
                    last = m.range.last + 1
                }
                pattern.append(Regex.escape(en.substring(last))).append("$")
                templates += Template(Regex(pattern.toString()), order, row)
            } else {
                exact[en] = row
                upper.putIfAbsent(en.uppercase(), row)
            }
        }
        // Longer templates first, so the most specific one wins.
        templates.sortByDescending { it.row[0].length }
    }

    private val cache = HashMap<String, String>()
    private var cacheLang = "en"

    /** Translates [text] into the current language; unknown text is returned unchanged. */
    fun t(text: String): String = t(text, _lang.value)

    @Synchronized
    fun t(text: String, code: String): String {
        if (code == "en" || text.isBlank()) return text
        if (cacheLang != code) {
            cache.clear(); cacheLang = code
        }
        cache[text]?.let { return it }
        val out = translate(text, column(code), 0)
        if (cache.size > 2000) cache.clear()
        cache[text] = out
        return out
    }

    private fun translate(s: String, col: Int, depth: Int): String {
        if (depth > 6 || s.isBlank()) return s
        exact[s]?.let { return it[col] }
        if (s.any { it.isLetter() } && s == s.uppercase()) upper[s]?.let { return it[col].uppercase() }
        // keep surrounding whitespace
        val trimmed = s.trim()
        if (trimmed.length != s.length && trimmed.isNotEmpty()) {
            val start = s.indexOf(trimmed)
            return s.substring(0, start) + translate(trimmed, col, depth + 1) + s.substring(start + trimmed.length)
        }
        // templates with runtime values
        for (tp in templates) {
            val m = tp.regex.find(s) ?: continue
            val values = m.groupValues.drop(1).map { translate(it, col, depth + 1) }
            var res = tp.row[col]
            tp.holes.forEachIndexed { i, n -> res = res.replace("{$n}", values.getOrElse(i) { "" }) }
            return res
        }
        // multi-line text: translate line by line
        if ('\n' in s) return s.split('\n').joinToString("\n") { translate(it, col, depth + 1) }
        // "A • B" / "A · B": translate each part
        for (sep in SEPARATORS) {
            if (sep.containsMatchIn(s)) {
                val parts = sep.split(s)
                val glue = sep.findAll(s).map { it.value }.toList()
                val sb = StringBuilder(translate(parts[0], col, depth + 1))
                for (i in 1 until parts.size) sb.append(glue[i - 1]).append(translate(parts[i], col, depth + 1))
                return sb.toString()
            }
        }
        // leading symbols such as "✓ " or "⚡ "
        val lead = LEAD.find(s)
        if (lead != null && lead.value.length < s.length) {
            return lead.value + translate(s.substring(lead.value.length), col, depth + 1)
        }
        return s
    }

    private val SEPARATORS = listOf(Regex("""\s+•\s+"""), Regex("""\s+·\s+"""))
    private val LEAD = Regex("""^[^\p{L}\p{N}(+\-]+""")
}

/** Shorthand for [GsI18n.t]. */
fun tr(text: String): String = GsI18n.t(text)
