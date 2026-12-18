package com.kyro.game.space.gs.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.feature.Feature
import com.kyro.game.space.gs.feature.heat
import com.kyro.game.space.gs.feature.somePhones

/** Orange used for the HEAT tag. */
val HeatColor = Color(0xFFFF7A45)

/** Tags a feature can carry. Each one can be hidden in Game Space settings. */
const val TAG_SOME = "SOME PHONES"
const val TAG_HEAT = "HEAT"
const val TAG_EXP = "EXP"
const val TAG_ROOT = "ROOT"
const val TAG_API = "API"

/** Every tag a feature can carry, in one place, so Tuning, the floating window and the legend agree. */
@Composable
fun FeatureTags(f: Feature, gap: Dp = 6.dp) {
    val hidden by Prefs.hiddenTags.collectAsState()
    if (f.root && TAG_ROOT !in hidden) { Spacer(Modifier.width(gap)); Pill("ROOT", GS.Amber) }
    if (f.experimental && TAG_EXP !in hidden) { Spacer(Modifier.width(gap)); Pill("EXP", GS.RedSoft) }
    if (f.somePhones && TAG_SOME !in hidden) { Spacer(Modifier.width(gap)); Pill("SOME PHONES", GS.Cyan) }
    if (f.heat && TAG_HEAT !in hidden) { Spacer(Modifier.width(gap)); Pill("HEAT", HeatColor) }
    if (Build.VERSION.SDK_INT < f.minSdk && TAG_API !in hidden) { Spacer(Modifier.width(gap)); Pill("API ${f.minSdk}+", GS.Dim) }
}

/**
 * What every tag means. With [switches], the feature tags get an on/off switch: off hides that tag on
 * every feature (Tuning and the floating window); the meaning stays here.
 */
@Composable
fun TagLegend(switches: Boolean = false) {
    val hidden by Prefs.hiddenTags.collectAsState()
    @Composable
    fun line(key: String?, tag: String, color: Color, text: String) =
        TagLine(tag, color, text, if (switches && key != null) key !in hidden else null) { Prefs.setTagShown(key ?: return@TagLine, it) }
    if (switches) {
        val all = listOf(TAG_SOME, TAG_HEAT, TAG_EXP, TAG_ROOT, TAG_API)
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Show tags on features", color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Turn a tag off to hide it in Tuning and the floating window.", color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
            }
            NeonSwitch(all.any { it !in hidden }) { on -> all.forEach { t -> Prefs.setTagShown(t, on) } }
        }
    }
    line(TAG_SOME, "SOME PHONES", GS.Cyan, "Works only on some phones. The phone maker's system, the screen, the graphics driver or the game decides whether it is used: on other phones the switch turns on but nothing changes. Check the result in the floating window (for example FPS and screen Hz).")
    line(TAG_HEAT, "HEAT", HeatColor, "Makes the CPU, GPU or screen work harder. The phone gets warmer and uses more battery. Turn it on only when the game really needs it.")
    line(TAG_EXP, "EXP", GS.RedSoft, "Experimental. Works on many phones but not all: on some it has no effect or can cause glitches. If the game misbehaves, turn it off. Like every feature, it is undone when the game closes.")
    line(TAG_ROOT, "ROOT", GS.Amber, "Needs Root (su) or Shizuku running as root. Without it the switch stays off.")
    line(TAG_API, "API 29+", GS.Dim, "Needs this Android version or newer (API 29 = Android 10, 31 = Android 12, 33 = Android 13).")
    line(null, "Android 13+", GS.Violet, "Uses the Android 13 game tools; older phones use a global fallback.")
    line(null, "LIVE", GS.Green, "The selected game is running now: changes apply to it right away.")
    line(null, "PER GAME", GS.Dim, "The tool works on the selected game only.")
    line(null, "ALL GAMES", GS.Dim, "One setting shared by every game.")
    line(null, "NEW", GS.Amber, "Recently added.")
}

@Composable
fun TagLine(tag: String, color: Color, text: String, shown: Boolean? = null, onShown: (Boolean) -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(104.dp)) { Pill(tag, if (shown == false) GS.Faint else color) }
        Text(text, color = if (shown == false) GS.Faint else GS.Dim, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.weight(1f))
        if (shown != null) {
            Spacer(Modifier.width(10.dp))
            NeonSwitch(shown, onChange = onShown)
        }
    }
}

