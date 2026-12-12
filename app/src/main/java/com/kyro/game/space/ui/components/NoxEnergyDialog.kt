package com.kyro.game.space.ui.components

import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.kyro.game.space.ui.theme.NoxDisplayFamily

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesomeMosaic
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.kyro.game.space.ads.AdMobManager
import com.kyro.game.space.data.energy.NoxEnergyManager
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroGreen
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.appStrings
import com.kyro.game.space.ui.theme.rememberResponsiveMetrics
import kotlinx.coroutines.delay

/**
 * Clickable Energy Badge for TopAppBar.
 */
@Composable
fun NoxEnergyBadge(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val energy by NoxEnergyManager.energyState
    val isTampered by NoxEnergyManager.isTampered
    val penalty = isTampered || energy < 0

    val badgeColor = when {
        penalty -> Color(0xFFF0656A)
        energy < 20 -> Color(0xFFFF6B6B)
        else -> KyroOrange
    }
    val shape = androidx.compose.foundation.shape.CircleShape

    Row(
        modifier = modifier
            .clip(shape)
            .background(badgeColor.copy(alpha = 0.10f))
            .border(1.dp, badgeColor.copy(alpha = 0.5f), shape)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 5.dp, top = 5.dp, bottom = 5.dp)
            .testTag("nox_energy_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (penalty) Icons.Default.Warning else Icons.Default.Bolt,
            contentDescription = "Energy",
            tint = badgeColor,
            modifier = Modifier.size(16.dp)
        )
        if (penalty) {
            Text(
                text = "PENALTY $energy",
                fontFamily = NoxDisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = badgeColor,
                maxLines = 1
            )
        } else {
            Text(
                text = "$energy",
                fontFamily = NoxDisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = "/ ${NoxEnergyManager.MAX_ENERGY}",
                fontFamily = NoxDisplayFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .padding(start = 2.dp)
                .size(22.dp)
                .clip(shape)
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = Color(0xFF1A1208),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

/**
 * Polished Cyberpunk Energy Top Up & Status Dialog.
 */
@Composable
fun NoxEnergyTopUpDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = appStrings()
    val responsive = rememberResponsiveMetrics()
    val energy by NoxEnergyManager.energyState
    val isTampered by NoxEnergyManager.isTampered

    var isWaitingFallback by remember { mutableStateOf(false) }
    var fallbackSecondsLeft by remember { mutableIntStateOf(20) }

    LaunchedEffect(isWaitingFallback) {
        if (isWaitingFallback) {
            fallbackSecondsLeft = 20
            while (fallbackSecondsLeft > 0) {
                delay(1000L)
                fallbackSecondsLeft--
            }
            val updated = NoxEnergyManager.addEnergyFromAd(context)
            Toast.makeText(context, "${strings.toastEnergyAddedPrefix} $updated⚡", Toast.LENGTH_SHORT).show()
            isWaitingFallback = false
            onDismiss()
        }
    }

    val progressFraction = (energy.coerceAtLeast(0).toFloat() / NoxEnergyManager.MAX_ENERGY.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "energy_anim_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_halo")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    AlertDialog(
        onDismissRequest = {
            if (!isWaitingFallback) {
                onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.94f)
            .widthIn(max = responsive.dialogMaxWidth),
        containerColor = Color(0xFF0F1318),
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = (if (isTampered || energy < 0) Color(0xFFF0656A) else KyroCyan).copy(alpha = 0.18f),
                    border = BorderStroke(
                        1.5.dp,
                        (if (isTampered || energy < 0) Color(0xFFF0656A) else KyroCyan).copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .scale(if (!isTampered) pulseScale else 1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isTampered || energy < 0) Icons.Default.Warning else Icons.Default.Bolt,
                            contentDescription = null,
                            tint = if (isTampered || energy < 0) Color(0xFFF0656A) else KyroCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isTampered || energy < 0) strings.energyTamperTitle else strings.energyVaultTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (isTampered || energy < 0) strings.energyTamperAlertTitle else strings.energyVaultSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF98A2AF),
                        fontSize = 11.sp
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = responsive.dialogMaxHeight * 0.68f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isTampered || energy < 0) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x2BF0656A),
                        border = BorderStroke(1.dp, Color(0xFFF0656A))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = Color(0xFFF0656A),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.energyTamperAlertTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF0656A)
                                )
                            }
                            Text(
                                text = strings.energyTamperDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDCE1E8),
                                lineHeight = 16.sp
                            )
                        }
                    }
                } else {
                    // Futuristic Energy Gauge Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF181D26),
                        border = BorderStroke(1.dp, KyroCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = strings.energyCurrentLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF98A2AF),
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "$energy",
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = NoxDisplayFamily,
                                            color = KyroCyan
                                        )
                                        Text(
                                            text = " / ${NoxEnergyManager.MAX_ENERGY} ⚡",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = NoxDisplayFamily,
                                            color = Color(0xFF6B7584)
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = KyroGreen.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, KyroGreen.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = strings.energyOnAdBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = KyroGreen,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // High-tech battery bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF20262F))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedProgress)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(KyroCyan, Color(0xFF3CCB8E))
                                            )
                                        )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = strings.energyEmptyLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = Color(0xFF6B7584)
                                )
                                Text(
                                    text = "${strings.energyInitialLabel}: ${NoxEnergyManager.INITIAL_ENERGY}⚡",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = Color(0xFF98A2AF)
                                )
                                Text(
                                    text = "${strings.energyMaxLabel}: ${NoxEnergyManager.MAX_ENERGY}⚡",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = KyroGreen
                                )
                            }
                        }
                    }

                    // Cyber Cost Breakdown Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF181D26),
                        border = BorderStroke(1.dp, Color(0xFF20262F)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.energyFeatureCostsHeader,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = Color(0xFF98A2AF),
                            )

                            // 1. Lightweight Texture Tuner
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesomeMosaic,
                                        contentDescription = null,
                                        tint = Color(0xFF6BB8E8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = strings.toolTextureTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = strings.energyCostTextureSub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF98A2AF),
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF6BB8E8).copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "20 / 40⚡",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = NoxDisplayFamily,
                                        color = Color(0xFF6BB8E8),
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = Color(0xFF20262F))

                            // 2. Resolution Changer
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AspectRatio,
                                        contentDescription = null,
                                        tint = KyroCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = strings.toolResolutionTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = strings.energyCostResolutionSub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF98A2AF),
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = KyroCyan.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "15⚡",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = NoxDisplayFamily,
                                        color = KyroCyan,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = Color(0xFF20262F))

                            // 3. Game Tune
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = null,
                                        tint = KyroOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = strings.energyCostGameTuneTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = strings.energyCostGameTuneSub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF98A2AF),
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = KyroOrange.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "10⚡",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = NoxDisplayFamily,
                                        color = KyroOrange,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = Color(0xFF20262F))

                            // 4. AOT Game DEX Compiler
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = KyroGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = strings.toolAotTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = strings.energyCostAotSub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF98A2AF),
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = KyroGreen.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "15⚡",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = NoxDisplayFamily,
                                        color = KyroGreen,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (isWaitingFallback) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = KyroOrange.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, KyroOrange.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.formatAdFallbackWaitMessage(fallbackSecondsLeft),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = KyroOrange
                                )
                                LinearProgressIndicator(
                                    progress = { (20 - fallbackSecondsLeft) / 20f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = KyroOrange,
                                    trackColor = Color(0xFF20262F)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!isTampered && energy >= 0) {
                Button(
                    onClick = {
                        if (isWaitingFallback) return@Button
                        val activity = context as? Activity
                        if (activity != null) {
                            AdMobManager.showRewardedAd(
                                activity = activity,
                                onReward = {
                                    val updated = NoxEnergyManager.addEnergyFromAd(context)
                                    Toast.makeText(context, "${strings.toastEnergyAddedPrefix} $updated⚡", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                },
                                onAdUnavailable = {
                                    isWaitingFallback = true
                                }
                            )
                        } else {
                            isWaitingFallback = true
                        }
                    },
                    enabled = !isWaitingFallback,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KyroCyan,
                        contentColor = Color(0xFF0F1D2A),
                        disabledContainerColor = KyroOrange.copy(alpha = 0.25f),
                        disabledContentColor = KyroOrange
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("watch_ad_energy_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isWaitingFallback) strings.formatWaitButtonLabel(fallbackSecondsLeft) else strings.energyWatchAdBtn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    isWaitingFallback = false
                    onDismiss()
                }
            ) {
                Text(
                    text = strings.btnClose,
                    color = Color(0xFF98A2AF),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

/**
 * Polished Cyberpunk Insufficient Energy Dialog with 1-click Watch Ad action.
 */
@Composable
fun NoxInsufficientEnergyDialog(
    featureName: String,
    requiredCost: Int,
    onDismiss: () -> Unit,
    onEnergyGranted: () -> Unit
) {
    val context = LocalContext.current
    val strings = appStrings()
    val responsive = rememberResponsiveMetrics()
    val energy by NoxEnergyManager.energyState
    val isTampered by NoxEnergyManager.isTampered

    var isWaitingFallback by remember { mutableStateOf(false) }
    var fallbackSecondsLeft by remember { mutableIntStateOf(20) }

    LaunchedEffect(isWaitingFallback) {
        if (isWaitingFallback) {
            fallbackSecondsLeft = 20
            while (fallbackSecondsLeft > 0) {
                delay(1000L)
                fallbackSecondsLeft--
            }
            val updated = NoxEnergyManager.addEnergyFromAd(context)
            Toast.makeText(context, "${strings.toastEnergyAddedPrefix} $updated⚡", Toast.LENGTH_SHORT).show()
            isWaitingFallback = false
            if (updated >= requiredCost) {
                onEnergyGranted()
            }
            onDismiss()
        }
    }

    val deficit = (requiredCost - energy).coerceAtLeast(0)

    AlertDialog(
        onDismissRequest = {
            if (!isWaitingFallback) {
                onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.94f)
            .widthIn(max = responsive.dialogMaxWidth),
        containerColor = Color(0xFF0F1318),
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = KyroOrange.copy(alpha = 0.18f),
                    border = BorderStroke(1.5.dp, KyroOrange.copy(alpha = 0.6f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = KyroOrange,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.energyInsufficientTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = strings.energyQuickRechargeSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = KyroOrange,
                        fontSize = 11.sp
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = responsive.dialogMaxHeight * 0.68f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isTampered || energy < 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0x2BF0656A),
                        border = BorderStroke(1.dp, Color(0xFFF0656A))
                    ) {
                        Text(
                            text = "⚠️ ${strings.energyTamperShortAlert}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFDCE1E8),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    // Deficit breakdown card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF181D26),
                        border = BorderStroke(1.dp, KyroOrange.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${strings.energyApplyingPrefix} $featureName",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.energyRequiredLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF98A2AF)
                                )
                                Text(
                                    text = "$requiredCost⚡",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = NoxDisplayFamily,
                                    color = Color.White
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${strings.energyCurrentLabel.lowercase().replaceFirstChar { it.uppercase() }}:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF98A2AF)
                                )
                                Text(
                                    text = "$energy⚡",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = NoxDisplayFamily,
                                    color = KyroOrange
                                )
                            }

                            HorizontalDivider(color = Color(0xFF20262F))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.energyShortfallLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF98A2AF)
                                )
                                Text(
                                    text = "-$deficit⚡",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = NoxDisplayFamily,
                                    color = Color(0xFFFF6B6B)
                                )
                            }
                        }
                    }

                    // Boost Promo Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isWaitingFallback) KyroOrange.copy(alpha = 0.14f) else KyroCyan.copy(alpha = 0.12f),
                        border = BorderStroke(
                            1.dp,
                            if (isWaitingFallback) KyroOrange.copy(alpha = 0.5f) else KyroCyan.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isWaitingFallback) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.formatAdFallbackWaitMessage(fallbackSecondsLeft),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = KyroOrange
                                )
                                LinearProgressIndicator(
                                    progress = { (20 - fallbackSecondsLeft) / 20f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = KyroOrange,
                                    trackColor = Color(0xFF20262F)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = KyroCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = strings.energyPromoDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFDCE1E8),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!isTampered && energy >= 0) {
                Button(
                    onClick = {
                        if (isWaitingFallback) return@Button
                        val activity = context as? Activity
                        if (activity != null) {
                            AdMobManager.showRewardedAd(
                                activity = activity,
                                onReward = {
                                    val updated = NoxEnergyManager.addEnergyFromAd(context)
                                    Toast.makeText(context, "${strings.toastEnergyAddedPrefix} $updated⚡", Toast.LENGTH_SHORT).show()
                                    if (updated >= requiredCost) {
                                        onEnergyGranted()
                                    }
                                    onDismiss()
                                },
                                onAdUnavailable = {
                                    isWaitingFallback = true
                                }
                            )
                        } else {
                            isWaitingFallback = true
                        }
                    },
                    enabled = !isWaitingFallback,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KyroCyan,
                        contentColor = Color(0xFF0F1D2A),
                        disabledContainerColor = KyroOrange.copy(alpha = 0.25f),
                        disabledContentColor = KyroOrange
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isWaitingFallback) strings.formatWaitButtonLabel(fallbackSecondsLeft) else strings.energyWatchAdBtn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    isWaitingFallback = false
                    onDismiss()
                }
            ) {
                Text(
                    text = strings.btnCancel,
                    color = Color(0xFF98A2AF),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}
