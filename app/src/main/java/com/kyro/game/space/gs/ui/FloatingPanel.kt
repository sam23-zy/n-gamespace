package com.kyro.game.space.gs.ui

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.TelephonyManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.kyro.game.space.R
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.feature.AppliedFeature
import com.kyro.game.space.gs.feature.Feature
import com.kyro.game.space.gs.feature.FeatureEngine
import com.kyro.game.space.gs.feature.Features
import com.kyro.game.space.gs.monitor.Stats
import com.kyro.game.space.gs.service.BoostSession
import com.kyro.game.space.gs.service.GameBoostService
import com.kyro.game.space.gs.service.LiveStats
import com.kyro.game.space.gs.service.SessionState
import com.kyro.game.space.gs.shell.ShellManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// =============================== BUBBLE ===============================

private fun fpsColor(fps: Int?): Color = when {
    fps == null -> GS.Red
    fps >= 55 -> GS.Green
    fps >= 30 -> GS.Amber
    else -> GS.Red
}

/** The small in-game bubble: live FPS inside a glowing ring. Fades after a few seconds so it never distracts. */
@Composable
fun FloatingBubble(onTap: () -> Unit) {
    val stats by LiveStats.stats.collectAsState()
    var awake by remember { mutableStateOf(0) }
    var dim by remember { mutableStateOf(false) }
    LaunchedEffect(awake) { dim = false; delay(3500); dim = true }
    val fade by animateFloatAsState(if (dim) 0.55f else 1f, tween(400), label = "bubble")
    val alpha = if (LocalEffects.current) fade else if (dim) 0.55f else 1f
    val fps = stats?.fps
    val c = fpsColor(fps)
    Box(
        Modifier.padding(4.dp).size(54.dp).graphicsLayer { this.alpha = alpha }
            .drawBehind {
                // soft outer glow
                drawCircle(Brush.radialGradient(listOf(c.copy(alpha = .35f), Color.Transparent)), radius = size.minDimension / 2)
            }
            .padding(3.dp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF2B0D17), Color(0xFF0A0A11))))
            .border(2.dp, Brush.sweepGradient(listOf(c, c.copy(alpha = .25f), GS.Violet.copy(alpha = .6f), c)), CircleShape)
            .clickable { awake++; onTap() },
        contentAlignment = Alignment.Center,
    ) {
        if (fps != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$fps", color = c, fontSize = 16.sp, fontWeight = FontWeight.Black, lineHeight = 16.sp)
                Text("FPS", color = GS.Dim, fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, lineHeight = 8.sp)
            }
        } else {
            Icon(painterResource(R.drawable.gs_ic_bolt), null, tint = GS.Red, modifier = Modifier.size(22.dp))
        }
    }
}

// =============================== PANEL ===============================

private val PANEL_ALPHAS = listOf(0.94f, 0.86f, 0.7f)

private enum class LiveTab(val title: String, val ids: List<String>) {
    DISPLAY("Display", listOf("refresh", "brightness", "landscape", "hud")),
    COLOR("Color", listOf("game_filter", "night_light", "color_mode")),
    PERFORMANCE("Performance", listOf("heat_guard", "perf_mode", "thermal", "bg_restrict", "wakelock_off", "protect", "doze_off", "saver_off", "battery_saver", "anim")),
    NETWORK("Network", listOf("low_latency", "scan_off", "bg_data", "mobile_boost", "data_saver_off", "dns")),
    FOCUS("Focus", listOf("dnd", "headsup_off", "panel_lock", "popup_block", "app_block", "screen_on", "touch", "haptic_off")),
    ROOT("Root", listOf("cpu_gov", "gpu_boost", "top_app", "io_boost")),
}

/**
 * The live panel, "split console" style: a MONITOR wing slides in from one side (left, or the top on
 * a portrait screen) and a CONTROL wing from the other, so the game stays visible in the middle.
 * Tap the middle, a wing's tab or ✕ to close.
 */
