package com.kyro.game.space.gs.service

import com.kyro.game.space.gs.feature.AppliedFeature
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface SessionState {
    data object Idle : SessionState
    /** Features being turned on: [done] of [total] finished, [current] is being applied now. */
    data class Applying(val pkg: String, val done: Int = 0, val total: Int = 0, val current: String? = null) : SessionState
    data class Active(val pkg: String, val label: String, val features: List<AppliedFeature>, val since: Long) : SessionState
    data class Failed(val pkg: String, val message: String) : SessionState
}

object BoostSession {
    private val _state = MutableStateFlow<SessionState>(SessionState.Idle)
    val state: StateFlow<SessionState> = _state

    val isRunning: Boolean
        get() = _state.value is SessionState.Applying || _state.value is SessionState.Active

    internal fun set(s: SessionState) {
        _state.value = s
    }
}

/** Latest device stats of the running session, for the floating window. */
object LiveStats {
    private val _stats = MutableStateFlow<com.kyro.game.space.gs.monitor.Stats?>(null)
    val stats: StateFlow<com.kyro.game.space.gs.monitor.Stats?> = _stats
    private val _fps = MutableStateFlow<List<Int>>(emptyList())
    /** The last FPS readings, oldest first. */
    val fps: StateFlow<List<Int>> = _fps

    /** True while the floating panel is open: stats are then sampled every second. */
    @Volatile
    var fast = false

    internal fun push(s: com.kyro.game.space.gs.monitor.Stats) {
        _stats.value = s
        s.fps?.let { _fps.value = (_fps.value + it).takeLast(40) }
    }

    internal fun clear() {
        _stats.value = null; _fps.value = emptyList(); fast = false
    }
}
