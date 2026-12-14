package com.kyro.game.space.gs.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.gs.core.SessionLog
import com.kyro.game.space.gs.core.Stamina

/** Game Space guide: what each page does, what the tags mean, stamina, sessions and safety. */
@Composable
fun GameSpaceInfoDialog(onDismiss: () -> Unit) {
    GlassDialog(onDismiss, "About Game Space") {
        Text(
            "Game Space applies the tweaks you choose to one game while it runs, and puts every setting back when the game is closed.",
            color = GS.Dim, fontSize = 12.sp, lineHeight = 17.sp,
        )

        InfoSection("Pages", GS.RedSoft)
        InfoLine("Games", "Pick a game and press PLAY. The features of that game are turned on, then the game opens.")
        InfoLine("Performance", "Live FPS, CPU, GPU, RAM and temperature.")
        InfoLine("Battery", "Battery level, temperature, charging speed and time left.")
        InfoLine("Tuning", "The features of the selected game. Every game keeps its own choices.")
        InfoLine("Floating window", "While you play, tap the bubble for live FPS, CPU, GPU, RAM, temperature and connection, and to change features without leaving the game.")

        InfoSection("Tags", GS.Violet)
        TagLine("EXP", GS.RedSoft, "Experimental. Works on many phones but not all: on some it has no effect or can cause glitches. If the game misbehaves, turn it off. Like every feature, it is undone when the game closes.")
        TagLine("ROOT", GS.Amber, "Needs Root (su) or Shizuku running as root. Without it the switch stays off.")
        TagLine("API 29+", GS.Dim, "Needs this Android version or newer (API 29 = Android 10, 31 = Android 12, 33 = Android 13).")
        TagLine("Android 13+", GS.Violet, "Uses the Android 13 game tools; older phones use a global fallback.")
        TagLine("LIVE", GS.Green, "The selected game is running now: changes apply to it right away.")
        TagLine("PER GAME", GS.Dim, "The tool works on the selected game only.")
        TagLine("NEW", GS.Amber, "Recently added.")

        InfoSection("Stamina", GS.Amber)
        InfoLine(null, "You need at least {0} stamina to enter Game Space. Entering is free: stamina is only used when you press PLAY ({0} per game).".replace("{0}", "${Stamina.COST}"))
        InfoLine(null, "+{0} every {1} hours, up to {2}. When full, the countdown stops.".replace("{0}", "${Stamina.REGEN_AMOUNT}").replace("{1}", "${Stamina.REGEN_MS / 3_600_000}").replace("{2}", "${Stamina.MAX}"))
        InfoLine(null, "Watch a short ad to get +{0} right away.".replace("{0}", "${Stamina.AD_REWARD}"))

        InfoSection("Sessions", GS.Green)
        InfoLine(null, "A session runs from PLAY until the game is closed. Sessions of {0} minutes or more are saved in Session report on Home.".replace("{0}", "${SessionLog.MIN_MINUTES}"))

        InfoSection("Safety", GS.Cyan)
        InfoLine("Reset to default", "Puts the selected game back to the recommended features.")
        InfoLine(null, "All settings are restored when you exit the game, or at once with DISABLE ALL or RESTORE in the notification.")
        InfoLine(null, "Game Space needs Shizuku, Root or LibADB to change system settings.")

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            SmallButton("CLOSE", onClick = onDismiss)
        }
    }
}

@Composable
private fun InfoSection(title: String, accent: Color) {
    Spacer(Modifier.height(12.dp))
    SectionTitle(title, accent = accent)
}

@Composable
private fun InfoLine(title: String?, text: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        if (title != null) Text(title, color = GS.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(if (title == null) "• $text" else text, color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun TagLine(tag: String, color: Color, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.width(92.dp)) { Pill(tag, color) }
        Text(text, color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.weight(1f))
    }
}
