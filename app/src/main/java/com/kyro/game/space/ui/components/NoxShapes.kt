package com.kyro.game.space.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.ui.theme.KyroPrimary
import kotlin.math.roundToInt

/*
 * Angular pieces that break up the all-rounded look: chamfered (cut-corner) shapes, HUD corner
 * brackets and diagonal stripes, plus the small motion helpers used across the app.
 */

/**
 * A rectangle with straight 45° cuts on the chosen corners and a small radius on the others,
 * like a HUD plate. By default the top-start and bottom-end corners are cut.
 */
class ChamferShape(
    private val cut: Dp,
    private val topStart: Boolean = true,
    private val topEnd: Boolean = false,
    private val bottomEnd: Boolean = true,
    private val bottomStart: Boolean = false,
    private val radius: Dp = 6.dp
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val ltr = layoutDirection == LayoutDirection.Ltr
        val tl = if (ltr) topStart else topEnd
        val tr = if (ltr) topEnd else topStart
        val br = if (ltr) bottomEnd else bottomStart
        val bl = if (ltr) bottomStart else bottomEnd
        val c = with(density) { cut.toPx() }.coerceAtMost(minOf(size.width, size.height) / 2f)
        val r = with(density) { radius.toPx() }.coerceAtMost(minOf(size.width, size.height) / 2f)
        val w = size.width
        val h = size.height
        val path = Path().apply {
            // top-left
            if (tl) moveTo(0f, c) else moveTo(0f, r)
            if (tl) lineTo(c, 0f) else quadraticTo(0f, 0f, r, 0f)
            // top-right
            if (tr) { lineTo(w - c, 0f); lineTo(w, c) } else { lineTo(w - r, 0f); quadraticTo(w, 0f, w, r) }
            // bottom-right
            if (br) { lineTo(w, h - c); lineTo(w - c, h) } else { lineTo(w, h - r); quadraticTo(w, h, w - r, h) }
            // bottom-left
            if (bl) { lineTo(c, h); lineTo(0f, h - c) } else { lineTo(r, h); quadraticTo(0f, h, 0f, h - r) }
            close()
        }
        return Outline.Generic(path)
    }
}

/** A parallelogram leaning to the right; used for the sliding segment indicator. */
class SkewShape(private val skew: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val s = with(density) { skew.toPx() }.coerceAtMost(size.width / 4f)
        val path = Path().apply {
            moveTo(s, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - s, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Draws L-shaped HUD brackets on the four corners, over the content. */
fun Modifier.hudBrackets(
    color: Color,
    length: Dp = 12.dp,
    stroke: Dp = 1.5.dp,
    inset: Dp = 4.dp
): Modifier = drawWithContent {
    drawContent()
    val l = length.toPx()
    val sw = stroke.toPx()
    val i = inset.toPx()
    val w = size.width
    val h = size.height
    fun seg(a: Offset, b: Offset) = drawLine(color, a, b, sw, cap = StrokeCap.Square)
    seg(Offset(i, i), Offset(i + l, i)); seg(Offset(i, i), Offset(i, i + l))
    seg(Offset(w - i, i), Offset(w - i - l, i)); seg(Offset(w - i, i), Offset(w - i, i + l))
    seg(Offset(i, h - i), Offset(i + l, h - i)); seg(Offset(i, h - i), Offset(i, h - i - l))
    seg(Offset(w - i, h - i), Offset(w - i - l, h - i)); seg(Offset(w - i, h - i), Offset(w - i, h - i - l))
}

/** Faint diagonal stripes behind the content, a quiet "tech plate" texture. */
fun Modifier.diagonalStripes(color: Color, spacing: Dp = 10.dp, width: Dp = 1.dp): Modifier = drawWithContent {
    val s = spacing.toPx()
    val sw = width.toPx()
    var x = -size.height
    while (x < size.width) {
        drawLine(color, Offset(x, size.height), Offset(x + size.height, 0f), sw)
        x += s
    }
    drawContent()
}

/**
 * Entrance animation: fades the element in and slides it up a little, staggered by [index].
 * Runs once per composition; skipped when system animations are off.
 */
fun Modifier.appear(index: Int = 0): Modifier = composed {
    val motion = rememberMotionEnabled()
    if (!motion) return@composed this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 420, delayMillis = (index * 55).coerceAtMost(440), easing = FastOutSlowInEasing))
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 18.dp.toPx()
    }
}

