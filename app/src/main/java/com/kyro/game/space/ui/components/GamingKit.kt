package com.kyro.game.space.ui.components

import android.animation.ValueAnimator
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.ui.theme.KyroAccent
import com.kyro.game.space.ui.theme.KyroBackground
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.KyroPrimary
import com.kyro.game.space.ui.theme.KyroRedDeep
import com.kyro.game.space.ui.theme.KyroViolet
import com.kyro.game.space.ui.theme.NoxDisplayFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * NOX gaming kit — the HUD look shared by every screen:
 *  - NoxSpaceBackground: dark graphite space with drifting red / violet glow, a faint grid
 *    and rising sparks.
 *  - GlassPanel: translucent panel with a lit top edge and a gradient rim; `highlight` adds an
 *    accent glow for the most important block on a screen.
 *  - GlowButton: the pill-shaped red call to action with a soft pulsing glow.
 *  - HudSectionTitle, HudBadge, HudStatTile: labels and readouts in the HUD voice.
 */

/** True when the user has not turned animations off in system settings. */
@Composable
fun rememberMotionEnabled(): Boolean = remember { ValueAnimator.areAnimatorsEnabled() }

/** Gradient used for the selected navigation item, hero rims and progress fills. */
val NoxHeroGradient = listOf(KyroViolet, KyroPrimary, KyroOrange)

@Composable
fun NoxSpaceBackground(modifier: Modifier = Modifier) {
    val motion = rememberMotionEnabled()
    // With system animations off nothing is animated, so the background costs a single draw.
    val timeState = if (motion) {
        rememberInfiniteTransition(label = "space_bg").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(30000, easing = LinearEasing)),
            label = "space_t"
        )
    } else {
        null
    }
    val sparks = remember {
        val rnd = java.util.Random(23)
        List(22) { Triple(rnd.nextFloat(), rnd.nextFloat(), 0.4f + rnd.nextFloat()) }
    }

    Canvas(modifier.fillMaxSize()) {
        val t = timeState?.value ?: 0.15f
        val w = size.width
        val h = size.height
        val m = maxOf(w, h)

        drawRect(Brush.verticalGradient(listOf(Color(0xFF120B10), KyroBackground, Color(0xFF080B10))))

        fun orb(cx: Float, cy: Float, r: Float, c: Color) = drawCircle(
            Brush.radialGradient(listOf(c, Color.Transparent), center = Offset(cx, cy), radius = r),
            radius = r,
            center = Offset(cx, cy)
        )
        val a = (2 * PI * t).toFloat()
        orb(w * (0.16f + 0.10f * sin(a)), h * (0.18f + 0.08f * cos(a)), m * 0.50f, KyroPrimary.copy(alpha = 0.12f))
        orb(w * (0.86f + 0.07f * cos(a * 2)), h * (0.80f + 0.06f * sin(a)), m * 0.44f, KyroViolet.copy(alpha = 0.10f))
        orb(w * (0.62f + 0.18f * sin(a + 2f)), h * (0.42f + 0.16f * cos(a * 1.5f)), m * 0.24f, KyroCyan.copy(alpha = 0.06f))

        // Faint drifting grid
        val step = 44.dp.toPx()
        val gridColor = Color.White.copy(alpha = 0.025f)
        var x = (t * step * 4) % step
        while (x < w) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, h)); x += step
        }
        var y = (t * step * 4) % step
        while (y < h) {
            drawLine(gridColor, Offset(0f, y), Offset(w, y)); y += step
        }

        // Rising sparks
        sparks.forEachIndexed { i, (sx, sy, speed) ->
            val p = (sy + t * 3f * speed) % 1f
            val px = w * sx + sin((p * 8 + sx * 10).toDouble()).toFloat() * 10.dp.toPx()
            val py = h * (1.05f - p * 1.1f)
            val c = when (i % 3) {
                0 -> KyroCyan
                1 -> KyroAccent
                else -> KyroViolet
            }
            drawCircle(
                c.copy(alpha = 0.32f * sin(p * PI).toFloat()),
                radius = (1.1f + speed * 1.3f).dp.toPx(),
                center = Offset(px, py)
            )
        }

        // Vignette
        drawRect(
            Brush.radialGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)),
                center = Offset(w / 2, h / 2),
                radius = m * 0.8f
            )
        )
    }
}

