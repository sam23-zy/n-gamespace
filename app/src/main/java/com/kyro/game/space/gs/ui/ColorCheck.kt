package com.kyro.game.space.gs.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.gs.feature.ColorCheck
import com.kyro.game.space.gs.shell.ShellManager

/** Settings › Color check: which screen color controls work on this phone. */
@Composable
fun ColorCheckDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var result by remember { mutableStateOf<ColorCheck.Result?>(null) }
    var failed by remember { mutableStateOf(false) }
    var run by remember { mutableIntStateOf(0) }
    val core = ShellManager.status.value.anyGranted
    LaunchedEffect(run) {
        if (!core) return@LaunchedEffect
        result = null; failed = false
        result = ColorCheck.run()
        failed = result == null
    }
    GlassDialog(onDismiss, "Color check") {
        Text(
            "Tests which ways of changing the screen colors this phone allows. Only neutral values are sent, so the screen does not change.",
            color = GS.Dim, fontSize = 12.sp, lineHeight = 17.sp,
        )
        Spacer(Modifier.height(12.dp))
        val r = result
        when {
            !core -> Text("Needs Shizuku, Root or LibADB.", color = GS.Amber, fontSize = 13.sp)
            failed -> Text("No core permission", color = GS.Amber, fontSize = 13.sp)
            r == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(22.dp), color = GS.Violet, strokeWidth = 2.5.dp)
                Spacer(Modifier.width(12.dp))
                Text("Checking…", color = GS.Text, fontSize = 13.sp)
            }
            else -> {
                r.probes.forEach { p ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.name, color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(p.note, color = GS.Dim, fontSize = 11.sp)
                        }
                        Text(
                            when (p.ok) { true -> "✓"; false -> "✕"; null -> "—" },
                            color = when (p.ok) { true -> GS.Green; false -> GS.RedSoft; null -> GS.Faint },
                            fontSize = 16.sp, fontWeight = FontWeight.Black,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                val full = r.probes.firstOrNull()?.ok
                Text(
                    when (full) {
                        true -> "Full color grading works: open the COLOR tab in the in-game floating panel."
                        false -> "Full grading is blocked on this phone. The COLOR tab offers color mode and Night light instead."
                        null -> "Close the game session and check again to test full grading."
                    },
                    color = if (full == true) GS.Green else GS.Amber, fontSize = 12.sp, lineHeight = 16.sp,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            val res = result
            if (core && res != null) {
                SmallButton("COPY DETAILS", primary = false) {
                    val cm = ctx.getSystemService(android.content.ClipboardManager::class.java)
                    cm?.setPrimaryClip(android.content.ClipData.newPlainText("NOX color details", res.details))
                    ctx.toast("Copied. Paste it in a message to the developer.")
                }
                Spacer(Modifier.width(8.dp))
                SmallButton("AGAIN", primary = false) { run++ }
                Spacer(Modifier.width(8.dp))
            }
            SmallButton("CLOSE", onClick = onDismiss)
        }
    }
}