/** Shrinks the element slightly while it is pressed. */
fun Modifier.pressScale(source: MutableInteractionSource, pressed: Float = 0.97f): Modifier = composed {
    val isPressed by source.collectIsPressedAsState()
    val s by animateFloatAsState(if (isPressed) pressed else 1f, spring(stiffness = 700f), label = "press_scale")
    graphicsLayer { scaleX = s; scaleY = s }
}

/** Integer that counts up/down to its new value. */
@Composable
fun animatedInt(target: Int): Int {
    val motion = rememberMotionEnabled()
    if (!motion) return target
    val v by animateIntAsState(target, tween(650, easing = FastOutSlowInEasing), label = "count")
    return v
}

/**
 * Segmented control with a slanted indicator that slides to the selected option.
 * [tagPrefix] gives each option the test tag "<prefix>_<index>".
 */
@Composable
fun <T> NoxSegmented(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    accent: Color = KyroPrimary,
    enabled: (T) -> Boolean = { true },
    height: Dp = 42.dp,
    tagPrefix: String? = null,
    fontSize: androidx.compose.ui.unit.TextUnit = 13.sp
) {
    val shape = ChamferShape(cut = 10.dp, radius = 8.dp)
    BoxWithConstraints(
        modifier
            .height(height)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .padding(4.dp)
    ) {
        val count = options.size.coerceAtLeast(1)
        val segW = maxWidth / count
        val index = options.indexOf(selected).coerceAtLeast(0)
        val motion = rememberMotionEnabled()
        val target = segW * index
        val offsetX by animateDpAsState(
            target,
            if (motion) spring(dampingRatio = 0.75f, stiffness = 420f) else tween(0),
            label = "seg_indicator"
        )
        Box(
            Modifier
                .offset(x = offsetX)
                .width(segW)
                .fillMaxHeight()
                .clip(SkewShape(8.dp))
                .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.85f), accent)))
        )
        Row(Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { i, opt ->
                val on = i == index
                val ok = enabled(opt)
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(if (tagPrefix != null) Modifier.testTag("${tagPrefix}_$i") else Modifier)
                        .selectable(selected = on, enabled = ok, role = Role.Tab, onClick = { onSelect(opt) }),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label(opt),
                        color = when {
                            on -> Color.White
                            ok -> Color.White.copy(alpha = 0.78f)
                            else -> Color.White.copy(alpha = 0.28f)
                        },
                        fontWeight = if (on) FontWeight.ExtraBold else FontWeight.SemiBold,
                        fontSize = fontSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Track of dots with a filled segment and a bright thumb bar; tap or drag to pick one of [steps]
 * values between [min] and [max].
 */
@Composable
fun DottedSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    min: Float,
    max: Float,
    steps: Int,
    modifier: Modifier = Modifier,
    accent: Color = KyroPrimary,
    enabled: Boolean = true
) {
    val stepCount = steps.coerceAtLeast(2)
    fun snap(fraction: Float): Float {
        val i = (fraction.coerceIn(0f, 1f) * (stepCount - 1)).roundToInt()
        return min + (max - min) * i / (stepCount - 1)
    }
    val fraction = ((value - min) / (max - min)).coerceIn(0f, 1f)
    val motion = rememberMotionEnabled()
    val shown by animateFloatAsState(fraction, if (motion) spring(stiffness = 500f) else tween(0), label = "dot_slider")
    Canvas(
        modifier
            .height(34.dp)
            .fillMaxWidth()
            .pointerInput(enabled, min, max, stepCount) {
                if (!enabled) return@pointerInput
                detectTapGestures { onValueChange(snap(it.x / size.width)) }
            }
            .pointerInput(enabled, min, max, stepCount) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures { change, _ -> onValueChange(snap(change.position.x / size.width)) }
            }
    ) {
        val trackH = 14.dp.toPx()
        val y = size.height / 2
        val pad = trackH / 2
        val usable = size.width - 2 * pad
        drawRoundRect(
            Color.White.copy(alpha = 0.07f),
            Offset(0f, y - trackH / 2),
            Size(size.width, trackH),
            androidx.compose.ui.geometry.CornerRadius(trackH / 2)
        )
        val fillEnd = pad + usable * shown
        drawRoundRect(
            Brush.horizontalGradient(listOf(accent.copy(alpha = if (enabled) 0.55f else 0.2f), accent.copy(alpha = if (enabled) 0.95f else 0.3f)), startX = 0f, endX = fillEnd.coerceAtLeast(1f)),
            Offset(0f, y - trackH / 2),
            Size(fillEnd + pad, trackH),
            androidx.compose.ui.geometry.CornerRadius(trackH / 2)
        )
        for (i in 0 until stepCount) {
            val x = pad + usable * i / (stepCount - 1)
            val on = x <= fillEnd + 0.5f
            drawCircle(
                if (on) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.22f),
                radius = 2.2f.dp.toPx(),
                center = Offset(x, y)
            )
        }
        val barW = 4.dp.toPx()
        drawRoundRect(
            Color.White.copy(alpha = if (enabled) 1f else 0.4f),
            Offset(fillEnd - barW / 2, 0f),
            Size(barW, size.height),
            androidx.compose.ui.geometry.CornerRadius(barW / 2)
        )
    }
}