/** Soft outer glow drawn around a rounded rectangle. */
fun Modifier.noxGlow(color: Color, corner: Dp, alpha: Float): Modifier = drawBehind {
    drawNoxGlow(color, corner.toPx(), alpha)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNoxGlow(color: Color, c: Float, alpha: Float) {
    if (alpha <= 0f) return
    for (i in 1..4) {
        val g = i * 2.5f.dp.toPx()
        drawRoundRect(
            color = color.copy(alpha = (alpha * (0.16f - i * 0.034f)).coerceAtLeast(0f)),
            topLeft = Offset(-g, -g),
            size = Size(size.width + 2 * g, size.height + 2 * g),
            cornerRadius = CornerRadius(c + g),
            style = Stroke(2.5f.dp.toPx())
        )
    }
}

/** Frosted translucent panel with a lit top edge. */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    corner: Dp = 22.dp,
    highlight: Boolean = false,
    accent: Color = KyroPrimary,
    rim: List<Color>? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    cut: Dp? = null,
    brackets: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape: androidx.compose.ui.graphics.Shape =
        if (cut != null) ChamferShape(cut = cut, radius = corner) else RoundedCornerShape(corner)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, spring(stiffness = 600f), label = "glass_press")
    val rimBrush = when {
        rim != null -> Brush.linearGradient(rim)
        highlight -> Brush.linearGradient(listOf(accent.copy(alpha = 0.9f), Color.White.copy(alpha = 0.08f), accent.copy(alpha = 0.45f)))
        else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.10f)))
    }
    Column(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .noxGlow(accent, corner, if (highlight) 1f else 0f)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        if (highlight) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f),
                        Color(0xB30E1218),
                        if (highlight) accent.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.03f)
                    )
                )
            )
            .drawWithContent {
                drawContent()
                drawLine(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = if (highlight) 0.42f else 0.26f), Color.Transparent)
                    ),
                    Offset(corner.toPx(), 0.6f),
                    Offset(size.width - corner.toPx(), 0.6f),
                    1.2f
                )
            }
            .border(1.dp, rimBrush, shape)
            .then(if (brackets != null) Modifier.hudBrackets(brackets, length = 14.dp, inset = 6.dp) else Modifier)
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = source, indication = ripple(color = accent), onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content
    )
}

/** Big pill-shaped call to action with a pulsing glow. */
@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    fontSize: TextUnit = 14.sp,
    colors: List<Color> = listOf(KyroRedDeep, KyroPrimary, KyroAccent),
    sub: String? = null
) {
    val motion = rememberMotionEnabled()
    val pulseState = if (motion && enabled) {
        rememberInfiniteTransition(label = "glow_pulse").animateFloat(
            initialValue = 0.35f,
            targetValue = 0.8f,
            animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
            label = "glow_p"
        )
    } else {
        null
    }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val shape = ChamferShape(cut = height * 0.3f, radius = 10.dp)
    Box(
        modifier
            .graphicsLayer {
                val s = if (pressed) 0.97f else 1f
                scaleX = s; scaleY = s
            }
            .height(height)
            .drawBehind {
                val glowAlpha = if (enabled) (pulseState?.value ?: 0.55f) else 0f
                drawNoxGlow(colors[colors.size / 2], 10.dp.toPx(), glowAlpha)
            }
            .clip(shape)
            .background(
                if (enabled) Brush.horizontalGradient(colors)
                else Brush.horizontalGradient(listOf(Color(0xFF1C222B), Color(0xFF252C36)))
            )
            .border(1.dp, Color.White.copy(alpha = if (enabled) 0.28f else 0.08f), shape)
            .clickable(interactionSource = source, indication = ripple(color = Color.White), enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = if (enabled) 1f else 0.4f),
                    modifier = Modifier.size((fontSize.value + 6).dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Column {
                Text(
                    text = text.uppercase(),
                    color = Color.White.copy(alpha = if (enabled) 1f else 0.45f),
                    fontFamily = NoxDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp,
                    fontSize = fontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (sub != null) {
                    Text(
                        text = sub,
                        color = Color.White.copy(alpha = if (enabled) 0.78f else 0.35f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Secondary glass button used next to a GlowButton. */
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true,
    height: Dp = 44.dp
) {
    val shape = ChamferShape(cut = 9.dp, topStart = false, topEnd = true, bottomEnd = false, bottomStart = true, radius = 10.dp)
    Row(
        modifier
            .height(height)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f))))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            color = if (enabled) tint else tint.copy(alpha = 0.4f),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Section heading: accent bar plus a tracked uppercase label. */
@Composable
fun HudSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = KyroPrimary,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(width = 3.dp, height = 16.dp)
                .background(accent, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text.uppercase(),
            color = MaterialTheme.colorScheme.onBackground,
            fontFamily = NoxDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = trailing
        )
    }
}

/** Small outlined tag, e.g. "LAST PLAYED", "NEW", "15⚡". */
@Composable
fun HudBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(7.dp)
    Row(
        modifier
            .clip(shape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.42f), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(11.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text.uppercase(),
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            maxLines = 1
        )
    }
}

/** Compact readout tile: tracked label over a large coloured value. */
@Composable
fun HudStatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    unit: String? = null,
    detail: String? = null,
    active: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val shape = ChamferShape(cut = 10.dp, radius = 14.dp)
    Column(
        modifier
            .clip(shape)
            .background(
                if (active) valueColor.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.045f)
            )
            .border(1.dp, if (active) valueColor.copy(alpha = 0.7f) else valueColor.copy(alpha = 0.22f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            lineHeight = 12.sp,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                color = valueColor,
                fontFamily = NoxDisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                lineHeight = 24.sp,
                maxLines = 1
            )
            if (unit != null) {
                Text(
                    text = unit,
                    color = valueColor.copy(alpha = 0.75f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
                )
            }
        }
        if (detail != null) {
            Spacer(Modifier.height(3.dp))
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

/** Thin progress bar filled with a gradient. */
@Composable
fun HudProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    colors: List<Color> = NoxHeroGradient,
    height: Dp = 6.dp
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(Color.White.copy(alpha = 0.07f))
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxSize()
                .clip(RoundedCornerShape(height / 2))
                .background(Brush.horizontalGradient(colors))
        )
    }
}

/** Border used on outlined, non-glass surfaces that should match the HUD rim. */
val HudRimStroke = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
