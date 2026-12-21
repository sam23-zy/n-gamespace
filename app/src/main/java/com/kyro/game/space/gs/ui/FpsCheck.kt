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
import com.kyro.game.space.gs.monitor.StatsMonitor
import com.kyro.game.space.gs.shell.ShellManager
import kotlinx.coroutines.launch

/**
 * Settings › FPS reader check: tries each way of reading FPS on this phone and shows which one works.
 * The spinner keeps the screen drawing while it runs, so there are frames to count.
 */
@Composable
fun FpsCheckDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var result by remember { mutableStateOf<List<StatsMonitor.FpsProbe>?>(null) }
    var run by remember { mutableIntStateOf(0) }
    var copying by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val core = ShellManager.status.value.anyGranted
    LaunchedEffect(run) {
        if (!core) return@LaunchedEffect
        result = null
        result = StatsMonitor(ctx) { ctx.packageName }.diagnose((ctx as? android.app.Activity)?.taskId)
    }
    GlassDialog(onDismiss, "FPS reader check") {
        Text(
            "Tries each way of reading FPS on this phone. The first one that works is used in game.",
            color = GS.Dim, fontSize = 12.sp, lineHeight = 17.sp,
        )
        Spacer(Modifier.height(12.dp))
        val r = result
        when {
            !core -> Text("Needs Shizuku, Root or LibADB.", color = GS.Amber, fontSize = 13.sp)
            r == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(22.dp), color = GS.Cyan, strokeWidth = 2.5.dp)
                Spacer(Modifier.width(12.dp))
                Text("Checking…", color = GS.Text, fontSize = 13.sp)
            }
            else -> {
                r.forEach { p ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.source, color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(p.note, color = GS.Dim, fontSize = 11.sp)
                        }
                        Text(p.fps?.let { "$it FPS" } ?: "—", color = if (p.fps != null) GS.Green else GS.RedSoft, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (r.any { it.fps != null }) "FPS can be read on this phone."
                    else "This phone does not share frame data with apps, so FPS shows —. Other stats still work.",
                    color = if (r.any { it.fps != null }) GS.Green else GS.Amber, fontSize = 12.sp, lineHeight = 16.sp,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            if (core && result != null) {
                SmallButton(if (copying) "COLLECTING…" else "COPY DETAILS", primary = false, enabled = !copying) {
                    copying = true
                    scope.launch {
                        val text = StatsMonitor(ctx) { ctx.packageName }.debugReport((ctx as? android.app.Activity)?.taskId)
                        val cm = ctx.getSystemService(android.content.ClipboardManager::class.java)
                        cm?.setPrimaryClip(android.content.ClipData.newPlainText("NOX FPS details", text))
                        copying = false
                        ctx.toast("Copied. Paste it in a message to the developer.")
                    }
                }
                Spacer(Modifier.width(8.dp))
                SmallButton("AGAIN", primary = false) { run++ }
                Spacer(Modifier.width(8.dp))
            }
            SmallButton("CLOSE", onClick = onDismiss)
        }
    }
}