@Composable
fun FloatingPanel(pkg: String, label: String, onClose: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val anim by animateFloatAsState(if (shown) 1f else 0f, tween(260), label = "panel")
    val k = if (LocalEffects.current) anim else 1f
    val see by Prefs.panelAlpha.collectAsState()
    val noTap = remember { MutableInteractionSource() }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = .14f * k))
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClose),
    ) {
        val wide = maxWidth > maxHeight
        if (wide) {
            val lw = min(maxWidth * 0.36f, 330.dp)
            val rw = min(maxWidth * 0.42f, 390.dp)
            Row(
                Modifier.align(Alignment.CenterStart).fillMaxHeight().graphicsLayer { translationX = -(1f - k) * (lw + 24.dp).toPx() },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    Modifier.width(lw).fillMaxHeight().wing(Edge.LEFT, see).clickable(noTap, null) {}
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
                        .padding(start = 14.dp, end = 26.dp, top = 12.dp, bottom = 12.dp),
                ) {
                    WingTitle("Monitor", GS.Red)
                    Spacer(Modifier.height(8.dp))
                    GameHeader(pkg, label)
                    Spacer(Modifier.height(10.dp))
                    Column(Modifier.weight(1f).vScroll()) { StatsColumn() }
                }
                WingTab(Edge.LEFT, onClose)
            }
            Row(
                Modifier.align(Alignment.CenterEnd).fillMaxHeight().graphicsLayer { translationX = (1f - k) * (rw + 24.dp).toPx() },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WingTab(Edge.RIGHT, onClose)
                Column(
                    Modifier.width(rw).fillMaxHeight().wing(Edge.RIGHT, see).clickable(noTap, null) {}
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Vertical))
                        .padding(start = 26.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WingTitle("Control", GS.Violet, Modifier.weight(1f))
                        HeaderButtons(onClose)
                    }
                    Spacer(Modifier.height(8.dp))
                    LiveFeatures(pkg, ownScroll = true)
                    Spacer(Modifier.height(8.dp))
                    Actions(pkg)
                }
            }
        } else {
            val th = maxHeight * 0.38f
            val bh = min(maxHeight * 0.44f, 520.dp)
            Column(
                Modifier.align(Alignment.TopCenter).fillMaxWidth().heightIn(max = th)
                    .graphicsLayer { translationY = -(1f - k) * th.toPx() }
                    .wing(Edge.TOP, see).clickable(noTap, null) {}
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { GameHeader(pkg, label) }
                    HeaderButtons(onClose)
                }
                Spacer(Modifier.height(8.dp))
                Column(Modifier.weight(1f, fill = false).vScroll()) { StatsColumn() }
                Grip(onClose)
            }
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(bh)
                    .graphicsLayer { translationY = (1f - k) * bh.toPx() }
                    .wing(Edge.BOTTOM, see).clickable(noTap, null) {}
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 10.dp),
            ) {
                Grip(onClose)
                WingTitle("Control", GS.Violet)
                Spacer(Modifier.height(6.dp))
                LiveFeatures(pkg, ownScroll = true)
                Spacer(Modifier.height(8.dp))
                Actions(pkg)
            }
        }
    }
}

// ---------------- wing look ----------------

private enum class Edge { LEFT, RIGHT, TOP, BOTTOM }

private val CUT_BIG = 34.dp
private val CUT_SMALL = 16.dp

/** Flush with the screen edge; the side facing the game has both corners cut, a big cut and a small one. */
private class WingShape(private val edge: Edge) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(outline(edge, size, with(density) { CUT_BIG.toPx() }, with(density) { CUT_SMALL.toPx() }))
}

private fun outline(edge: Edge, size: Size, b: Float, s: Float): Path {
    val w = size.width
    val h = size.height
    return Path().apply {
        when (edge) {
            Edge.LEFT -> { moveTo(0f, 0f); lineTo(w - b, 0f); lineTo(w, b); lineTo(w, h - s); lineTo(w - s, h); lineTo(0f, h) }
            Edge.RIGHT -> { moveTo(w, 0f); lineTo(b, 0f); lineTo(0f, b); lineTo(0f, h - s); lineTo(s, h); lineTo(w, h) }
            Edge.TOP -> { moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h - s); lineTo(w - s, h); lineTo(b, h); lineTo(0f, h - b) }
            Edge.BOTTOM -> { moveTo(0f, h); lineTo(0f, b); lineTo(b, 0f); lineTo(w - s, 0f); lineTo(w, s); lineTo(w, h) }
        }
        close()
    }
}

