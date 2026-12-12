package com.kyro.game.space.gs.core

import android.content.Context
import com.kyro.game.space.data.energy.NoxEnergyManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class StaminaInfo(val value: Int, val max: Int, val nextInMs: Long, val fullInMs: Long) {
    val canRun: Boolean get() = value >= Stamina.COST
}

/**
 * Stamina: max 120, every game run costs 60. Regenerates +1 every [REGEN_MS] (60 points ≈ 3 hours).
 *
 * The balance itself lives in Nox's signed energy vault ([NoxEnergyManager]), so Game Space and the
 * Nox tools share one meter and keep its anti-tamper protection; only the regen clock is kept here.
 */
object Stamina {
    const val MAX = NoxEnergyManager.MAX_ENERGY
    const val COST = 60
    const val REGEN_MS = 3 * 60 * 1000L

    /** Reward for watching an ad (Nox's rewarded ad amount). */
    const val AD_REWARD = NoxEnergyManager.AD_REWARD_ENERGY

    private var app: Context? = null

    fun init(ctx: Context) {
        app = ctx.applicationContext
        NoxEnergyManager.init(ctx.applicationContext)
    }

    private val _state = MutableStateFlow(StaminaInfo(0, MAX, 0, 0))
    val state: StateFlow<StaminaInfo> = _state

    @Synchronized
    fun refresh(): StaminaInfo {
        val ctx = app ?: return _state.value
        val now = System.currentTimeMillis()
        var v = NoxEnergyManager.getEnergy(ctx)
        var ts = Prefs.staminaTs
        if (ts > now) ts = now // clock moved backwards
        if (v >= MAX || v < 0) {
            ts = now
        } else {
            val gained = ((now - ts) / REGEN_MS).toInt()
            if (gained > 0) {
                v = NoxEnergyManager.addEnergy(ctx, gained)
                ts = if (v >= MAX) now else ts + gained * REGEN_MS
            }
        }
        Prefs.staminaTs = ts
        val shown = v.coerceAtLeast(0)
        val next = if (v >= MAX || v < 0) 0 else REGEN_MS - (now - ts)
        val full = if (v >= MAX || v < 0) 0 else next + (MAX - v - 1) * REGEN_MS
        return StaminaInfo(shown, MAX, next, full).also { _state.value = it }
    }

    @Synchronized
    fun consume(): Boolean = consume(COST)

    /** Spends [cost] from the shared meter (Nox tools use their own costs). */
    @Synchronized
    fun consume(cost: Int): Boolean {
        val ctx = app ?: return false
        val s = refresh()
        if (s.value < cost) return false
        if (s.value >= MAX) Prefs.staminaTs = System.currentTimeMillis()
        val ok = NoxEnergyManager.consumeEnergy(ctx, cost)
        refresh()
        return ok
    }

    @Synchronized
    fun add(amount: Int) {
        val ctx = app ?: return
        NoxEnergyManager.addEnergy(ctx, amount)
        if (NoxEnergyManager.getEnergy(ctx) >= MAX) Prefs.staminaTs = System.currentTimeMillis()
        refresh()
    }

    fun fmt(ms: Long): String {
        val total = ms / 1000
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return if (h > 0) "%dh %02dm".format(h, m) else "%02d:%02d".format(m, s)
    }
}
