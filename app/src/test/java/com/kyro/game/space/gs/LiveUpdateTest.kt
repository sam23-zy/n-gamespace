package com.kyro.game.space.gs

import androidx.test.core.app.ApplicationProvider
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.feature.FeatureEngine
import com.kyro.game.space.gs.shell.Backend
import com.kyro.game.space.gs.shell.Shell
import com.kyro.game.space.gs.shell.ShellResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LiveUpdateTest {
    class FakeShell : Shell {
        val log = ArrayList<String>()
        val settings = HashMap<String, String>()
        override val backend = Backend.SHIZUKU
        override val isRoot = false
        override val alive = true
        override suspend fun exec(cmd: String, timeoutMs: Long): ShellResult {
            log += cmd
            Regex("^settings get (\\w+) (\\S+)$").find(cmd)?.let { return ShellResult(0, settings["${it.groupValues[1]}/${it.groupValues[2]}"] ?: "null") }
            Regex("^settings put (\\w+) (\\S+) '?([^']*)'?$").find(cmd)?.let { settings["${it.groupValues[1]}/${it.groupValues[2]}"] = it.groupValues[3] }
            Regex("^settings delete (\\w+) (\\S+)$").find(cmd)?.let { settings.remove("${it.groupValues[1]}/${it.groupValues[2]}") }
            return ShellResult(0, "")
        }
        override fun close() {}
    }

    @Test
    fun onlyChangedFeaturesAreRevertedAndApplied() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sh = FakeShell()
        sh.settings["global/private_dns_mode"] = "off"
        sh.settings["global/heads_up_notifications_enabled"] = "1"
        val start = mapOf("headsup_off" to "1", "dns" to "dns.google")
        val r = FeatureEngine.apply(ctx, sh, "com.x", start)
        assertEquals("dns.google", sh.settings["global/private_dns_specifier"])
        assertEquals("0", sh.settings["global/heads_up_notifications_enabled"])
        val undo = LinkedHashMap(r.undoById)

        // switch DNS to Quad9 and turn heads-up blocking off; add scan_off
        sh.log.clear()
        val now = mapOf("dns" to "dns.quad9.net", "scan_off" to "1")
        val applied = FeatureEngine.update(ctx, sh, "com.x", start, now, undo, r.applied)
        assertEquals("dns.quad9.net", sh.settings["global/private_dns_specifier"])
        assertEquals("1", sh.settings["global/heads_up_notifications_enabled"])
        assertEquals("0", sh.settings["global/wifi_scan_always_enabled"])
        assertEquals(setOf("dns", "scan_off"), applied.map { it.id }.toSet())

        // nothing changed -> no commands
        sh.log.clear()
        FeatureEngine.update(ctx, sh, "com.x", now, now, undo, applied)
        assertTrue(sh.log.isEmpty())

        // session end: everything back to the start values
        FeatureEngine.revert(sh, Prefs.pendingRevert)
        assertEquals("off", sh.settings["global/private_dns_mode"])
        assertEquals(null, sh.settings["global/private_dns_specifier"])
        assertEquals("1", sh.settings["global/heads_up_notifications_enabled"])
        assertEquals(null, sh.settings["global/wifi_scan_always_enabled"])
    }
}