/** The warnings shown on the first visit, and again from Game Space settings. */
@Composable
private fun SafetyNotes() {
    Note(
        HeatColor, "Too many features can make the phone hot",
        "Every feature makes the phone do a little more. Turning on many at once can make it hot, drain the battery faster and even lower FPS when the phone slows itself down to cool off.",
    )
    Note(
        GS.Green, "Choose what you really use",
        "Turn on only the features this game needs. Features tagged HEAT warm the phone; features tagged SOME PHONES may do nothing on yours. Heat guard holds the screen at 60 Hz when the battery reaches 43°C.",
    )
    Note(
        GS.Red, "Floating window and your game account",
        "NOX Game Space is a third-party app. It is not made by, or linked to, any game or phone maker. Some games' anti-cheat may not like apps that draw over the game or change system settings. Using the floating window and the tweaks is at your own risk: we cannot promise your game account will never be warned or banned.",
    )
}

@Composable
private fun Note(color: Color, title: String, text: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = .07f))
            .border(1.dp, color.copy(alpha = .35f), RoundedCornerShape(14.dp)).padding(12.dp),
    ) {
        Text(title, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text(text, color = GS.Dim, fontSize = 11.5.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun IntroSwitches() {
    var on by remember { mutableStateOf(Prefs.introOn) }
    var sound by remember { mutableStateOf(Prefs.introSound) }
    @Composable
    fun row(title: String, text: String, value: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) =
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = if (enabled) GS.Text else GS.Faint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(text, color = if (enabled) GS.Dim else GS.Faint, fontSize = 11.sp, lineHeight = 15.sp)
            }
            NeonSwitch(value, onChange = { if (enabled) onChange(it) })
        }
    row("Intro animation", "Plays the NOX intro when you open Game Space from Home. Tap the intro to skip it.", on, true) { on = it; Prefs.introOn = it }
    row("Intro sound", "Always silent when the phone is on silent or vibrate, or music is playing.", sound && on, on) { sound = it; Prefs.introSound = it }
}

/** Shown the first time Game Space opens. It must be confirmed with the button. */
@Composable
fun FirstVisitDialog(onDone: () -> Unit) {
    GlassDialog({}, "Before you play") {
        SafetyNotes()
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            SmallButton("I UNDERSTAND") { Prefs.firstVisitSeen = true; onDone() }
        }
    }
}

/** Game Space settings: the floating window, what the tags mean and the safety notes. */
@Composable
fun GameSpaceSettingsDialog(onDismiss: () -> Unit) {
    GlassDialog(onDismiss, "Game Space settings") {
        Text("FLOATING WINDOW", color = GS.Violet, fontSize = 11.sp, letterSpacing = 2.5.sp, fontWeight = FontWeight.Bold)
        FloatingSwitch()
        Spacer(Modifier.height(10.dp))
        Text("INTRO", color = GS.Violet, fontSize = 11.sp, letterSpacing = 2.5.sp, fontWeight = FontWeight.Bold)
        IntroSwitches()
        Spacer(Modifier.height(10.dp))
        Text("TAGS", color = GS.Violet, fontSize = 11.sp, letterSpacing = 2.5.sp, fontWeight = FontWeight.Bold)
        TagLegend(switches = true)
        Spacer(Modifier.height(10.dp))
        Text("SCORE", color = GS.Violet, fontSize = 11.sp, letterSpacing = 2.5.sp, fontWeight = FontWeight.Bold)
        Text(
            "Score shows how ready the phone is for a game right now, out of 100, updated every second: heat 40%, free RAM 25%, CPU load 20% and battery 15%. 75 or more is good; under 50 expect drops.",
            color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(vertical = 4.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text("PLAY SAFE", color = GS.Violet, fontSize = 11.sp, letterSpacing = 2.5.sp, fontWeight = FontWeight.Bold)
        SafetyNotes()
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            SmallButton("CLOSE", onClick = onDismiss)
        }
    }
}