/** Only the side that faces the game: that is where the neon line runs. */
private fun innerEdge(edge: Edge, size: Size, b: Float, s: Float): Path {
    val w = size.width
    val h = size.height
    return Path().apply {
        when (edge) {
            Edge.LEFT -> { moveTo(w - b, 0f); lineTo(w, b); lineTo(w, h - s); lineTo(w - s, h) }
            Edge.RIGHT -> { moveTo(b, 0f); lineTo(0f, b); lineTo(0f, h - s); lineTo(s, h) }
            Edge.TOP -> { moveTo(0f, h - b); lineTo(b, h); lineTo(w - s, h); lineTo(w, h - s) }
            Edge.BOTTOM -> { moveTo(0f, b); lineTo(b, 0f); lineTo(w - s, 0f); lineTo(w, s) }
        }
    }
}

/**
 * NOX wing surface: deep gradient that gets lighter toward the game, fine diagonal hairlines, a red
 * glow at the big cut and a violet one at the far end, and a red-to-violet neon line on the inner side.
 */
private fun Modifier.wing(edge: Edge, see: Float): Modifier = this
    .clip(WingShape(edge))
    .drawBehind {
        val deep = Color(0xFF07070C).copy(alpha = see)
        val lift = Color(0xFF1C1222).copy(alpha = see)
        val base = when (edge) {
            Edge.LEFT -> Brush.horizontalGradient(listOf(deep, lift))
            Edge.RIGHT -> Brush.horizontalGradient(listOf(lift, deep))
            Edge.TOP -> Brush.verticalGradient(listOf(deep, lift))
            Edge.BOTTOM -> Brush.verticalGradient(listOf(lift, deep))
        }
        drawRect(base)
        // hairlines
        val step = 16.dp.toPx()
        val line = Color.White.copy(alpha = .028f)
        var x = -size.height
        while (x < size.width) {
            drawLine(line, Offset(x, 0f), Offset(x + size.height, size.height), 1f)
            x += step
        }
        // glows: red at the big cut, violet at the other end
        val (hot, cool) = when (edge) {
            Edge.LEFT -> Offset(size.width, 0f) to Offset(size.width, size.height)
            Edge.RIGHT -> Offset(0f, 0f) to Offset(0f, size.height)
            Edge.TOP -> Offset(0f, size.height) to Offset(size.width, size.height)
            Edge.BOTTOM -> Offset(0f, 0f) to Offset(size.width, 0f)
        }
        val r = size.minDimension * 0.9f
        drawRect(Brush.radialGradient(listOf(GS.Red.copy(alpha = .20f * see), Color.Transparent), hot, r))
        drawRect(Brush.radialGradient(listOf(GS.Violet.copy(alpha = .16f * see), Color.Transparent), cool, r))
        // neon inner edge (a soft wide pass under a sharp one)
        val b = CUT_BIG.toPx()
        val s = CUT_SMALL.toPx()
        val edgePath = innerEdge(edge, size, b, s)
        val neon = Brush.linearGradient(listOf(GS.Red, GS.RedSoft, GS.Violet), hot, cool)
        drawPath(edgePath, neon, alpha = .35f, style = Stroke(7.dp.toPx()))
        drawPath(edgePath, neon, style = Stroke(2.dp.toPx()))
        // signature: three slashes beside the big cut
        val sl = 7.dp.toPx()
        val gap = 6.dp.toPx()
        for (i in 0 until 3) {
            val c = GS.Red.copy(alpha = .9f - i * .25f)
            val o = b + 10.dp.toPx() + i * gap
            when (edge) {
                Edge.LEFT -> drawLine(c, Offset(size.width - 6.dp.toPx(), o), Offset(size.width - 6.dp.toPx() - sl, o + sl), 2.dp.toPx(), StrokeCap.Round)
                Edge.RIGHT -> drawLine(c, Offset(6.dp.toPx(), o), Offset(6.dp.toPx() + sl, o + sl), 2.dp.toPx(), StrokeCap.Round)
                Edge.TOP -> drawLine(c, Offset(o, size.height - 6.dp.toPx()), Offset(o + sl, size.height - 6.dp.toPx() - sl), 2.dp.toPx(), StrokeCap.Round)
                Edge.BOTTOM -> drawLine(c, Offset(o, 6.dp.toPx()), Offset(o + sl, 6.dp.toPx() + sl), 2.dp.toPx(), StrokeCap.Round)
            }
        }
    }

