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
    com.kyro.game.space.gs.core.Prefs.rated = true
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

/** Home: a simple text notice, shown only while an update is available, downloading or ready. Tap it to update. */
@Composable
fun UpdateBanner(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val state by GooglePlayManager.updateState.collectAsState()
    // Ask Play once when Home is shown (the launcher also checks on start and resume).
    LaunchedEffect(Unit) {
        if (GooglePlayManager.updateState.value is AppUpdateState.Idle) GooglePlayManager.checkForUpdate(ctx)
    }
    val text = when (val s = state) {
        is AppUpdateState.Available -> "A new version of NOX - Game Space is available on Google Play. Tap to update."
        is AppUpdateState.Downloading -> "Downloading the update… {0}%".replace("{0}", "${progress(s)}")
        AppUpdateState.Downloaded -> "Update downloaded. Tap to restart and install."
        // Nothing is emitted when there is no update, so Home keeps its usual spacing.
        else -> return
    }
    GlassCard(
        modifier.appear(0), corner = 20.dp, accent = GS.Amber,
        padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = {
            when (val s = state) {
                is AppUpdateState.Available -> startPlayUpdate(ctx, s)
                AppUpdateState.Downloaded -> GooglePlayManager.completeUpdate()
                else -> {}
            }
        },
    ) {
        Text("UPDATE", color = GS.Amber, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Spacer(Modifier.height(2.dp))
        Text(text, color = GS.Text, fontSize = 12.sp, lineHeight = 16.sp)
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
