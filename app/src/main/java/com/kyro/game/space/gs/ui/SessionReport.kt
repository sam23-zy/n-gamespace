package com.kyro.game.space.gs.ui

import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.gs.core.AppRepo
import com.kyro.game.space.gs.core.SessionLog
import com.kyro.game.space.gs.core.SessionRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun whenText(ms: Long): String = SimpleDateFormat("d MMM • HH:mm", Locale.US).format(Date(ms))

private fun tempColor(t: Float) = when {
    t >= 43f -> GS.Red
    t >= 40f -> GS.Amber
    else -> GS.Green
}

private fun fpsColor(f: Int?) = when {
    f == null -> GS.Dim
    f >= 55 -> GS.Green
    f >= 30 -> GS.Amber
    else -> GS.Red
}

private fun pct(r: SessionRecord) = if (r.charging) "+${r.batEnd - r.batStart}%" else "−${r.batteryUsed.coerceAtLeast(0)}%"

/** Home: the last finished session, with the history of every game one tap away. */
@Composable
fun SessionReportCard(modifier: Modifier) {
    val ctx = LocalContext.current
    val records by SessionLog.records.collectAsState()
    var history by remember { mutableStateOf<String?>(null) }
    val last = records.firstOrNull()
    GlassCard(modifier, corner = 20.dp, accent = GS.Green) {
        SectionTitle("Session report", accent = GS.Green, trailing = last?.let { whenText(it.start) })
        if (last == null) {
            Text("Play a game from Game Space and its report shows up here: FPS, temperature, battery and data used.", color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
            return@GlassCard
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(last.pkg, 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(AppRepo.label(ctx, last.pkg), color = GS.Text, fontSize = 15.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Played: {0}".replace("{0}", SessionLog.fmtDuration(last.durationMs)), color = GS.Dim, fontSize = 11.sp)
            }
            if (last.heatEvents > 0) Pill("HEAT ×${last.heatEvents}", GS.Amber)
        }
        Spacer(Modifier.height(10.dp))
        ReportGrid(last)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "{0} sessions saved on this phone".replace("{0}", "${records.size}"),
                color = GS.Faint, fontSize = 10.sp, modifier = Modifier.weight(1f),
            )
            SmallButton("HISTORY", primary = false) { history = last.pkg }
        }
    }
    history?.let { HistoryDialog(it, { history = it }) { history = null } }
}

@Composable
private fun ReportGrid(r: SessionRecord) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricBox("Avg FPS", r.avgFps?.toString() ?: "—", Modifier.weight(1f), color = fpsColor(r.avgFps))
            MetricBox("Max temp", "%.1f°C".format(Locale.US, r.maxTemp), Modifier.weight(1f), color = tempColor(r.maxTemp))
            MetricBox("Battery", pct(r), Modifier.weight(1f), color = if (r.charging) GS.Green else GS.Text)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricBox("Ping", r.avgPing?.let { "$it ms" } ?: "—", Modifier.weight(1f))
            MetricBox("Data used", SessionLog.fmtBytes(r.dataBytes), Modifier.weight(1f), color = GS.Cyan)
            MetricBox("Time", SessionLog.fmtDuration(r.durationMs), Modifier.weight(1f))
        }
    }
}

/** Every saved session of one game, with its totals (playtime and data used). */
@Composable
private fun HistoryDialog(pkg: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val records by SessionLog.records.collectAsState()
    val games = records.map { it.pkg }.distinct()
    val list = records.filter { it.pkg == pkg }
    GlassDialog(onDismiss, "Session history") {
        if (games.size > 1) {
            Row(Modifier.hScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                games.forEach { g ->
                    val on = g == pkg
                    Row(
                        Modifier.clip(RoundedCornerShape(12.dp))
                            .background(if (on) GS.Green.copy(alpha = .14f) else Color.White.copy(alpha = .05f))
                            .clickable { onPick(g) }.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(g, 26.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(AppRepo.label(ctx, g), color = if (on) GS.Text else GS.Dim, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(end = 4.dp))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        val known = list.filter { it.dataBytes >= 0 }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricBox("Sessions", "${list.size}", Modifier.weight(1f))
            MetricBox("Total time", SessionLog.fmtDuration(list.sumOf { it.durationMs }), Modifier.weight(1f))
            MetricBox("Total data", if (known.isEmpty()) "—" else SessionLog.fmtBytes(known.sumOf { it.dataBytes }), Modifier.weight(1f), color = GS.Cyan)
        }
        Spacer(Modifier.height(10.dp))
        list.forEach { r ->
            Divider()
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(whenText(r.start), color = GS.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(SessionLog.fmtDuration(r.durationMs), color = GS.Dim, fontSize = 11.sp)
                }
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${r.avgFps ?: "—"} FPS", color = fpsColor(r.avgFps), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("%.1f°C".format(Locale.US, r.maxTemp), color = tempColor(r.maxTemp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(pct(r), color = GS.Text, fontSize = 11.sp)
                    Text(r.avgPing?.let { "$it ms" } ?: "—", color = GS.Dim, fontSize = 11.sp)
                    Text(SessionLog.fmtBytes(r.dataBytes), color = GS.Cyan, fontSize = 11.sp)
                }
            }
        }
        if (list.any { it.dataBytes < 0 }) {
            Spacer(Modifier.height(6.dp))
            Text("— = Android did not allow reading data usage. Grant usage access to Game Space.", color = GS.Faint, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
            SmallButton("CLEAR ALL", primary = false) { SessionLog.clear(); onDismiss() }
            SmallButton("CLOSE", onClick = onDismiss)
        }
    }
}
