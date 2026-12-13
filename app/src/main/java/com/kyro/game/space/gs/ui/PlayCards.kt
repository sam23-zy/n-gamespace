package com.kyro.game.space.gs.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.BuildConfig
import com.kyro.game.space.util.AppUpdateState
import com.kyro.game.space.util.GooglePlayManager

/** Starts the Play in-app update, or opens the store page when Play cannot run it. */
private fun startPlayUpdate(ctx: android.content.Context, state: AppUpdateState.Available) {
    val act = ctx.findActivity()
    val started = act != null && GooglePlayManager.startUpdate(act, state.appUpdateInfo)
    if (!started) {
        ctx.toast("Could not start the update, opening Google Play")
        GooglePlayManager.openPlayStore(ctx)
    }
}

private fun rateApp(ctx: android.content.Context) {
    val act = ctx.findActivity()
    if (act != null) GooglePlayManager.launchInAppReview(act) else GooglePlayManager.openPlayStore(ctx)
}

/** Settings card: Google Play in-app update and rating. */
@Composable
fun GooglePlayCard(modifier: Modifier) {
    val ctx = LocalContext.current
    val state by GooglePlayManager.updateState.collectAsState()
    GlassCard(modifier, corner = 20.dp, accent = GS.Green) {
        SectionTitle("Google Play", accent = GS.Green, trailing = "v${BuildConfig.VERSION_NAME}")

        // ---- in-app update ----
        PlayRow(
            icon = Icons.Filled.Refresh,
            tint = if (state is AppUpdateState.Available || state is AppUpdateState.Downloaded) GS.Amber else GS.Green,
            title = "App update",
            sub = when (val s = state) {
                AppUpdateState.Idle -> "Check Google Play for a newer version"
                AppUpdateState.Checking -> "Checking for updates…"
                is AppUpdateState.UpToDate -> "Up to date • v${s.versionName}"
                is AppUpdateState.Available -> "Update available • build ${s.availableVersionCode}"
                is AppUpdateState.Downloading -> "Downloading update… ${progress(s)}%"
                AppUpdateState.Downloaded -> "Update downloaded • restart to install"
                is AppUpdateState.Error -> "Couldn't check for updates"
            },
        ) {
            when (val s = state) {
                AppUpdateState.Checking -> SmallButton("CHECKING", primary = false, enabled = false) {}
                is AppUpdateState.Available -> SmallButton("UPDATE") { startPlayUpdate(ctx, s) }
                is AppUpdateState.Downloading -> Text("${progress(s)}%", color = GS.Amber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                AppUpdateState.Downloaded -> SmallButton("RESTART") { GooglePlayManager.completeUpdate() }
                is AppUpdateState.Error -> SmallButton("RETRY", primary = false) { GooglePlayManager.checkForUpdate(ctx) }
                else -> SmallButton("CHECK", primary = false) { GooglePlayManager.checkForUpdate(ctx) }
            }
        }
        (state as? AppUpdateState.Downloading)?.let { ProgressLine(progress(it) / 100f) }
        Divider()

        // ---- rating ----
        PlayRow(Icons.Filled.Star, GS.Amber, "Rate NOX - Game Space", "Enjoying the app? Leave a quick rating") {
            SmallButton("RATE") { rateApp(ctx) }
        }
        PlayRow(Icons.Filled.ThumbUp, GS.Cyan, "Review on Google Play", "Open the store page to write a review or update manually") {
            SmallButton("OPEN", primary = false) { GooglePlayManager.openPlayStore(ctx) }
        }
    }
}

/** Home banner, shown only while an update is available, downloading or ready to install. */
@Composable
fun UpdateBanner(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val state by GooglePlayManager.updateState.collectAsState()
    // Ask Play once when Home is shown (the launcher also checks on start and resume).
    LaunchedEffect(Unit) {
        if (GooglePlayManager.updateState.value is AppUpdateState.Idle) GooglePlayManager.checkForUpdate(ctx)
    }
    val show = state is AppUpdateState.Available || state is AppUpdateState.Downloading || state is AppUpdateState.Downloaded
    // Nothing is emitted when there is no update, so Home keeps its usual spacing.
    if (!show) return
    Column(modifier.appear(0)) {
        GlassCard(Modifier.fillMaxWidth(), corner = 20.dp, accent = GS.Amber, highlight = true) {
            PlayRow(
                icon = Icons.Filled.Refresh,
                tint = GS.Amber,
                title = when (state) {
                    AppUpdateState.Downloaded -> "Update ready"
                    is AppUpdateState.Downloading -> "Downloading update"
                    else -> "Update available"
                },
                sub = when (val s = state) {
                    AppUpdateState.Downloaded -> "Restart to finish installing"
                    is AppUpdateState.Downloading -> "${progress(s)}%"
                    is AppUpdateState.Available -> "A new version (build ${s.availableVersionCode}) is ready on Google Play"
                    else -> ""
                },
            ) {
                when (val s = state) {
                    is AppUpdateState.Available -> SmallButton("UPDATE") { startPlayUpdate(ctx, s) }
                    AppUpdateState.Downloaded -> SmallButton("RESTART") { GooglePlayManager.completeUpdate() }
                    else -> {}
                }
            }
            (state as? AppUpdateState.Downloading)?.let { ProgressLine(progress(it) / 100f) }
        }
    }
}

private fun progress(s: AppUpdateState.Downloading): Int =
    if (s.totalBytes > 0) ((s.bytesDownloaded * 100) / s.totalBytes).toInt().coerceIn(0, 100) else 0

@Composable
private fun ProgressLine(f: Float) {
    Box(Modifier.fillMaxWidth().padding(top = 6.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = .08f))) {
        Box(Modifier.fillMaxWidth(f.coerceIn(0f, 1f)).fillMaxHeight().background(Brush.horizontalGradient(listOf(GS.Amber, GS.Green))))
    }
}

@Composable
private fun PlayRow(icon: ImageVector, tint: Color, title: String, sub: String, action: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = .14f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
        Column(Modifier.weight(1f)) {
            Text(title, color = GS.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (sub.isNotEmpty()) Text(sub, color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
        }
        Spacer(Modifier.width(2.dp))
        action()
    }
}
