package com.kyro.game.space.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.data.model.ConnectionOverview
import com.kyro.game.space.data.model.ConnectionStatus
import com.kyro.game.space.data.model.ExecutionMethod
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroGreen
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.KyroPrimary
import com.kyro.game.space.ui.theme.KyroViolet
import com.kyro.game.space.ui.theme.NoxDisplayFamily
import com.kyro.game.space.ui.theme.appStrings

/**
 * Home hero: the active permission engine, its live status and the main actions.
 */
@Composable
fun ConnectionStatusCard(
    overview: ConnectionOverview,
    onReconnect: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenTerminal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = appStrings()
    val statusColor = when (overview.status) {
        ConnectionStatus.CONNECTED -> KyroGreen
        ConnectionStatus.CONNECTING -> KyroCyan
        ConnectionStatus.PERMISSION_REQUIRED -> KyroOrange
        ConnectionStatus.DISCONNECTED,
        ConnectionStatus.ERROR -> MaterialTheme.colorScheme.error
    }
    val statusIcon = when (overview.status) {
        ConnectionStatus.CONNECTED -> Icons.Default.CheckCircle
        ConnectionStatus.PERMISSION_REQUIRED -> Icons.Default.Warning
        else -> Icons.Default.ErrorOutline
    }
    val statusLabel = when (overview.status) {
        ConnectionStatus.CONNECTED -> strings.statusConnected
        ConnectionStatus.CONNECTING -> strings.statusConnecting
        ConnectionStatus.PERMISSION_REQUIRED -> strings.statusPermission
        ConnectionStatus.DISCONNECTED -> strings.statusDisconnected
        ConnectionStatus.ERROR -> strings.statusError
    }
    val engineName = when (overview.method) {
        ExecutionMethod.SHIZUKU -> strings.engineShizukuName
        ExecutionMethod.MANUAL_ADB -> strings.engineAdbName
        ExecutionMethod.ROOT -> strings.engineRootName
    }
    val readiness = when (overview.status) {
        ConnectionStatus.CONNECTED -> 1f
        ConnectionStatus.PERMISSION_REQUIRED -> 0.62f
        ConnectionStatus.CONNECTING -> 0.4f
        ConnectionStatus.DISCONNECTED, ConnectionStatus.ERROR -> 0.12f
    }

    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .testTag("connection_status_card")
            .animateContentSize(),
        corner = 26.dp,
        highlight = overview.status == ConnectionStatus.CONNECTED,
        accent = if (overview.status == ConnectionStatus.CONNECTED) KyroGreen else KyroPrimary,
        rim = listOf(KyroViolet.copy(alpha = 0.85f), Color.White.copy(alpha = 0.06f), KyroPrimary.copy(alpha = 0.7f)),
        contentPadding = PaddingValues(18.dp)
    ) {
        // Title block + engine emblem
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = overview.androidVersion.uppercase(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = engineName,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = NoxDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = statusLabel,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 0.6.sp,
                        maxLines = 1
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .noxGlow(statusColor, 32.dp, 0.6f)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.12f))
                    .border(1.dp, statusColor.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (overview.status == ConnectionStatus.CONNECTED) Icons.Default.Cable else Icons.Default.Lock,
                    contentDescription = "Connection Engine",
                    tint = statusColor,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Details
        val detailShape = RoundedCornerShape(16.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(detailShape)
                .background(Color.Black.copy(alpha = 0.28f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), detailShape)
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = overview.statusDetails,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            when (overview.method) {
                ExecutionMethod.SHIZUKU -> {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${strings.connServiceLabel}: ${if (overview.shizuku.isRunning) "${strings.connRunning} (API v${overview.shizuku.version})" else strings.connStopped} · ${strings.connPermLabel}: ${if (overview.shizuku.isPermissionGranted) strings.connPermGranted else strings.connPermNotGranted}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!overview.shizuku.isRunning && overview.shizuku.isInstalled) {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        Spacer(modifier = Modifier.height(10.dp))
                        GlassButton(
                            text = strings.btnOpenShizukuApp,
                            onClick = {
                                val launchIntent = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                                if (launchIntent != null) {
                                    context.startActivity(launchIntent)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                ExecutionMethod.MANUAL_ADB -> {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${overview.manualAdb.libAdbDetails}\n${overview.manualAdb.daemonStatus}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (overview.manualAdb.isDaemonInjected) KyroGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ExecutionMethod.ROOT -> {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${strings.connBinaryLabel}: ${if (overview.root.isSuBinaryPresent) "su (${overview.root.suVersion})" else strings.connNotFound} · ${strings.connAccessLabel}: ${if (overview.root.isRootGranted) "${strings.connPermGranted} (uid=0)" else strings.connPermNotGranted}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (overview.root.isRootGranted) KyroGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowButton(
                text = strings.btnReconnect,
                onClick = onReconnect,
                icon = Icons.Default.Refresh,
                height = 46.dp,
                fontSize = 13.sp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("reconnect_button")
            )

            val secondaryModifier = Modifier.weight(1f)
            if (overview.status == ConnectionStatus.PERMISSION_REQUIRED && overview.method == ExecutionMethod.SHIZUKU) {
                GlassButton(
                    text = strings.btnGrant,
                    onClick = onRequestPermission,
                    tint = KyroOrange,
                    height = 46.dp,
                    modifier = secondaryModifier.testTag("grant_shizuku_button")
                )
            } else if (overview.method == ExecutionMethod.MANUAL_ADB && !overview.manualAdb.isDaemonInjected) {
                GlassButton(
                    text = strings.btnSetupInject,
                    onClick = onRequestPermission,
                    tint = KyroCyan,
                    height = 46.dp,
                    modifier = secondaryModifier.testTag("setup_adb_daemon_button")
                )
            } else if (overview.method == ExecutionMethod.ROOT && !overview.root.isRootGranted) {
                GlassButton(
                    text = strings.btnGrantRoot,
                    onClick = onRequestPermission,
                    tint = KyroOrange,
                    height = 46.dp,
                    modifier = secondaryModifier.testTag("grant_root_button")
                )
            } else {
                GlassButton(
                    text = strings.btnTerminal,
                    onClick = onOpenTerminal,
                    icon = Icons.Default.Terminal,
                    height = 46.dp,
                    modifier = secondaryModifier.testTag("terminal_test_button")
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        HudProgressBar(progress = readiness, height = 5.dp)
    }
}
