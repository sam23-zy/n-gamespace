package com.kyro.game.space.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.data.model.GameItem
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroPrimary
import com.kyro.game.space.ui.theme.NoxDisplayFamily
import com.kyro.game.space.ui.theme.appStrings
import com.kyro.game.space.util.AppIconCache

// Pre-allocated static brushes & shapes to avoid per-frame allocations while scrolling
private val FeaturedShape = RoundedCornerShape(26.dp)
private val CardShape = RoundedCornerShape(22.dp)
private val IconShape = RoundedCornerShape(14.dp)

/** Deep red "arena" fill behind game artwork. */
private val ArenaBrush = Brush.linearGradient(listOf(Color(0xFF3B1019), Color(0xFF1A0B12), Color(0xFF0E0A10)))

/** Darkens the artwork towards the bottom so the title and buttons stay readable. */
private val ArtworkScrim = Brush.verticalGradient(
    0.0f to Color(0x330B0E13),
    0.55f to Color(0x990B0E13),
    1.0f to Color(0xF20B0E13)
)

private val RimBrush = Brush.linearGradient(listOf(Color(0x40FFFFFF), Color(0x0DFFFFFF), Color(0x26FFFFFF)))

/**
 * A game in the library. The [featured] card (the first game on Home) is a large arena
 * card with a glowing PLAY button; the rest use the compact layout. Both offer the same
 * actions: play, tune and remove.
 */
@Composable
fun GameCard(
    game: GameItem,
    onPlayClick: () -> Unit,
    onCustomizeClick: () -> Unit = {},
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
    featured: Boolean = false
) {
    val context = LocalContext.current

    // Non-blocking instant cache lookup + background IO load if not yet in cache
    var appIconImage by remember(game.packageName) {
        mutableStateOf(AppIconCache.getCachedImageBitmap(game.packageName))
    }
    LaunchedEffect(game.packageName) {
        if (appIconImage == null) {
            appIconImage = AppIconCache.getOrLoadImageBitmap(context, game.packageName)
        }
    }

    if (featured) {
        FeaturedGameCard(game, appIconImage, onPlayClick, onCustomizeClick, onRemoveClick, modifier)
    } else {
        CompactGameCard(game, appIconImage, onPlayClick, onCustomizeClick, onRemoveClick, modifier)
    }
}

@Composable
private fun FeaturedGameCard(
    game: GameItem,
    icon: ImageBitmap?,
    onPlayClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier
) {
    val strings = appStrings()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 220.dp)
            .noxGlow(KyroPrimary, 26.dp, 0.35f)
            .clip(FeaturedShape)
            .background(ArenaBrush)
            .border(1.dp, RimBrush, FeaturedShape)
            .testTag("game_card_${game.packageName}")
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.42f,
                filterQuality = FilterQuality.Low,
                modifier = Modifier.matchParentSize()
            )
        }
        Box(
            Modifier
                .matchParentSize()
                .background(ArtworkScrim)
        )

        RemoveButton(onRemoveClick, Modifier.align(Alignment.TopEnd).padding(6.dp))

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            HudBadge(
                text = game.customConfig.mode.label,
                color = KyroCyan
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                GameIcon(icon, game.appName, 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.appName,
                        color = Color.White,
                        fontFamily = NoxDisplayFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        lineHeight = 27.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    PlaytimeLine(game)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${strings.cardLastPrefix} ${game.formattedLastPlayed} · ${game.formattedConfigSummary.replace(" • ", " · ")}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassButton(
                    text = strings.btnTune,
                    onClick = onCustomizeClick,
                    icon = Icons.Default.Tune,
                    height = 48.dp,
                    modifier = Modifier.testTag("customize_button_${game.packageName}")
                )
                GlowButton(
                    text = strings.btnPlay,
                    onClick = onPlayClick,
                    icon = Icons.Default.PlayArrow,
                    height = 48.dp,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("play_button_${game.packageName}")
                )
            }
        }
    }
}

@Composable
private fun CompactGameCard(
    game: GameItem,
    icon: ImageBitmap?,
    onPlayClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier
) {
    val strings = appStrings()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(ArenaBrush)
            .border(1.dp, RimBrush, CardShape)
            .testTag("game_card_${game.packageName}")
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.18f,
                filterQuality = FilterQuality.Low,
                modifier = Modifier
                    .matchParentSize()
                    .padding(start = 140.dp)
            )
        }
        Column(modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GameIcon(icon, game.appName, 48.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.appName,
                        color = Color.White,
                        fontFamily = NoxDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = game.formattedConfigSummary.replace(" • ", " · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = KyroCyan.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                RemoveButton(onRemoveClick)
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlaytimeLine(game)
                Text(
                    text = "  ·  ${strings.cardLastPrefix} ${game.formattedLastPlayed}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.55f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassButton(
                    text = strings.btnTune,
                    onClick = onCustomizeClick,
                    icon = Icons.Default.Tune,
                    height = 42.dp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("customize_button_${game.packageName}")
                )
                Spacer(Modifier.width(10.dp))
                GlowButton(
                    text = strings.btnPlay,
                    onClick = onPlayClick,
                    icon = Icons.Default.PlayArrow,
                    height = 42.dp,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("play_button_${game.packageName}")
                )
            }
        }
    }
}

@Composable
private fun PlaytimeLine(game: GameItem) {
    val strings = appStrings()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Timer,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "${strings.cardTotalPrefix} ${game.formattedPlaytime}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GameIcon(icon: ImageBitmap?, name: String, size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(IconShape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), IconShape),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = name,
                filterQuality = FilterQuality.Medium,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.VideogameAsset,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(size / 2)
            )
        }
    }
}

@Composable
private fun RemoveButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Remove from Home",
                tint = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
