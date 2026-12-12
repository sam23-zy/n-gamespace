package com.kyro.game.space.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.data.model.DeviceStats
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroGreen
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.KyroViolet
import com.kyro.game.space.ui.theme.appStrings

/**
 * Live device telemetry as HUD readouts: temperature, ping and memory tiles, a memory
 * bar and the shortcut to the network optimizer.
 */
@Composable
fun PerformanceCards(
    stats: DeviceStats,
    onOpenNetworkOptimizer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = appStrings()

    val tempDisplay = stats.cpuTempC?.let { "%.1f".format(it) } ?: "--"
    val batteryTempDisplay = stats.batteryTempC?.let { "%.1f°C".format(it) } ?: "N/A"
    val isOverheating = (stats.cpuTempC ?: 0f) > 55f || (stats.batteryTempC ?: 0f) > 42f
    val isWarm = (stats.cpuTempC ?: 0f) > 45f || (stats.batteryTempC ?: 0f) > 38f
    val tempColor = when {
        isOverheating -> MaterialTheme.colorScheme.error
        isWarm -> KyroOrange
        else -> KyroGreen
    }

    val pingColor = when {
        stats.pingMs == null -> MaterialTheme.colorScheme.error
        stats.pingMs < 50 -> KyroGreen
        stats.pingMs < 120 -> KyroOrange
        else -> MaterialTheme.colorScheme.error
    }

    val ramColor = when {
        stats.ramUsagePercent >= 90 -> MaterialTheme.colorScheme.error
        stats.ramUsagePercent >= 75 -> KyroOrange
        else -> KyroCyan
    }

    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HudStatTile(
                label = strings.perfTemperature,
                value = tempDisplay,
                unit = if (stats.cpuTempC != null) "°C" else null,
                valueColor = tempColor,
                detail = "${strings.perfBattery} $batteryTempDisplay",
                active = isOverheating,
                modifier = Modifier
                    .weight(1f)
                    .testTag("temperature_card")
            )
            HudStatTile(
                label = strings.perfNetworkPing,
                value = stats.pingMs?.toString() ?: "--",
                unit = if (stats.pingMs != null) "ms" else null,
                valueColor = pingColor,
                detail = if (stats.isOnline) stats.networkType else strings.perfOffline,
                onClick = onOpenNetworkOptimizer,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ping_card")
            )
            HudStatTile(
                label = strings.perfRamUsage,
                value = "${stats.ramUsagePercent}",
                unit = "%",
                valueColor = ramColor,
                detail = "${stats.usedRamMb}/${stats.totalRamMb} MB",
                modifier = Modifier
                    .weight(1f)
                    .testTag("ram_card")
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "RAM",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.width(10.dp))
            HudProgressBar(
                progress = stats.ramUsagePercent / 100f,
                colors = listOf(KyroViolet, ramColor),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${strings.perfAvailableRamPrefix} ${stats.availRamMb} ${strings.perfAvailableRamSuffix}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                Text(
                    text = "${strings.perfHealth}: ${stats.batteryHealth} · ${stats.batteryLevel}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (stats.isOnline) KyroGreen else MaterialTheme.colorScheme.error)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (stats.isOnline) stats.pingHost else strings.perfOffline,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            GlassButton(
                text = strings.perfOptimizeRepair,
                onClick = onOpenNetworkOptimizer,
                icon = Icons.Default.Tune,
                tint = KyroCyan,
                height = 40.dp,
                modifier = Modifier.testTag("open_network_optimizer_button")
            )
        }
    }
}
