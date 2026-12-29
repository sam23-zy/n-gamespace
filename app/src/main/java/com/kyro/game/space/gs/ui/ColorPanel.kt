package com.kyro.game.space.gs.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.feature.AppliedFeature
import com.kyro.game.space.gs.feature.ColorGrade
import com.kyro.game.space.gs.feature.ColorGrade.Grade

/**
 * The COLOR tab of the floating panel: Game filter presets and sliders that change the screen while
 * the game runs. Moving a slider shows the result at once; the value is saved for the game when the
 * finger lets go. Where the phone blocks the color matrix, Android's color mode and Night light are
 * offered instead.
 */
@Composable
internal fun ColorTab(pkg: String, sel: Map<String, String>, applied: Map<String, AppliedFeature>) {
    val support by Prefs.colorSupport.collectAsState()
    val v = sel["game_filter"]
    val saved = ColorGrade.decode(v)
    var g by remember(v) { mutableStateOf(saved ?: Grade()) }
    val blocked = support == Prefs.COLOR_BLOCKED

    fun save() = setFeature(pkg, "game_filter", if (g.neutral) null else ColorGrade.encode(g))
    fun show(n: Grade) { g = n; ColorGrade.preview(n) }

    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        if (!blocked) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Color grading", color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    val a = applied["game_filter"]
                    Text(
                        when {
                            a != null && !a.ok -> "Not applied" + (a.note?.let { " • $it" } ?: "")
                            v == null -> "Off"
                            saved != null && ColorGrade.preset(v) == null -> "Custom"
                            else -> ColorGrade.PRESETS.firstOrNull { it.first == v }?.second ?: ""
                        },
                        color = if (a != null && !a.ok) GS.RedSoft else GS.Faint, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                NeonSwitch(v != null) { on ->
                    if (on) { show(ColorGrade.preset("hdr")!!); setFeature(pkg, "game_filter", "hdr") }
                    else { g = Grade(); setFeature(pkg, "game_filter", null) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.hScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ColorGrade.PRESETS.forEach { (id, label, grade) ->
                    Chip(label, v == id) { show(grade); setFeature(pkg, "game_filter", id) }
                }
                if (v != null && saved != null && ColorGrade.preset(v) == null) Chip("Custom", true) {}
            }
            Spacer(Modifier.height(8.dp))
            GradeSlider("Saturation", "${(g.sat * 100).toInt()}%", g.sat, ColorGrade.SAT, { show(g.copy(sat = it)) }, ::save)
            GradeSlider("Contrast", "${(g.contrast * 100).toInt()}%", g.contrast, ColorGrade.CONTRAST, { show(g.copy(contrast = it)) }, ::save)
            GradeSlider(
                "Warmth",
                when {
                    g.warmth > 0.02f -> "Warm {0}".replace("{0}", "${(g.warmth * 100).toInt()}")
                    g.warmth < -0.02f -> "Cool {0}".replace("{0}", "${(-g.warmth * 100).toInt()}")
                    else -> "Neutral"
                },
                g.warmth, ColorGrade.WARMTH, { show(g.copy(warmth = it)) }, ::save,
            )
            GradeSlider("Shadows", "+${(g.shadow / ColorGrade.SHADOW.endInclusive * 100).toInt()}", g.shadow, ColorGrade.SHADOW, { show(g.copy(shadow = it)) }, ::save)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Very high values can wash out bright areas.",
                    color = GS.Faint, fontSize = 10.sp, lineHeight = 12.sp, modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Chip("RESET", false) { g = Grade(); ColorGrade.preview(null); setFeature(pkg, "game_filter", null) }
            }
        } else {
            Text("Full color grading is blocked on this phone", color = GS.Amber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(
                "Android on this phone does not let apps change the screen colors directly. These options use the phone's own color settings instead.",
                color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text("Color mode", color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Segmented(
                listOf("off" to "Auto", "0" to "Natural", "1" to "Vivid", "2" to "Saturated"), sel["color_mode"] ?: "off", accent = GS.Violet,
            ) { setFeature(pkg, "color_mode", it.takeIf { x -> x != "off" }) }
            Spacer(Modifier.height(12.dp))
            val nl = sel["night_light"]
            var warm by remember(nl) { mutableFloatStateOf(nl?.toFloatOrNull() ?: 50f) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Warm screen (Night light)", color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(if (nl == null) "Off" else "${warm.toInt()}%", color = GS.Faint, fontSize = 10.sp)
                }
                NeonSwitch(nl != null) { on -> setFeature(pkg, "night_light", if (on) "${warm.toInt()}" else null) }
            }
            if (nl != null) RedSlider(warm, { warm = it }, 0f..100f, steps = 9, accent = GS.Amber, onDone = {
                setFeature(pkg, "night_light", "${warm.toInt()}")
            })
            Spacer(Modifier.height(10.dp))
            Chip("TRY FULL GRADING AGAIN", false) { Prefs.setColorSupport(""); setFeature(pkg, "game_filter", "hdr") }
        }
    }
}

@Composable
private fun GradeSlider(
    title: String, value: String, v: Float, range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit, onDone: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = GS.Text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(value, color = GS.Violet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        RedSlider(v.coerceIn(range), onChange, range, accent = GS.Violet, onDone = onDone)
    }
}

@Composable
private fun Chip(text: String, on: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(9.dp)
    Text(
        text, color = if (on) Color.White else GS.Dim, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1,
        modifier = Modifier.clip(shape).background(if (on) GS.Violet else Color.White.copy(alpha = .05f))
            .border(1.dp, GS.Violet.copy(alpha = if (on) 1f else .3f), shape)
            .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 5.dp),
    )
}