/** Rolling line chart of up to [capacity] samples with a soft gradient fill. */
@Composable
fun NoxLineChart(
    values: List<Float>,
    max: Float,
    modifier: Modifier = Modifier,
    color: Color = KyroPrimary,
    capacity: Int = 60
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val grid = Color.White.copy(alpha = 0.05f)
        for (i in 1..3) drawLine(grid, Offset(0f, h * i / 4), Offset(w, h * i / 4))
        if (values.size < 2) return@Canvas
        val step = w / (capacity - 1)
        val start = capacity - values.size
        val line = Path()
        values.forEachIndexed { i, v ->
            val x = (start + i) * step
            val y = h - (v / max).coerceIn(0f, 1f) * h * 0.92f
            if (i == 0) line.moveTo(x, y) else line.lineTo(x, y)
        }
        val fill = Path().apply {
            addPath(line)
            lineTo(w, h)
            lineTo(start * step, h)
            close()
        }
        drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.3f), Color.Transparent)))
        drawPath(line, color, style = Stroke(2.2f.dp.toPx()))
        val lastY = h - (values.last() / max).coerceIn(0f, 1f) * h * 0.92f
        drawCircle(color.copy(alpha = 0.25f), 8.dp.toPx(), Offset(w, lastY))
        drawCircle(color, 3.5f.dp.toPx(), Offset(w, lastY))
    }
}

/** Small selectable tile with the HUD bracket corners; used for metric pickers. */
@Composable
fun HudMetricTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val shape = ChamferShape(cut = 10.dp, radius = 10.dp)
    val source = remember { MutableInteractionSource() }
    val bg by androidx.compose.animation.animateColorAsState(
        if (selected) valueColor.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f), label = "tile_bg"
    )
    Box(
        modifier
            .pressScale(source)
            .clip(shape)
            .background(bg)
            .border(1.dp, if (selected) valueColor.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.09f), shape)
            .then(if (selected) Modifier.hudBrackets(valueColor.copy(alpha = 0.9f), length = 8.dp, inset = 3.dp) else Modifier)
            .then(if (onClick != null) Modifier.clickable(interactionSource = source, indication = null, onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        androidx.compose.foundation.layout.Column {
            Text(
                label.uppercase(),
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 9.5.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                value,
                color = valueColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
