package com.kyro.game.space.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.data.model.DeviceStats
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroGreen
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.appStrings
import com.kyro.game.space.ui.theme.rememberResponsiveMetrics

/**
 * Live device telemetry: temperature, network ping and memory in a single
 * instrument-style panel. Readouts use large condensed figures; colour only
 * appears when a value needs attention.
 */
@Composable
fun PerformanceCards(
    stats: DeviceStats,
    onOpenNetworkOptimizer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = appStrings()
    val responsive = rememberResponsiveMetrics()
    val readoutSize = if (responsive.isCompactWidth) 24.sp else 28.sp

    val tempDisplay = stats.cpuTempC?.let { "%.1f°".format(it) } ?: "N/A"
    val batteryTempDisplay = stats.batteryTempC?.let { "%.1f°C".format(it) } ?: "N/A"
    val isOverheating = (stats.cpuTempC ?: 0f) > 55f || (stats.batteryTempC ?: 0f) > 42f
    val isWarm = (stats.cpuTempC ?: 0f) > 45f || (stats.batteryTempC ?: 0f) > 38f
    val tempColor = when {
        isOverheating -> MaterialTheme.colorScheme.error
        isWarm -> KyroOrange
        else -> MaterialTheme.colorScheme.onSurface
    }

    val pingDisplay = stats.pingMs?.toString() ?: "N/A"
    val pingColor = when {
        stats.pingMs == null -> MaterialTheme.colorScheme.error
        stats.pingMs < 50 -> KyroGreen
        stats.pingMs < 120 -> KyroOrange
        else -> MaterialTheme.colorScheme.error
    }

    val ramFraction = (stats.ramUsagePercent / 100f).coerceIn(0f, 1f)
    val ramColor = when {
        stats.ramUsagePercent >= 90 -> MaterialTheme.colorScheme.error
        stats.ramUsagePercent >= 75 -> KyroOrange
        else -> KyroCyan
    }

    NoxPanel(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp)
    ) {
        // Readouts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 16.dp)
        ) {
            Readout(
                label = strings.perfTemperature,
                icon = Icons.Default.Thermostat,
                value = tempDisplay,
                unit = if (stats.cpuTempC != null) "C" else null,
                valueColor = tempColor,
                valueSize = readoutSize,
                detail = "${strings.perfBattery} $batteryTempDisplay",
                modifier = Modifier
                    .weight(1f)
                    .testTag("temperature_card")
            )
            ReadoutDivider()
            Readout(
                label = strings.perfNetworkPing,
                icon = Icons.Default.NetworkCheck,
                value = pingDisplay,
                unit = if (stats.pingMs != null) "ms" else null,
                valueColor = pingColor,
                valueSize = readoutSize,
                detail = if (stats.isOnline) stats.networkType else strings.perfOffline,
                detailDotColor = if (stats.isOnline) KyroGreen else MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ping_card")
            )
            ReadoutDivider()
            Readout(
                label = strings.perfRamUsage,
                icon = Icons.Default.Memory,
                value = "${stats.ramUsagePercent}",
                unit = "%",
                valueColor = if (ramColor == KyroCyan) MaterialTheme.colorScheme.onSurface else ramColor,
                valueSize = readoutSize,
                detail = "${stats.usedRamMb} / ${stats.totalRamMb} MB",
                modifier = Modifier
                    .weight(1f)
                    .testTag("ram_card")
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

        // Memory bar and secondary details
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            LinearProgressIndicator(
                progress = { ramFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = ramColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${strings.perfAvailableRamPrefix} ${stats.availRamMb} ${strings.perfAvailableRamSuffix}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = "${strings.perfHealth}: ${stats.batteryHealth} · ${stats.batteryLevel}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (stats.isOnline) {
                        Text(
                            text = stats.pingHost,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onOpenNetworkOptimizer,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("open_network_optimizer_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Open Network Optimizer",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.perfOptimizeRepair,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun Readout(
    label: String,
    icon: ImageVector,
    value: String,
    unit: String?,
    valueColor: Color,
    valueSize: androidx.compose.ui.unit.TextUnit,
    detail: String,
    modifier: Modifier = Modifier,
    detailDotColor: Color? = null
) {
    Column(
        modifier = modifier.padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = valueSize, lineHeight = valueSize),
                color = valueColor,
                maxLines = 1
            )
            if (unit != null) {
                Text(
                    text = unit,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (detailDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(detailDotColor)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReadoutDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    )
}
