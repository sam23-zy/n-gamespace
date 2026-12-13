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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.kyro.game.space.gs.core.AppRepo
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.feature.Features
import com.kyro.game.space.gs.service.BoostSession
import com.kyro.game.space.gs.service.SessionState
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

/** "Title · option" for every feature that was on during a session, in the feature list's order. */
private fun featureLabels(m: Map<String, String>): List<String> = Features.all.filter { m.containsKey(it.id) }.map { f ->
    val v = m[f.id].orEmpty()
    val opt = if (f.id == "refresh") "$v Hz" else f.label(v).ifEmpty {
        when (f.id) {
            "saturation" -> "${v}x"
            "lw_texture" -> "${((v.toFloatOrNull() ?: 1f) * 100).toInt()}%"
            "app_block" -> "{0} apps".replace("{0}", "${com.kyro.game.space.gs.feature.FeatureEngine.blockedApps(v).size}")
            else -> ""
        }
    }
    if (opt.isEmpty()) f.title else "${f.title} · $opt"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeatureChips(m: Map<String, String>, max: Int = Int.MAX_VALUE) {
    val labels = featureLabels(m)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        labels.take(max).forEach { Chip(it, GS.Text) }
        if (labels.size > max) Chip("+${labels.size - max}", GS.Dim)
    }
}

@Composable
private fun Chip(text: String, color: Color) {
    val shape = RoundedCornerShape(8.dp)
    Text(
        text, color = color, fontSize = 10.sp, maxLines = 1,
        modifier = Modifier.clip(shape).background(GS.Green.copy(alpha = .08f)).border(1.dp, GS.Green.copy(alpha = .25f), shape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    )
}

/**
 * Puts the features of a past session back as the game's settings: Game Space opens on that game with
 * exactly those features on, and a running session of that game switches to them right away.
 */
@Composable
private fun UseAgain(r: SessionRecord) {
    if (r.features.isEmpty()) return
    val ctx = LocalContext.current
    val settings by Prefs.gameSettings.collectAsState()
    val inUse = (settings[r.pkg] ?: Prefs.settingsFor(r.pkg)) == r.features
    if (inUse) {
        Pill("IN USE", GS.Green)
        return
    }
    SmallButton("USE AGAIN") {
        Prefs.putGame(r.pkg, r.features)
        Prefs.selectedGame = r.pkg
        val running = (BoostSession.state.value as? SessionState.Active)?.pkg == r.pkg
        val label = AppRepo.label(ctx, r.pkg)
        ctx.toast(
            if (running) "Features of this session are now active on {0}".replace("{0}", label)
            else "Features of this session saved for {0}. They turn on when you press PLAY.".replace("{0}", label)
        )
    }
}

/** Home: the last finished session; the sessions of every game are one tap away. */
@Composable
fun SessionReportCard(modifier: Modifier) {
    val ctx = LocalContext.current
    val records by SessionLog.records.collectAsState()
    var open by remember { mutableStateOf(false) }
    var openGame by remember { mutableStateOf<String?>(null) }
    val last = records.firstOrNull()
    GlassCard(modifier, corner = 20.dp, accent = GS.Green) {
        SectionTitle("Session report", accent = GS.Green, trailing = last?.let { whenText(it.start) })
        if (last == null) {
            Text("Play a game from Game Space and its report shows up here: FPS, temperature, battery and data used.", color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
        } else {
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
            if (last.features.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Active features ({0})".replace("{0}", "${featureLabels(last.features).size}"), color = GS.Dim, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                FeatureChips(last.features, max = 8)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("ⓘ Only sessions of {0} minutes or more are saved.".replace("{0}", "${SessionLog.MIN_MINUTES}"), color = GS.Faint, fontSize = 10.sp)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "{0} sessions saved on this phone".replace("{0}", "${records.size}"),
                color = GS.Faint, fontSize = 10.sp, modifier = Modifier.weight(1f),
            )
            SmallButton("ALL SESSIONS", primary = false) { openGame = null; open = true }
            if (last != null) UseAgain(last)
        }
    }
    if (open) SessionsDialog(openGame, { openGame = it }) { open = false }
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

/** How sessions are counted, shown at the top of the sessions list. */
@Composable
private fun SessionInfo() {
    GlassCard(Modifier.fillMaxWidth(), corner = 14.dp, accent = GS.Cyan) {
        Text("How sessions work", color = GS.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        listOf(
            "A session starts when you press PLAY in Game Space and ends when the game is closed or you press DISABLE ALL.",
            "Only sessions of {0} minutes or more are saved. Shorter sessions are not counted.".replace("{0}", "${SessionLog.MIN_MINUTES}"),
            "Each session keeps FPS, temperature, battery, ping, data used and the features that were on.",
            "USE AGAIN turns those features back on for that game.",
            "The last {0} sessions are kept, on this phone only.".replace("{0}", "${SessionLog.MAX}"),
        ).forEach { Text("• $it", color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp)) }
    }
}

/** Sessions of every game: first the list of games, then the sessions of the chosen game. */
@Composable
internal fun SessionsDialog(pkg: String?, onPick: (String?) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val records by SessionLog.records.collectAsState()
    val games = records.groupBy { it.pkg }
    if (pkg == null || pkg !in games) {
        GlassDialog(onDismiss, "Sessions") {
            SessionInfo()
            Spacer(Modifier.height(12.dp))
            if (games.isEmpty()) {
                Text("No sessions yet", color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Play a game from Game Space and its report shows up here: FPS, temperature, battery and data used.", color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
            }
            games.forEach { (g, list) ->
                Divider()
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onPick(g) }.padding(vertical = 10.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(g, 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(AppRepo.label(ctx, g), color = GS.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "{0} sessions".replace("{0}", "${list.size}") + " • " + SessionLog.fmtDuration(list.sumOf { it.durationMs }),
                            color = GS.Dim, fontSize = 11.sp,
                        )
                        Text("Last: {0}".replace("{0}", whenText(list.first().start)), color = GS.Faint, fontSize = 10.sp)
                    }
                    Text("›", color = GS.Dim, fontSize = 22.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
                if (games.isNotEmpty()) SmallButton("CLEAR ALL", primary = false) { SessionLog.clear(); onDismiss() }
                SmallButton("CLOSE", onClick = onDismiss)
            }
        }
        return
    }
    val list = games[pkg].orEmpty()
    GlassDialog(onDismiss, AppRepo.label(ctx, pkg)) {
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
                    Column(Modifier.weight(1f)) {
                        Text(whenText(r.start), color = GS.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(SessionLog.fmtDuration(r.durationMs), color = GS.Dim, fontSize = 11.sp)
                    }
                    UseAgain(r)
                }
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${r.avgFps ?: "—"} FPS", color = fpsColor(r.avgFps), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("%.1f°C".format(Locale.US, r.maxTemp), color = tempColor(r.maxTemp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(pct(r), color = GS.Text, fontSize = 11.sp)
                    Text(r.avgPing?.let { "$it ms" } ?: "—", color = GS.Dim, fontSize = 11.sp)
                    Text(SessionLog.fmtBytes(r.dataBytes), color = GS.Cyan, fontSize = 11.sp)
                }
                if (r.features.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    FeatureChips(r.features)
                }
            }
        }
        if (list.any { it.dataBytes < 0 }) {
            Spacer(Modifier.height(6.dp))
            Text("— = Android did not allow reading data usage. Grant usage access to Game Space.", color = GS.Faint, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
            SmallButton("‹ ALL GAMES", primary = false) { onPick(null) }
            SmallButton("CLOSE", onClick = onDismiss)
        }
    }
}
