package com.kyro.game.space.gs

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.kyro.game.space.data.energy.NoxEnergyManager
import com.kyro.game.space.gs.core.Stamina
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StaminaTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private val h = 3_600_000L

    @Before
    fun setUp() {
        listOf("nox_secure_vault", "nox_secure_clock").forEach { ctx.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }
        NoxEnergyManager.resetForTesting()
        Stamina.init(ctx)
    }

    private fun advance(ms: Long) = ShadowSystemClock.advanceBy(Duration.ofMillis(ms))

    @Test
    fun refillsOnceADayOnlyUpToSixty() {
        // Starts at 60: the daily cap, so no countdown.
        val start = Stamina.refresh()
        assertEquals(NoxEnergyManager.INITIAL_ENERGY, start.value)
        assertEquals(0L, start.nextInMs)
        advance(48 * h)
        assertEquals(60, Stamina.refresh().value) // never refills above 60 by itself

        // Playing drops it to 0: a 24-hour countdown starts.
        assertTrue(Stamina.consume())
        assertEquals(0, Stamina.state.value.value)
        assertEquals(24 * h, Stamina.state.value.nextInMs)
        advance(23 * h)
        assertEquals(0, Stamina.refresh().value)
        advance(1 * h)
        val refilled = Stamina.refresh()
        assertEquals(60, refilled.value)
        assertEquals(0L, refilled.nextInMs) // back at 60: stopped

        // Days pass: still 60, missed days are not made up for.
        advance(72 * h)
        assertEquals(60, Stamina.refresh().value)
    }

    @Test
    fun adsGoAboveSixtyAndPlayingFromThereStartsNoCountdown() {
        Stamina.refresh()
        Stamina.add(Stamina.AD_REWARD)
        assertEquals(120, Stamina.refresh().value)
        assertTrue(Stamina.consume())
        assertEquals(60, Stamina.state.value.value)
        assertEquals(0L, Stamina.state.value.nextInMs)
        assertTrue(Stamina.consume())
        assertEquals(24 * h, Stamina.state.value.nextInMs)
    }

    @Test
    fun adRewardNeverGoesAboveMax() {
        Stamina.refresh()
        repeat(5) { Stamina.add(Stamina.AD_REWARD) }
        assertEquals(120, Stamina.refresh().value)
        assertEquals(0L, Stamina.state.value.nextInMs)
    }

    @Test
    fun editedCountdownGivesNothing() {
        Stamina.refresh()
        assertTrue(Stamina.consume())
        advance(11 * h)
        Stamina.refresh()
        // someone edits the saved countdown to "almost done"
        val p = ctx.getSharedPreferences("nox_secure_clock", Context.MODE_PRIVATE)
        p.edit().putLong("p", 24 * h - 1).commit()
        advance(1000)
        val s = Stamina.refresh()
        assertEquals(0, s.value)
        assertEquals(24 * h, s.nextInMs) // signature broken -> countdown restarts
    }

    @Test
    fun movingTheDateForwardDoesNotCount() {
        val last = Stamina.Tick.now(ctx)
        val now = last.copy(wall = last.wall + 30 * 24 * h, elapsed = last.elapsed + 5_000)
        assertEquals(5_000L, Stamina.Tick.trustedDelta(ctx, last, now))
    }

    @Test
    fun editedEnergyIsLocked() {
        Stamina.refresh()
        ctx.getSharedPreferences("nox_secure_vault", Context.MODE_PRIVATE).edit().putInt("nox_k7_val", 999).commit()
        NoxEnergyManager.resetForTesting()
        val s = Stamina.refresh()
        assertEquals(Stamina.LOCK_TAMPER, s.locked)
        assertTrue(!s.canRun)
        assertTrue(!Stamina.consume())
    }
}
