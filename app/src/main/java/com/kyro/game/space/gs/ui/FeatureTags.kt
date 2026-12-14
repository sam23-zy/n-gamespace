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

/** Every tag a feature can carry, in one place, so Tuning, the floating window and the legend agree. */
@Composable
fun FeatureTags(f: Feature, gap: Dp = 6.dp) {
    if (f.root) { Spacer(Modifier.width(gap)); Pill("ROOT", GS.Amber) }
    if (f.experimental) { Spacer(Modifier.width(gap)); Pill("EXP", GS.RedSoft) }
    if (f.somePhones) { Spacer(Modifier.width(gap)); Pill("SOME PHONES", GS.Cyan) }
    if (f.heat) { Spacer(Modifier.width(gap)); Pill("HEAT", HeatColor) }
    if (Build.VERSION.SDK_INT < f.minSdk) { Spacer(Modifier.width(gap)); Pill("API ${f.minSdk}+", GS.Dim) }
}

/** What every tag means. Shown in Game Space settings and in About Game Space. */
@Composable
fun TagLegend() {
    TagLine("SOME PHONES", GS.Cyan, "Works only on some phones. The phone maker's system, the screen, the graphics driver or the game decides whether it is used: on other phones the switch turns on but nothing changes. Check the result in the floating window (for example FPS and screen Hz).")
    TagLine("HEAT", HeatColor, "Makes the CPU, GPU or screen work harder. The phone gets warmer and uses more battery. Turn it on only when the game really needs it.")
    TagLine("EXP", GS.RedSoft, "Experimental. Works on many phones but not all: on some it has no effect or can cause glitches. If the game misbehaves, turn it off. Like every feature, it is undone when the game closes.")
    TagLine("ROOT", GS.Amber, "Needs Root (su) or Shizuku running as root. Without it the switch stays off.")
    TagLine("API 29+", GS.Dim, "Needs this Android version or newer (API 29 = Android 10, 31 = Android 12, 33 = Android 13).")
    TagLine("Android 13+", GS.Violet, "Uses the Android 13 game tools; older phones use a global fallback.")
    TagLine("LIVE", GS.Green, "The selected game is running now: changes apply to it right away.")
    TagLine("PER GAME", GS.Dim, "The tool works on the selected game only.")
    TagLine("ALL GAMES", GS.Dim, "One setting shared by every game.")
    TagLine("NEW", GS.Amber, "Recently added.")
}

@Composable
fun TagLine(tag: String, color: Color, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.width(104.dp)) { Pill(tag, color) }
        Text(text, color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.weight(1f))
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
        Text("TAGS", color = GS.Violet, fontSize = 11.sp, letterSpacing = 2.5.sp, fontWeight = FontWeight.Bold)
        TagLegend()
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