/** A small chamfered tab on the inner side of a wing; tapping it folds the panel away. */
@Composable
private fun WingTab(edge: Edge, onClose: () -> Unit) {
    val shape = GenericShape { size, _ ->
        val c = size.width * 0.55f
        if (edge == Edge.LEFT) {
            moveTo(0f, 0f); lineTo(size.width, c); lineTo(size.width, size.height - c); lineTo(0f, size.height)
        } else {
            moveTo(size.width, 0f); lineTo(0f, c); lineTo(0f, size.height - c); lineTo(size.width, size.height)
        }
        close()
    }
    Box(
        Modifier.size(18.dp, 64.dp).clip(shape)
            .background(Brush.verticalGradient(listOf(GS.Red, GS.Violet)))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center,
    ) { Text(if (edge == Edge.LEFT) "‹" else "›", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black) }
}

/** Grab bar on a portrait wing; tap to fold the panel away. */
@Composable
private fun ColumnScope.Grip(onClose: () -> Unit) {
    Box(
        Modifier.align(Alignment.CenterHorizontally).padding(vertical = 4.dp).size(64.dp, 18.dp)
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(42.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(Brush.horizontalGradient(listOf(GS.Red, GS.Violet))))
    }
}

/** Wing heading: three slanted bars and a spaced-out name. */
@Composable
private fun WingTitle(text: String, accent: Color, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(22.dp, 12.dp)) {
            val bw = 4.dp.toPx()
            for (i in 0 until 3) {
                val x = i * 7.dp.toPx()
                val p = Path().apply {
                    moveTo(x + 3.dp.toPx(), 0f); lineTo(x + 3.dp.toPx() + bw, 0f); lineTo(x + bw, size.height); lineTo(x, size.height); close()
                }
                drawPath(p, accent.copy(alpha = 1f - i * .3f))
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(text.uppercase(), color = GS.Text, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f, fill = false).width(40.dp).height(1.dp).background(Brush.horizontalGradient(listOf(accent.copy(alpha = .6f), Color.Transparent))))
    }
}

