package com.kyro.game.space.ui.components

import com.kyro.game.space.ui.theme.KyroViolet
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.data.model.ConnectionOverview
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.appStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PermissionRequiredBanner(
    overview: ConnectionOverview,
    onConnectShizuku: () -> Unit,
    onPairAdb: () -> Unit,
    onRequestRoot: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (overview.isAnyPermissionActive) return
    val strings = appStrings()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("permission_required_banner"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HudSectionTitle(text = strings.bannerFeaturesLocked, accent = KyroOrange) {
            HudBadge(text = strings.bannerOnePermRequired, color = KyroOrange)
        }
        Text(
            text = strings.bannerUnlockDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 13.dp, bottom = 2.dp)
        )
        CorePermissionRow(
            title = strings.engineShizukuBadge,
            subtitle = strings.engineShizukuName,
            icon = Icons.Default.Bolt,
            tint = KyroCyan,
            action = strings.bannerOpenShizuku,
            onClick = onConnectShizuku
        )
        CorePermissionRow(
            title = strings.engineAdbBadge,
            subtitle = strings.engineAdbName,
            icon = Icons.Default.Memory,
            tint = KyroViolet,
            action = strings.bannerWirelessAdb,
            onClick = onPairAdb
        )
        CorePermissionRow(
            title = strings.engineRootBadge,
            subtitle = strings.engineRootName,
            icon = Icons.Default.Security,
            tint = KyroOrange,
            action = strings.bannerGrantRoot,
            onClick = onRequestRoot
        )
    }
}

@Composable
private fun CorePermissionRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    action: String,
    onClick: () -> Unit
) {
    GlassPanel(
        corner = 20.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(tint.copy(alpha = 0.14f))
                    .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 1.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            GlowButton(
                text = action,
                onClick = onClick,
                height = 38.dp,
                fontSize = 11.sp
            )
        }
    }
}
