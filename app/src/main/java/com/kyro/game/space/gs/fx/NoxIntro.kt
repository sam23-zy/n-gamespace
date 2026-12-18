package com.kyro.game.space.gs.fx

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaDataSource
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.ui.GS
import com.kyro.game.space.gs.ui.Text
import com.kyro.game.space.gs.ui.findActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

/** How the intro leaves: the logo rushes forward and dissolves in a red flash, revealing Game Space. */
private const val EXIT_MS = 720
private val Rush = CubicBezierEasing(0.55f, 0f, 0.2f, 1f)

/**
 * The NOX intro, played over Game Space. [onReveal] is called when Game Space should start to
 * appear (the exit effect has begun) and [onDone] when the intro is gone. Tap to skip.
 * The video is decrypted into memory only, and the window is secure while it plays so it does not
 * show up in screenshots or screen recordings.
 */
@Composable
fun NoxIntro(onReveal: () -> Unit, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val reveal by rememberUpdatedState(onReveal)
    val done by rememberUpdatedState(onDone)
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var started by remember { mutableStateOf(false) }
    var exiting by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    val exit = remember { Animatable(0f) }

    fun release() {
        player?.let { p -> runCatching { p.stop() }; runCatching { p.release() } }
        player = null
    }

    fun finishNow() {
        if (finished) return
        finished = true
        release(); reveal(); done()
    }

    fun leave() {
        if (exiting || finished) return
        exiting = true
        reveal()
        scope.launch {
            launch {
                // Fade the sound out with the picture.
                val p = player
                val start = if (introMuted(ctx)) 0f else 1f
                repeat(8) { i -> runCatching { p?.setVolume(start * (1 - (i + 1) / 8f), start * (1 - (i + 1) / 8f)) }; delay(EXIT_MS / 8L) }
            }
            exit.animateTo(1f, tween(EXIT_MS, easing = Rush))
            finishNow()
        }
    }

    // Secure window while the intro is on screen: no screenshots or screen recordings of it.
    // Also take audio focus so background music ducks while the intro plays, then give it back.
    DisposableEffect(Unit) {
        val w = ctx.findActivity()?.window
        w?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val focus = if (introMuted(ctx)) null else grabFocus(ctx)
        onDispose { w?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE); dropFocus(ctx, focus); release() }
    }
    // Leaving the app during the intro skips it.
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP) finishNow() }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    var bytes by remember { mutableStateOf<ByteArray?>(null) }
    LaunchedEffect(Unit) {
        val b = withContext(Dispatchers.IO) { FxVault.open(ctx, FxVault.INTRO) }
        if (b == null) finishNow() else bytes = b
    }
    // Never get stuck on a black screen: give up if the video has not started, and cap the length.
    LaunchedEffect(Unit) { delay(2500); if (!started) leave() }
    LaunchedEffect(Unit) { delay(9000); leave() }

    var hint by remember { mutableStateOf(false) }
    LaunchedEffect(started) { if (started) { delay(1200); hint = true } }
    val hintAlpha by animateFloatAsState(if (hint && !exiting) .55f else 0f, tween(400), label = "hint")

    Box(
        Modifier.fillMaxSize()
            .clickable(remember { MutableInteractionSource() }, indication = null) { leave() },
    ) {
        // The video: rushes forward and fades out on exit.
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                val p = exit.value
                val s = 1f + .35f * p
                scaleX = s; scaleY = s
                alpha = (1f - p * p).coerceIn(0f, 1f)
            }.background(Color.Black),
        ) {
            val data = bytes
            if (data != null) AndroidView(
                factory = { c ->
                    TextureView(c).apply {
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                                player = startPlayer(c, this@apply, st, data,
                                    onStart = { started = true },
                                    onEnd = { leave() })
                            }
                            override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {
                                player?.let { centerCrop(this@apply, it.videoWidth, it.videoHeight) }
                            }
                            override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean { release(); return true }
                            override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Red flash and a light line bursting out of the logo.
        Canvas(Modifier.fillMaxSize()) {
            val p = exit.value
            if (p <= 0f) return@Canvas
            val flash = sin(PI * (p * 1.4f).coerceAtMost(1f)).toFloat()
            val c = Offset(size.width / 2, size.height / 2)
            drawRect(
                Brush.radialGradient(
                    listOf(Color(0xFFFF2A3D).copy(alpha = .55f * flash), Color(0xFFB0001A).copy(alpha = .25f * flash), Color.Transparent),
                    center = c, radius = size.maxDimension * (.25f + .6f * p),
                ),
            )
            val half = size.width * (.15f + .85f * p) / 2
            val lineAlpha = (1f - p).coerceIn(0f, 1f)
            drawRect(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, Color(0xFFFF4D5E).copy(alpha = lineAlpha), Color.White.copy(alpha = lineAlpha), Color(0xFFFF4D5E).copy(alpha = lineAlpha), Color.Transparent),
                    startX = c.x - half, endX = c.x + half,
                ),
                topLeft = Offset(c.x - half, c.y - 1.5f), size = androidx.compose.ui.geometry.Size(half * 2, 3f),
            )
        }
        Text(
            "TAP TO SKIP", color = GS.Dim.copy(alpha = hintAlpha), fontSize = 10.sp, letterSpacing = 2.5.sp,
            modifier = Modifier.align(Alignment.BottomEnd).padding(horizontal = 28.dp, vertical = 18.dp),
        )
    }
}

