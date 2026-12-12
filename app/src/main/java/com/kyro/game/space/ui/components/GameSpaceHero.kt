package com.kyro.game.space.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.data.energy.NoxEnergyManager
import com.kyro.game.space.ui.screens.ConsoleStrings
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroGreen
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.KyroPrimary
import com.kyro.game.space.ui.theme.KyroViolet
import com.kyro.game.space.ui.theme.NoxDisplayFamily

/**
 * Home hero: the door into the Game Space console, with energy, game count and session state.
 * A faint scan line drifts across the plate while animations are on.
 */
@Composable
fun EnterGameSpaceHero(
    cs: ConsoleStrings,
    gameCount: Int,
    unlocked: Boolean,
    statusText: String,
    onEnter: () -> Unit,
    onAddGames: () -> Unit,
    modifier: Modifier = Modifier
) {
    val energy by NoxEnergyManager.energyState
    val motion = rememberMotionEnabled()
    val scan = if (motion) {
        rememberInfiniteTransition(label = "hero_scan").animateFloat(
            initialValue = -0.2f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing)),
            label = "hero_scan_x"
        )
    } else {
        null
    }

    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .testTag("enter_game_space_card")
            .clip(ChamferShape(cut = 22.dp, radius = 24.dp))
            .drawWithContent {
                drawContent()
                val p = scan?.value ?: return@drawWithContent
                val x = size.width * p
                drawLine(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.07f), Color.Transparent)),
                    Offset(x, 0f),
                    Offset(x - size.height * 0.35f, size.height),
                    strokeWidth = 26.dp.toPx()
                )
            },
        corner = 24.dp,
        cut = 22.dp,
        rim = listOf(KyroViolet.copy(alpha = 0.8f), Color.White.copy(alpha = 0.06f), KyroPrimary.copy(alpha = 0.7f)),
        brackets = Color.White.copy(alpha = 0.22f),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 18.dp),
        onClick = onEnter
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    cs.enterHint,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    cs.enterGameSpace,
                    color = Color.White,
                    fontFamily = NoxDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 25.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (unlocked) KyroGreen else KyroPrimary)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        statusText,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            val plate = ChamferShape(cut = 14.dp, radius = 18.dp)
            Box(
                Modifier
                    .size(64.dp)
                    .noxGlow(if (unlocked) KyroPrimary else Color.White, 18.dp, if (unlocked) 0.5f else 0f)
                    .clip(plate)
                    .background(
                        if (unlocked) Brush.linearGradient(listOf(KyroPrimary, KyroViolet))
                        else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f)))
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.18f), plate),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (unlocked) Icons.Default.PlayArrow else Icons.Default.Lock,
                    contentDescription = cs.enterGameSpace,
                    tint = Color.White.copy(alpha = if (unlocked) 1f else 0.75f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HeroTile(cs.energy, "${animatedInt(energy.coerceAtLeast(0))}/${NoxEnergyManager.MAX_ENERGY}", KyroOrange, Modifier.weight(1f))
            HeroTile(
                cs.games,
                "${animatedInt(gameCount)}",
                KyroCyan,
                Modifier.weight(1f),
                plus = true,
                onClick = onAddGames
            )
            HeroTile(
                cs.session,
                if (unlocked) cs.sessionReady else cs.sessionLocked,
                if (unlocked) KyroGreen else Color.White.copy(alpha = 0.5f),
                Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(14.dp))
        HudProgressBar(
            progress = if (unlocked) 1f else 0.12f,
            height = 4.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HeroTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier,
    plus: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Box(modifier) {
        HudMetricTile(label = label, value = value, valueColor = color, modifier = Modifier.fillMaxWidth(), onClick = onClick)
        if (plus) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, null, tint = color, modifier = Modifier.size(12.dp))
            }
        }
    }
}
