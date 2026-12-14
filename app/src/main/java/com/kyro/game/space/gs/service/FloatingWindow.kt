package com.kyro.game.space.gs.service

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.kyro.game.space.gs.core.AppPerms
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.ui.FloatingBubble
import com.kyro.game.space.gs.ui.FloatingPanel
import com.kyro.game.space.gs.ui.GameSpaceTheme
import kotlin.math.roundToInt

/**
 * In-game floating window: a small draggable bubble (live FPS) that snaps to the screen edge, and a
 * panel that opens from it with live stats and every feature that can be changed while playing.
 * Both are Compose views in overlay windows owned by the session service. Main thread only.
 */
class FloatingWindow(private val ctx: Context, private val pkg: String, private val label: String) {
    private val wm = ctx.getSystemService(WindowManager::class.java)
    private val owner = OverlayOwner()
    private var bubble: View? = null
    private var panel: ComposeView? = null
    private var snap: ValueAnimator? = null
    private val dp = ctx.resources.displayMetrics.density

    @Suppress("DEPRECATION")
    private val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE

    private val bubbleLp = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        if (Build.VERSION.SDK_INT >= 28) layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
    }

    fun show(): Boolean {
        if (bubble != null) return true
        if (!AppPerms.overlay(ctx)) return false
        val (w, h) = screen()
        bubbleLp.x = Prefs.bubbleX.takeIf { it >= 0 } ?: 0
        bubbleLp.y = Prefs.bubbleY.takeIf { it >= 0 } ?: (h * 0.32f).roundToInt()
        clamp(w, h)
        val v = DragFrame().apply {
            addView(compose { FloatingBubble(onTap = ::openPanel) })
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
        }
        return try {
            wm.addView(v, bubbleLp); bubble = v; true
        } catch (_: Throwable) {
            false
        }
    }

    fun hide() {
        snap?.cancel()
        closePanel()
        bubble?.let { remove(it) }
        bubble = null
        owner.destroy()
    }

    private fun openPanel() {
        if (panel != null) return
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= 28) layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            windowAnimations = android.R.style.Animation_Dialog
        }
        val v = compose { FloatingPanel(pkg, label, onClose = ::closePanel) }
        try {
            wm.addView(v, lp); panel = v
            bubble?.visibility = View.GONE
            LiveStats.fast = true
        } catch (_: Throwable) {
        }
    }

    private fun closePanel() {
        panel?.let { remove(it) }
        panel = null
        bubble?.visibility = View.VISIBLE
        LiveStats.fast = false
    }

    private fun dragBy(dx: Float, dy: Float) {
        val v = bubble ?: return
        snap?.cancel()
        bubbleLp.x += dx.roundToInt(); bubbleLp.y += dy.roundToInt()
        val (w, h) = screen()
        clamp(w, h)
        update(v)
    }

    /** Glides to the nearest side, the way system bubbles do, and remembers the spot. */
    private fun snapToEdge() {
        val v = bubble ?: return
        val (w, h) = screen()
        val bw = v.width.takeIf { it > 0 } ?: (56 * dp).roundToInt()
        val target = if (bubbleLp.x + bw / 2 < w / 2) 0 else w - bw
        snap?.cancel()
        snap = ValueAnimator.ofInt(bubbleLp.x, target).apply {
            duration = 220
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                bubbleLp.x = it.animatedValue as Int
                bubble?.let { b -> update(b) }
            }
            start()
        }
        clamp(w, h)
        Prefs.bubbleX = target; Prefs.bubbleY = bubbleLp.y
    }

    private fun clamp(w: Int, h: Int) {
        val size = (56 * dp).roundToInt()
        bubbleLp.x = bubbleLp.x.coerceIn(0, (w - size).coerceAtLeast(0))
        bubbleLp.y = bubbleLp.y.coerceIn(0, (h - size).coerceAtLeast(0))
    }

    private fun screen(): Pair<Int, Int> =
        if (Build.VERSION.SDK_INT >= 30) wm.currentWindowMetrics.bounds.let { it.width() to it.height() }
        else ctx.resources.displayMetrics.let { it.widthPixels to it.heightPixels }

    private fun update(v: View) = try {
        wm.updateViewLayout(v, bubbleLp)
    } catch (_: Throwable) {
    }

    private fun remove(v: View) = try {
        wm.removeView(v)
    } catch (_: Throwable) {
    }

    /**
     * Holds the bubble and turns a finger slide into a drag using screen coordinates (the window moves
     * under the finger, so view coordinates would drift); a plain tap still reaches the bubble.
     */
    private inner class DragFrame : FrameLayout(ctx) {
        private val slop = ViewConfiguration.get(ctx).scaledTouchSlop
        private var downX = 0f
        private var downY = 0f
        private var lastX = 0f
        private var lastY = 0f
        private var dragging = false

        override fun onInterceptTouchEvent(e: MotionEvent): Boolean {
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY; lastX = downX; lastY = downY; dragging = false
                }
                MotionEvent.ACTION_MOVE -> if (!dragging && kotlin.math.hypot(e.rawX - downX, e.rawY - downY) > slop) {
                    dragging = true; lastX = e.rawX; lastY = e.rawY
                }
            }
            return dragging
        }

        @android.annotation.SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(e: MotionEvent): Boolean {
            when (e.actionMasked) {
                MotionEvent.ACTION_MOVE -> {
                    dragBy(e.rawX - lastX, e.rawY - lastY); lastX = e.rawX; lastY = e.rawY
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (dragging) snapToEdge()
                    dragging = false
                }
            }
            return true
        }
    }

    private fun compose(content: @androidx.compose.runtime.Composable () -> Unit) = ComposeView(ctx).apply {
        setViewTreeLifecycleOwner(owner)
        setViewTreeSavedStateRegistryOwner(owner)
        setContent {
            GameSpaceTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    com.kyro.game.space.gs.ui.LocalEffects provides Prefs.effects.value, content = content,
                )
            }
        }
    }

    /** Compose needs a lifecycle and saved state; an overlay from a service has neither, so it gets its own. */
    private class OverlayOwner : LifecycleOwner, SavedStateRegistryOwner {
        private val registry = LifecycleRegistry(this)
        private val saved = SavedStateRegistryController.create(this)
        override val lifecycle: Lifecycle get() = registry
        override val savedStateRegistry: SavedStateRegistry get() = saved.savedStateRegistry

        init {
            saved.performAttach()
            saved.performRestore(null)
            registry.currentState = Lifecycle.State.RESUMED
        }

        fun destroy() {
            if (registry.currentState != Lifecycle.State.DESTROYED && registry.currentState.isAtLeast(Lifecycle.State.CREATED)) {
                registry.currentState = Lifecycle.State.DESTROYED
            }
        }
    }
}
