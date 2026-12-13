package com.kyro.game.space.gs.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import com.kyro.game.space.gs.core.AppRepo
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.feature.Features
import com.kyro.game.space.gs.feature.PingResult
import com.kyro.game.space.gs.feature.PingServer
import com.kyro.game.space.gs.feature.PingTest
import com.kyro.game.space.gs.feature.ResolutionTool

private fun pingColor(ms: Int?) = when {
    ms == null -> GS.Faint
    ms < 50 -> GS.Green
    ms < 100 -> GS.Amber
    else -> GS.Red
}

/** Home: latency to public DNS servers (TCP to port 53, no core needed). */
@Composable
fun PingCard(modifier: Modifier) {
    val ctx = LocalContext.current
    val st by PingTest.state.collectAsState()
    val fastest = if (st.done) st.fastest else null
    var useFor by remember { mutableStateOf<PingServer?>(null) }
    useFor?.let { UseDnsDialog(it) { useFor = null } }
    GlassCard(modifier, corner = 20.dp, accent = GS.Cyan) {
        SectionTitle("Ping test", accent = GS.Cyan, trailing = st.network.ifEmpty { null })
        Text("Measures latency to public DNS servers. Lower is better for online games.", color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
        Spacer(Modifier.height(8.dp))
        st.results.forEach { r -> PingRow(r, best = r == fastest, measured = st.round > 0) }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                when {
                    st.running -> Text("Testing… {0}/{1}".replace("{0}", "${st.round}").replace("{1}", "${st.rounds}"), color = GS.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    fastest != null -> {
                        Text("Fastest: ${fastest.server.name} • ${fastest.avg} ms", color = GS.Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Press USE to make it the Private DNS of your games.", color = GS.Faint, fontSize = 10.sp)
                    }
                    st.done -> Text("No server answered. Check your connection.", color = GS.Red, fontSize = 12.sp)
                }
            }
            if (fastest != null && !st.running) {
                SmallButton("USE", primary = false) { useFor = fastest.server }
                Spacer(Modifier.width(8.dp))
            }
            SmallButton(
                when {
                    st.running -> "TESTING"
                    st.done -> "TEST AGAIN"
                    else -> "TEST PING"
                },
                enabled = !st.running,
            ) { PingTest.start(ctx) }
        }
    }
}

/** Sets the fastest server as Fast Private DNS for the chosen games (applies live to a running game). */
@Composable
private fun UseDnsDialog(server: PingServer, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val games by Prefs.games.collectAsState()
    val settings by Prefs.gameSettings.collectAsState()
    val picked = remember { mutableStateListOf<String>().apply { addAll(games) } }
    GlassDialog(onDismiss, "Use fastest DNS") {
        Text("{0} becomes the Private DNS while you play the games you pick.".replace("{0}", server.name), color = GS.Dim, fontSize = 12.sp, lineHeight = 16.sp)
        Text(server.dot, color = GS.Cyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(10.dp))
        if (games.isEmpty()) {
            Text("No games yet", color = GS.Text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Add your games from List Apps.", color = GS.Dim, fontSize = 12.sp)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${picked.size}/${games.size} selected", color = GS.Faint, fontSize = 11.sp, modifier = Modifier.weight(1f))
                SmallButton(if (picked.size == games.size) "NONE" else "ALL GAMES", primary = false) {
                    if (picked.size == games.size) picked.clear() else { picked.clear(); picked.addAll(games) }
                }
            }
            Spacer(Modifier.height(6.dp))
            games.forEach { g ->
                val on = g in picked
                val cur = (settings[g] ?: Prefs.settingsFor(g))["dns"]
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(if (on) GS.Cyan.copy(alpha = .10f) else Color.Transparent)
                        .clickable { if (on) picked.remove(g) else picked.add(g) }
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(g, 32.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(AppRepo.label(ctx, g), color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(
                            "Now: {0}".replace("{0}", Features["dns"]?.label(cur)?.ifEmpty { null } ?: "Off"),
                            color = GS.Faint, fontSize = 10.sp,
                        )
                    }
                    Text(if (on) "✔" else "", color = GS.Cyan, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
            SmallButton("CANCEL", primary = false, onClick = onDismiss)
            SmallButton("APPLY", enabled = picked.isNotEmpty()) {
                picked.forEach { Prefs.setFeature(it, "dns", server.dot) }
                ctx.toast("Fast Private DNS set for {0} games".replace("{0}", "${picked.size}"))
                onDismiss()
            }
        }
    }
}

@Composable
private fun PingRow(r: PingResult, best: Boolean, measured: Boolean) {
    val avg = r.avg
    val frac by animateFloatAsState(((avg ?: 0) / 200f).coerceIn(0.04f, 1f).takeIf { avg != null } ?: 0f, label = "ping")
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(92.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(r.server.name, color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
            Text(r.server.ip, color = GS.Faint, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
        }
        Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = .06f))) {
                Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(Brush.horizontalGradient(listOf(pingColor(avg).copy(alpha = .5f), pingColor(avg)))))
            }
            if (measured && r.sent > 0) {
                Text(
                    if (r.samples.isEmpty()) "loss ${r.lossPct}%" else "jitter ${r.jitter ?: 0} ms • loss ${r.lossPct}%",
                    color = GS.Faint, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(64.dp)) {
            Text(
                when {
                    avg != null -> "$avg ms"
                    measured && r.sent > 0 -> "—"
                    else -> ""
                },
                color = pingColor(avg), fontSize = 14.sp, fontWeight = FontWeight.Black,
            )
            if (best) Pill("FASTEST", GS.Green)
        }
    }
}

/** Home: whole-screen resolution with a 10-second safety test. */
@Composable
fun ResolutionCard(modifier: Modifier, coreOk: Boolean) {
    val st by ResolutionTool.state.collectAsState()
    LaunchedEffect(coreOk) { if (coreOk) ResolutionTool.refresh() }
    var pick by remember { mutableIntStateOf(100) }
    LaunchedEffect(st.percent) { st.percent?.let { p -> pick = ResolutionTool.PERCENTS.minByOrNull { kotlin.math.abs(it - p) } ?: 100 } }
    GlassCard(modifier, corner = 20.dp, accent = GS.Violet) {
        SectionTitle("Resolution changer", accent = GS.Violet, trailing = st.current?.toString())
        if (!coreOk) {
            Text("Lower the whole screen resolution for more FPS and less heat.", color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
            Spacer(Modifier.height(6.dp))
            Text("Needs Shizuku, Root or LibADB.", color = GS.Amber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            return@GlassCard
        }
        val cur = st.current
        val native = st.native
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (cur == null) (if (st.loading) "Reading…" else "—") else "$cur • ${cur.dpi} dpi",
                    color = GS.Text, fontSize = 16.sp, fontWeight = FontWeight.Black,
                )
                if (native != null) Text("Native: $native • ${native.dpi} dpi", color = GS.Faint, fontSize = 10.sp)
            }
            if (cur != null) {
                if (st.changed) Pill("CHANGED ${st.percent}%", GS.Amber) else Pill("NATIVE", GS.Green)
            }
        }
        Spacer(Modifier.height(10.dp))
        Segmented(
            ResolutionTool.PERCENTS.map { "$it" to "$it%" }, "$pick",
            enabled = native != null && st.pending == null && !st.busy,
            subLabels = ResolutionTool.PERCENTS.associate { p -> "$p" to (ResolutionTool.target(p)?.w?.toString() ?: "") },
            accent = GS.Violet,
        ) { pick = it.toInt() }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                st.message ?: "Every change is a 10 s test: it reverts by itself unless you press KEEP.",
                color = if (st.message != null) GS.Cyan else GS.Faint, fontSize = 10.sp, lineHeight = 14.sp, modifier = Modifier.weight(1f),
            )
            SmallButton("RESET", primary = false, enabled = st.changed && !st.busy && st.pending == null) { ResolutionTool.resetNative() }
            SmallButton(
                "APPLY",
                enabled = native != null && !st.busy && st.pending == null && ResolutionTool.target(pick) != cur,
            ) { ResolutionTool.test(pick) }
        }
    }
}

/** KEEP / REVERT prompt while a new resolution is being tested. Shown over every Home tab. */
@Composable
fun ResolutionConfirmHost() {
    val st by ResolutionTool.state.collectAsState()
    val p = st.pending ?: return
    GlassDialog({ /* must choose: the timer reverts by itself */ }, "Keep this resolution?") {
        Text("Testing $p • ${p.dpi} dpi", color = GS.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("Reverting in {0} s".replace("{0}", "${st.countdown}"), color = GS.Amber, fontSize = 13.sp)
        Spacer(Modifier.height(6.dp))
        Text("If the screen looks wrong, wait: it goes back by itself.", color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
            SmallButton("REVERT", primary = false) { ResolutionTool.revert() }
            SmallButton("KEEP") { ResolutionTool.keep() }
        }
    }
}
