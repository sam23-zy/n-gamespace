package com.kyro.game.space.gs

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.kyro.game.space.data.energy.NoxEnergyManager
import com.kyro.game.space.gs.core.Stamina
import com.kyro.game.space.gs.core.StaminaMirror
import com.kyro.game.space.gs.shell.Backend
import com.kyro.game.space.gs.shell.Shell
import com.kyro.game.space.gs.shell.ShellResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StaminaMirrorTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private val h = 3_600_000L

    /** System settings that survive "clear data", like the real ones. */
    class SettingsShell : Shell {
        val store = HashMap<String, String>()
        override val backend = Backend.SHIZUKU
        override val isRoot = false
        override val alive = true
        override suspend fun exec(cmd: String, timeoutMs: Long): ShellResult {
            val out = StringBuilder()
            cmd.split("; ").forEach { part ->
                Regex("^settings get (\\w+) (\\S+)$").find(part)?.let { out.append(store["${it.groupValues[1]}/${it.groupValues[2]}"] ?: "null").append('\n') }
                Regex("^settings put (\\w+) (\\S+) '(.*)'$").find(part)?.let { store["${it.groupValues[1]}/${it.groupValues[2]}"] = it.groupValues[3] }
                if (part == "echo '#--#'") out.append("#--#\n")
            }
            return ShellResult(0, out.toString())
        }
        override fun close() {}
    }

    private fun clearAppData() {
        listOf("nox_secure_vault", "nox_secure_clock", "nox_secure_mirror").forEach { ctx.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }
        NoxEnergyManager.resetForTesting()
        Stamina.init(ctx)
    }

    @Before
    fun setUp() = clearAppData()

    @Test
    fun clearingDataBringsStaminaBackExactly() = runBlocking {
        val sh = SettingsShell()
        assertEquals(60, Stamina.refresh().value)
        StaminaMirror.sync(ctx, sh)
        assertEquals(true, Stamina.consume()) // 60 -> 0, 24 h countdown starts
        StaminaMirror.sync(ctx, sh)
        ShadowSystemClock.advanceBy(Duration.ofMillis(5 * h))
        Stamina.refresh()

        clearAppData() // "Clear data": the app would start fresh with 60
        assertEquals(60, Stamina.refresh().value)
        StaminaMirror.sync(ctx, sh)
        val s = Stamina.refresh()
        assertEquals(0, s.value) // back to the real balance
        assertEquals(19 * h, s.nextInMs) // the countdown kept running

        ShadowSystemClock.advanceBy(Duration.ofMillis(19 * h))
        assertEquals(60, Stamina.refresh().value)
    }

    @Test
    fun editedBackupIsIgnored() = runBlocking {
        val sh = SettingsShell()
        Stamina.refresh()
        assertEquals(true, Stamina.consume())
        StaminaMirror.sync(ctx, sh)
        // someone edits the backup to 120
        sh.store.replaceAll { _, v -> v.split('.').toMutableList().also { it[2] = "120" }.joinToString(".") }
        clearAppData()
        StaminaMirror.sync(ctx, sh)
        assertEquals(60, Stamina.refresh().value) // not 120: the edited copy is rejected
        assertNull(StaminaMirror.decode(ctx, "1.5.120.0.0.0.0.deadbeef"))
    }

    @Test
    fun oldAppBackupDoesNotWin() = runBlocking {
        val sh = SettingsShell()
        Stamina.refresh()
        StaminaMirror.sync(ctx, sh) // copy #1: 60
        // snapshot of the app data while it had 60 (like an old app backup)
        val names = listOf("nox_secure_vault", "nox_secure_clock", "nox_secure_mirror")
        val snap = names.associateWith { HashMap(ctx.getSharedPreferences(it, Context.MODE_PRIVATE).all) }
        assertEquals(true, Stamina.consume())
        StaminaMirror.sync(ctx, sh) // copy #2: 0
        // restore the old app data
        names.forEach { n ->
            val e = ctx.getSharedPreferences(n, Context.MODE_PRIVATE).edit().clear()
            snap[n]!!.forEach { (k, v) ->
                when (v) {
                    is Int -> e.putInt(k, v); is Long -> e.putLong(k, v); is String -> e.putString(k, v); is Boolean -> e.putBoolean(k, v)
                }
            }
            e.commit()
        }
        NoxEnergyManager.resetForTesting(); Stamina.init(ctx)
        assertEquals(60, Stamina.refresh().value)
        StaminaMirror.sync(ctx, sh)
        assertEquals(0, Stamina.refresh().value)
    }
}