@Composable
private fun GameHeader(pkg: String, label: String) {
    val session by BoostSession.state.collectAsState()
    val active = session as? SessionState.Active
    val since = active?.since ?: System.currentTimeMillis()
    val now by produceState(System.currentTimeMillis()) { while (true) { value = System.currentTimeMillis(); delay(1000) } }
    val sec = ((now - since) / 1000).coerceAtLeast(0)
    Row(verticalAlignment = Alignment.CenterVertically) {
        AppIcon(pkg, 34.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = GS.Text, fontSize = 15.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(GS.Green))
                Spacer(Modifier.width(5.dp))
                Text("LIVE", color = GS.Green, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.width(8.dp))
                Text("%d:%02d:%02d".format(sec / 3600, sec / 60 % 60, sec % 60), color = GS.Dim, fontSize = 11.sp)
                active?.let {
                    Spacer(Modifier.width(8.dp))
                    Text("{0} features on".replace("{0}", "${it.features.count { f -> f.ok }}"), color = GS.Faint, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun HeaderButtons(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val see by Prefs.panelAlpha.collectAsState()
    Row(verticalAlignment = Alignment.CenterVertically) {
        // Panel transparency: 94% → 86% → 70%, remembered.
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = .07f))
                .border(1.dp, Color.White.copy(alpha = .14f), CircleShape)
                .clickable { Prefs.setPanelAlpha(PANEL_ALPHAS[(PANEL_ALPHAS.indexOfFirst { kotlin.math.abs(it - see) < 0.01f } + 1) % PANEL_ALPHAS.size]) },
            contentAlignment = Alignment.Center,
        ) { Text("◐", color = GS.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(6.dp))
        RoundIcon(Icons.Filled.Home) {
            ctx.startActivity(Intent(ctx, GameSpaceActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            onClose()
        }
        Spacer(Modifier.width(6.dp))
        RoundIcon(Icons.Filled.Close, onClose)
    }
}

@Composable
private fun RoundIcon(icon: ImageVector, onClick: () -> Unit) {
    Box(
        Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = .07f))
            .border(1.dp, Color.White.copy(alpha = .14f), CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = GS.Text, modifier = Modifier.size(18.dp)) }
}

// ---------------- stats ----------------

@Composable
private fun ColumnScope.StatsColumn() {
    val s = LiveStats.stats.collectAsState().value ?: Stats()
    val history by LiveStats.fps.collectAsState()
    val fc = fpsColor(s.fps)
    Card {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("FPS", color = GS.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(s.fps?.toString() ?: "--", color = fc, fontSize = 30.sp, fontWeight = FontWeight.Black, lineHeight = 31.sp)
                s.screenHz?.let { Text("{0} Hz screen".replace("{0}", "$it"), color = GS.Dim, fontSize = 10.sp, maxLines = 1) }
                Text(
                    if (history.size > 2) "min {0} • avg {1}".replace("{0}", "${history.min()}").replace("{1}", "${history.average().toInt()}") else " ",
                    color = GS.Faint, fontSize = 10.sp, maxLines = 1,
                )
            }
            Spacer(Modifier.width(14.dp))
            Spark(history, fc, Modifier.weight(1f).height(50.dp))
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Ring("CPU", s.cpu, s.cpu?.let { "$it%" } ?: "--", GS.Red, Modifier.weight(1f), s.cpuMhz?.let { "%.2f GHz".format(it / 1000f) })
        Ring("GPU", s.gpu, s.gpu?.let { "$it%" } ?: "--", GS.Violet, Modifier.weight(1f), s.gpuMhz?.let { "$it MHz" })
        Ring("RAM", s.ramPct, "${s.ramPct}%", GS.Cyan, Modifier.weight(1f), if (s.ramTotalMb > 0) "%.1f / %.0f GB".format(s.ramUsedMb / 1024f, s.ramTotalMb / 1024f) else null)
    }
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val t = s.cpuTemp ?: s.batTemp
        Tile("TEMP", if (t > 0f) "%.0f°C".format(t) else "--", if (t >= 43f) GS.Red else if (t >= 40f) GS.Amber else GS.Text, Modifier.weight(0.9f))
        Tile(
            "BATTERY", "${s.battery}%", if (s.battery <= 15) GS.Red else GS.Text, Modifier.weight(1.3f),
            sub = s.currentMa?.let { "${kotlin.math.abs(it)} mA" + if (s.charging) " ⚡" else "" },
        )
        val ping = s.ping
        Tile(
            "PING", ping?.let { "$it ms" } ?: "--",
            when {
                ping == null -> GS.Dim
                ping < 60 -> GS.Green
                ping < 120 -> GS.Amber
                else -> GS.Red
            },
            Modifier.weight(0.9f),
        )
    }
    Spacer(Modifier.height(6.dp))
    Connection()
}

/** FPS sparkline over the whole width, with a soft fill and the 60 FPS line. */
@Composable
private fun Spark(values: List<Int>, color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val top = maxOf(60, values.maxOrNull() ?: 60).toFloat() * 1.1f
        fun y(v: Float) = size.height - (v / top).coerceIn(0f, 1f) * size.height
        drawLine(Color.White.copy(alpha = .08f), Offset(0f, y(60f)), Offset(size.width, y(60f)), 1.dp.toPx())
        if (values.size < 2) return@Canvas
        val step = size.width / (values.size - 1)
        val line = androidx.compose.ui.graphics.Path()
        values.forEachIndexed { i, v -> if (i == 0) line.moveTo(0f, y(v.toFloat())) else line.lineTo(i * step, y(v.toFloat())) }
        val fill = androidx.compose.ui.graphics.Path().apply { addPath(line); lineTo(size.width, size.height); lineTo(0f, size.height); close() }
        drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = .35f), Color.Transparent)))
        drawPath(line, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(color, 3.5.dp.toPx(), Offset(size.width, y(values.last().toFloat())))
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.fillMaxWidth().clip(shape).background(Color(0xFF0A0910).copy(alpha = .55f))
            .border(1.dp, Color.White.copy(alpha = .08f), shape).padding(10.dp),
        content = content,
    )
}