/** Silent only when the user turned the sound off, or the phone is on silent/vibrate. */
private fun introMuted(ctx: Context): Boolean {
    if (!Prefs.introSound) return true
    val am = ctx.getSystemService(AudioManager::class.java) ?: return true
    return am.ringerMode != AudioManager.RINGER_MODE_NORMAL
}

private val introFocus = AudioAttributes.Builder()
    .setUsage(AudioAttributes.USAGE_MEDIA)
    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
    .build()

/** Briefly take audio focus so any background music ducks while the intro plays, then give it back. */
private fun grabFocus(ctx: Context): AudioFocusRequest? {
    val am = ctx.getSystemService(AudioManager::class.java) ?: return null
    val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(introFocus).build()
    runCatching { am.requestAudioFocus(req) }
    return req
}

fun dropFocus(ctx: Context, req: AudioFocusRequest?) {
    if (req == null) return
    runCatching { ctx.getSystemService(AudioManager::class.java)?.abandonAudioFocusRequest(req) }
}

private fun startPlayer(
    ctx: Context, view: TextureView, st: SurfaceTexture, data: ByteArray,
    onStart: () -> Unit, onEnd: () -> Unit,
): MediaPlayer? = runCatching {
    MediaPlayer().apply {
        // Play the intro's own sound through the media stream so it is clearly audible.
        setAudioAttributes(introFocus)
        setSurface(Surface(st))
        setDataSource(MemorySource(data))
        if (introMuted(ctx)) setVolume(0f, 0f)
        setOnVideoSizeChangedListener { _, w, h -> centerCrop(view, w, h) }
        setOnPreparedListener { it.start(); onStart() }
        setOnCompletionListener { onEnd() }
        setOnErrorListener { _, _, _ -> onEnd(); true }
        prepareAsync()
    }
}.getOrElse { onEnd(); null }

/** Fills the view with the video, cropping the edges instead of stretching it. */
private fun centerCrop(view: TextureView, vw: Int, vh: Int) {
    val w = view.width.toFloat(); val h = view.height.toFloat()
    if (vw <= 0 || vh <= 0 || w <= 0f || h <= 0f) return
    val scale = maxOf(w / vw, h / vh)
    view.setTransform(Matrix().apply { setScale(vw * scale / w, vh * scale / h, w / 2, h / 2) })
}

/** Plays straight from memory: the decrypted video is never written to storage. */
private class MemorySource(private val b: ByteArray) : MediaDataSource() {
    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
        if (position >= b.size) return -1
        val n = minOf(size.toLong(), b.size - position).toInt()
        System.arraycopy(b, position.toInt(), buffer, offset, n)
        return n
    }
    override fun getSize(): Long = b.size.toLong()
    override fun close() {}
}