/** Load ring: track + arc with the value and name inside; colour shifts to amber / red when busy. */
@Composable
private fun Ring(label: String, pct: Int?, value: String, accent: Color, modifier: Modifier, sub: String?) {
    val anim by animateFloatAsState(((pct ?: 0) / 100f).coerceIn(0f, 1f), tween(600), label = label)
    val p = if (LocalEffects.current) anim else ((pct ?: 0) / 100f).coerceIn(0f, 1f)
    val c = when {
        pct == null -> accent
        pct >= 90 -> GS.Red
        pct >= 75 -> GS.Amber
        else -> accent
    }
    Card(modifier) {
        Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(52.dp)) {
                val st = 5.dp.toPx()
                val inset = st / 2
                val arc = Size(size.width - st, size.height - st)
                drawArc(Color.White.copy(alpha = .08f), 135f, 270f, false, Offset(inset, inset), arc, style = Stroke(st, cap = StrokeCap.Round))
                if (pct != null) drawArc(Brush.sweepGradient(listOf(c.copy(alpha = .5f), c)), 135f, 270f * p, false, Offset(inset, inset), arc, style = Stroke(st, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(value, color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.Black, lineHeight = 14.sp)
                Text(label, color = GS.Dim, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, lineHeight = 9.sp)
            }
        }
        Text(sub ?: " ", color = GS.Faint, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun Tile(label: String, value: String, color: Color, modifier: Modifier, sub: String? = null) {
    Card(modifier) {
        Text(label, color = GS.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1)
            if (sub != null) {
                Spacer(Modifier.width(6.dp))
                Text(sub, color = GS.Faint, fontSize = 10.sp, maxLines = 1, modifier = Modifier.padding(bottom = 3.dp))
            }
        }
    }
}

private data class Conn(val type: String, val bars: Int?, val detail: String?, val down: Long, val up: Long)

/** Network type, signal and live download / upload speed of the whole phone. */
@Composable
private fun Connection() {
    val ctx = LocalContext.current
    val c by produceState(Conn("…", null, null, 0, 0)) {
        var rx = TrafficStats.getTotalRxBytes()
        var tx = TrafficStats.getTotalTxBytes()
        var t = System.nanoTime()
        while (true) {
            val base = withContext(Dispatchers.IO) { readConn(ctx) }
            val nrx = TrafficStats.getTotalRxBytes()
            val ntx = TrafficStats.getTotalTxBytes()
            val nt = System.nanoTime()
            val secs = ((nt - t) / 1e9).coerceAtLeast(0.2)
            value = base.copy(down = ((nrx - rx).coerceAtLeast(0) / secs).toLong(), up = ((ntx - tx).coerceAtLeast(0) / secs).toLong())
            rx = nrx; tx = ntx; t = nt
            delay(1000)
        }
    }
    Card {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("CONNECTION", color = GS.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(c.type, color = GS.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    c.bars?.let { Spacer(Modifier.width(8.dp)); SignalBars(it) }
                    c.detail?.let { Spacer(Modifier.width(8.dp)); Text(it, color = GS.Faint, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("↓ " + speed(c.down), color = GS.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("↑ " + speed(c.up), color = GS.Violet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SignalBars(level: Int) {
    Canvas(Modifier.size(18.dp, 12.dp)) {
        val bw = size.width / 5.5f
        for (i in 0 until 4) {
            val bh = size.height * (i + 1) / 4f
            drawRoundRect(
                if (i < level) GS.Green else Color.White.copy(alpha = .15f),
                Offset(i * bw * 1.45f, size.height - bh), Size(bw, bh), CornerRadius(1.5f, 1.5f),
            )
        }
    }
}

private fun speed(bps: Long): String = when {
    bps >= 1_000_000 -> "%.1f MB/s".format(bps / 1_000_000f)
    bps >= 1_000 -> "${bps / 1_000} KB/s"
    else -> "$bps B/s"
}

@Suppress("DEPRECATION")
private fun readConn(ctx: Context): Conn {
    val cm = ctx.getSystemService(ConnectivityManager::class.java)
    val caps = try {
        cm.getNetworkCapabilities(cm.activeNetwork)
    } catch (_: Throwable) {
        null
    } ?: return Conn("Offline", null, null, 0, 0)
    return when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
            val wm = ctx.applicationContext.getSystemService(WifiManager::class.java)
            val info = try { wm.connectionInfo } catch (_: Throwable) { null }
            val rssi = (if (Build.VERSION.SDK_INT >= 29) caps.signalStrength.takeIf { it != Int.MIN_VALUE } else null) ?: info?.rssi
            val bars = rssi?.let { if (it >= -55) 4 else if (it >= -67) 3 else if (it >= -78) 2 else if (it >= -88) 1 else 0 }
            val link = info?.linkSpeed?.takeIf { it > 0 }
            Conn("Wi-Fi", bars, listOfNotNull(rssi?.let { "$it dBm" }, link?.let { "$it Mbps" }).joinToString(" • ").ifEmpty { null }, 0, 0)
        }
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
            val level = if (Build.VERSION.SDK_INT >= 28) try {
                ctx.getSystemService(TelephonyManager::class.java).signalStrength?.level
            } catch (_: Throwable) {
                null
            } else null
            Conn("Mobile data", level, null, 0, 0)
        }
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> Conn("Ethernet", null, null, 0, 0)
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> Conn("VPN", null, null, 0, 0)
        else -> Conn("Connected", null, null, 0, 0)
    }
}

// ---------------- live features ----------------

@Composable
private fun ColumnScope.LiveFeatures(pkg: String, ownScroll: Boolean) {
    val ctx = LocalContext.current
    val core by ShellManager.status.collectAsState()
    val all by Prefs.gameSettings.collectAsState()
    val sel = all[pkg] ?: Prefs.settingsFor(pkg)
    val session by BoostSession.state.collectAsState()
    val applied = (session as? SessionState.Active)?.features.orEmpty().associateBy { it.id }
    val tabs = LiveTab.entries.filter { it != LiveTab.ROOT || core.hasRoot }
    var tab by rememberSaveable { mutableStateOf(LiveTab.DISPLAY.name) }
    val cur = tabs.firstOrNull { it.name == tab } ?: LiveTab.DISPLAY

    Row(Modifier.fillMaxWidth().hScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        tabs.forEach { t ->
            val on = t == cur
            val shape = RoundedCornerShape(10.dp)
            Box(
                Modifier.clip(shape)
                    .background(if (on) Brush.horizontalGradient(listOf(GS.RedDeep, GS.Red)) else Brush.horizontalGradient(listOf(Color.White.copy(alpha = .06f), Color.White.copy(alpha = .03f))))
                    .border(1.dp, if (on) GS.RedSoft.copy(alpha = .6f) else Color.White.copy(alpha = .1f), shape)
                    .clickable { tab = t.name }.padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                val n = t.ids.count { sel.containsKey(it) }
                Text(t.title.uppercase() + if (n > 0) " · $n" else "", color = if (on) Color.White else GS.Dim, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    Text("Changes apply to the running game right away and are saved for this game.", color = GS.Faint, fontSize = 10.sp, lineHeight = 12.sp)
    Spacer(Modifier.height(4.dp))
    Column(if (ownScroll) Modifier.weight(1f).fillMaxWidth().vScroll() else Modifier.fillMaxWidth()) {
        if (cur == LiveTab.COLOR) ColorTab(pkg, sel, applied)
        else cur.ids.mapNotNull { Features[it] }.forEach { f ->
            LiveRow(ctx, pkg, f, sel, applied[f.id], FeatureEngine.isSupported(f, core.hasRoot))
            Divider()
        }
    }
}

@Composable
private fun LiveRow(ctx: Context, pkg: String, f: Feature, sel: Map<String, String>, applied: AppliedFeature?, supported: Boolean) {
    val v = sel[f.id]
    val lastApps = if (f.id == "app_block") Prefs.lastBlocked(pkg) else null
    val canTurnOn = supported && (f.id != "app_block" || !lastApps.isNullOrEmpty() || v != null)
    fun set(value: String?) = setFeature(pkg, f.id, value)
    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(f.title, color = if (supported) GS.Text else GS.Faint, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    FeatureTags(f, gap = 5.dp)
                }
                val status = when {
                    !supported -> if (f.root) "Needs Root" else "Needs Android {0}+".replace("{0}", "${androidVersion(f.minSdk)}")
                    f.id == "app_block" && v == null && lastApps.isNullOrEmpty() -> "Choose the apps in Game Space › Tuning first"
                    f.id == "app_block" && v != null -> "{0} apps paused while playing".replace("{0}", "${FeatureEngine.blockedApps(v).size}")
                    applied != null && !applied.ok -> "Not applied" + (applied.note?.let { " • $it" } ?: "")
                    applied?.note != null && v != null -> applied.note
                    else -> null
                }
                if (status != null) Text(status, color = if (applied != null && !applied.ok) GS.RedSoft else GS.Faint, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            NeonSwitch(v != null, enabled = canTurnOn || v != null) { on ->
                when {
                    f.id == "app_block" && on -> set(lastApps)
                    f.id == "app_block" -> { Prefs.setLastBlocked(pkg, v); set(null) }
                    on -> set(f.defaultValue)
                    else -> set(null)
                }
            }
        }
        val opts = when (f.id) {
            "refresh" -> {
                val max = remember { FeatureEngine.maxRefresh(ctx) }
                f.options.filter { it.value.toFloat() <= max + 1 }
            }
            "app_block" -> emptyList()
            else -> f.options
        }
        if (opts.isNotEmpty() && v != null && supported) {
            Spacer(Modifier.height(6.dp))
            Row(Modifier.hScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                opts.forEach { o ->
                    val s = o.value == v
                    val shape = RoundedCornerShape(9.dp)
                    Text(
                        if (f.id == "refresh") "${o.label} Hz" else o.label, color = if (s) Color.White else GS.Dim, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(shape).background(if (s) GS.Red else Color.White.copy(alpha = .05f))
                            .border(1.dp, GS.Red.copy(alpha = if (s) 1f else .3f), shape)
                            .clickable { set(o.value) }.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

private fun androidVersion(sdk: Int): String = when (sdk) {
    28 -> "9"; 29 -> "10"; 30 -> "11"; 31, 32 -> "12"; 33 -> "13"; 34 -> "14"; 35 -> "15"; else -> "API $sdk"
}

@Composable
private fun Actions(pkg: String) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var trimming by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(confirm) { if (confirm) { delay(3000); confirm = false } }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ActionButton(if (trimming) "TRIMMING…" else "⚡ TRIM RAM", GS.Cyan, Modifier.weight(1f), enabled = !trimming) {
            trimming = true
            scope.launch {
                val r = withContext(Dispatchers.Default) { FeatureEngine.trimNow(ctx, pkg) }
                trimming = false
                ctx.toast(if (r == null) "No core permission" else "RAM trimmed • {0}".replace("{0}", r))
            }
        }
        ActionButton(if (confirm) "TAP AGAIN TO CONFIRM" else "TURN OFF ALL", GS.Red, Modifier.weight(1f)) {
            if (!confirm) confirm = true else GameBoostService.stop(ctx)
        }
    }
}

@Composable
private fun ActionButton(text: String, accent: Color, modifier: Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier.clip(shape).background(Brush.horizontalGradient(listOf(accent.copy(alpha = .22f), accent.copy(alpha = .08f))))
            .border(1.dp, accent.copy(alpha = .55f), shape).clickable(enabled = enabled, onClick = onClick).padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = if (enabled) Color.White else GS.Dim, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp, maxLines = 1) }
}
