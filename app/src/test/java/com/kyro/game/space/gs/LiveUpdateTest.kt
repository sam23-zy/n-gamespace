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
        val restricted = sortedSetOf<Int>()
        var packages = ""
        var services = ""
        val ops = HashMap<String, String>() // package -> "OP=mode"
        override suspend fun exec(cmd: String, timeoutMs: Long): ShellResult {
            log += cmd
            if (cmd == "pm list packages -3 -U") return ShellResult(0, packages)
            if (cmd == "pm list packages -3") return ShellResult(0, packages.lines().joinToString("\n") { it.substringBefore(" uid:") })
            if (cmd == "dumpsys activity services") return ShellResult(0, services)
            Regex("^cmd appops query-op (\\S+) (\\S+)$").find(cmd)?.let { m -> return ShellResult(0, ops.filter { it.value == "${m.groupValues[1]}=${m.groupValues[2]}" }.keys.joinToString("\n").ifEmpty { "No operations." }) }
            if (cmd.startsWith("cmd netpolicy list")) return ShellResult(0, "Restrict background blacklisted UIDs: " + restricted.joinToString(" "))
            Regex("^for u in ([\\d ]+); do cmd netpolicy (add|remove) \\S+ \\\$u; done$").find(cmd)?.let { m ->
                val uids = m.groupValues[1].trim().split(" ").map { it.toInt() }
                if (m.groupValues[2] == "add") restricted += uids else restricted -= uids.toSet()
                return ShellResult(0, "")
            }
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

    @Test
    fun heatGuardHoldsSixtyHzAndRestores() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sh = FakeShell()
        sh.settings["system/peak_refresh_rate"] = "120.0"
        val sel = mapOf("thermal" to "1", "heat_guard" to "1")
        val r = FeatureEngine.apply(ctx, sh, "com.x", sel)
        val undo = LinkedHashMap(r.undoById)
        assertTrue(undo.containsKey("thermal"))

        sh.log.clear()
        assertTrue(FeatureEngine.heatOn(sh, undo))
        assertEquals("60.0", sh.settings["system/peak_refresh_rate"])
        assertTrue("thermal unlock lifted", sh.log.contains("cmd thermalservice reset"))
        assertTrue(!FeatureEngine.heatOn(sh, undo)) // only once

        sh.log.clear()
        assertTrue(FeatureEngine.heatOff(ctx, sh, "com.x", sel, undo))
        assertEquals("120.0", sh.settings["system/peak_refresh_rate"])
        assertEquals(null, sh.settings["system/min_refresh_rate"])
        assertTrue("thermal unlock back", sh.log.contains("cmd thermalservice override-status 0"))

        // hot again, then the session ends while hot: everything is restored
        FeatureEngine.heatOn(sh, undo)
        sh.log.clear()
        FeatureEngine.revert(sh, Prefs.pendingRevert)
        assertEquals("120.0", sh.settings["system/peak_refresh_rate"])
        assertEquals(null, sh.settings["system/min_refresh_rate"])
    }

    @Test
    fun backgroundDataBlockSparesGameKeyboardAndOldRestrictions() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sh = FakeShell()
        sh.settings["secure/enabled_input_methods"] = "com.kb/.Ime:com.other.kb/.Ime"
        sh.restricted += 10050 // restricted by the user before
        sh.packages = listOf(
            "com.game" to 10100, "com.kb" to 10101, "com.other.kb" to 10102, "com.chat" to 10103,
            "com.video" to 10104, "com.user.blocked" to 10050, ctx.packageName to 10105,
        ).joinToString("\n") { "package:${it.first} uid:${it.second}" }
        FeatureEngine.apply(ctx, sh, "com.game", mapOf("bg_data" to "1"))
        assertEquals(sortedSetOf(10050, 10103, 10104), sh.restricted)
        FeatureEngine.revert(sh, Prefs.pendingRevert)
        assertEquals(sortedSetOf(10050), sh.restricted)
    }

    @Test
    fun appBlockerPausesOnlyChosenAppsAndUnpausesThem() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sh = FakeShell()
        sh.settings["secure/enabled_input_methods"] = "com.kb/.Ime"
        val r = FeatureEngine.apply(ctx, sh, "com.game", mapOf("app_block" to "com.chat,com.game,com.kb,bad;rm -rf,com.video"))
        val paused = sh.log.filter { it.startsWith("pm suspend") }
        assertEquals(listOf("pm suspend --user 0 com.chat", "pm suspend --user 0 com.video"), paused)
        assertEquals("2 apps", r.applied.first { it.id == "app_block" }.note)
        FeatureEngine.revert(sh, Prefs.pendingRevert)
        assertEquals(setOf("pm unsuspend --user 0 com.chat", "pm unsuspend --user 0 com.video"), sh.log.filter { it.startsWith("pm unsuspend") }.toSet())
    }

    @Test
    fun backgroundRestrictSparesMusicKeyboardGameAndKeepsOldModes() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sh = FakeShell()
        sh.settings["secure/enabled_input_methods"] = "com.kb/.Ime"
        sh.packages = listOf("com.game", "com.kb", "com.chat", "com.video", "com.music", "com.mine", "com.open", ctx.packageName)
            .joinToString("\n") { "package:$it uid:10001" }
        sh.services = "  * ServiceRecord{a1 u0 com.music/.Play}\n    isForeground=true foregroundId=1\n  * ServiceRecord{b2 u0 com.chat/.Sync}\n    isForeground=false\n"
        sh.ops["com.mine"] = "RUN_ANY_IN_BACKGROUND=ignore" // restricted by the user before
        sh.ops["com.open"] = "RUN_ANY_IN_BACKGROUND=allow"
        val r = FeatureEngine.apply(ctx, sh, "com.game", mapOf("bg_restrict" to "1"))
        val set = sh.log.filter { it.startsWith("for p in") && it.contains(" ignore;") }
        assertEquals(listOf("for p in com.chat com.video; do cmd appops set \$p RUN_ANY_IN_BACKGROUND ignore; done", "for p in com.open; do cmd appops set \$p RUN_ANY_IN_BACKGROUND ignore; done").sorted(), set.sorted())
        assertEquals("3 apps", r.applied.first { it.id == "bg_restrict" }.note)
        FeatureEngine.revert(sh, Prefs.pendingRevert)
        val back = sh.log.filter { it.startsWith("for p in") && !it.contains(" ignore;") }
        assertTrue(back.contains("for p in com.chat com.video; do cmd appops set \$p RUN_ANY_IN_BACKGROUND default; done"))
        assertTrue(back.contains("for p in com.open; do cmd appops set \$p RUN_ANY_IN_BACKGROUND allow; done"))
    }

    @Test
    fun panelLockAndPopupBlockAreUndone() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sh = FakeShell()
        sh.packages = listOf("com.game", "com.messenger", "com.notes", "com.recorder").joinToString("\n") { "package:$it uid:10001" }
        // Messenger draws chat heads from a running service: it is still blocked.
        sh.services = "  * ServiceRecord{a1 u0 com.messenger/.ChatHeads}\n    isForeground=true\n"
        sh.ops["com.messenger"] = "SYSTEM_ALERT_WINDOW=allow"
        sh.ops["com.recorder"] = "SYSTEM_ALERT_WINDOW=allow"
        sh.ops["com.game"] = "SYSTEM_ALERT_WINDOW=allow"
        FeatureEngine.apply(ctx, sh, "com.game", mapOf("panel_lock" to "1", "popup_block" to "1"))
        assertTrue(sh.log.contains("cmd statusbar send-disable-flag statusbar-expansion"))
        assertEquals("0", sh.settings["secure/notification_bubbles"])
        val set = sh.log.single { it.startsWith("for p in") && it.contains("SYSTEM_ALERT_WINDOW ignore") }
        assertEquals("for p in com.messenger com.recorder; do cmd appops set \$p SYSTEM_ALERT_WINDOW ignore; done", set)
        FeatureEngine.revert(sh, Prefs.pendingRevert)
        assertTrue(sh.log.contains("cmd statusbar send-disable-flag none"))
        assertTrue(sh.log.contains("for p in com.messenger com.recorder; do cmd appops set \$p SYSTEM_ALERT_WINDOW allow; done"))
        assertEquals(null, sh.settings["secure/notification_bubbles"])
    }

    @Test
    fun softTrimOnlyAsksOtherApps() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sh = FakeShell()
        sh.packages = listOf("com.game", "com.chat", "com.video").joinToString("\n") { "package:$it uid:10001" }
        FeatureEngine.apply(ctx, sh, "com.game", mapOf("ram_trim" to "1"))
        val trim = sh.log.single { it.contains("send-trim-memory") }
        assertTrue(trim.contains("for p in com.chat com.video;"))
        assertTrue(Prefs.pendingRevert.none { it.contains("trim") })
    }

    @Test
    fun gameFilterSetsAColorMatrixAndClearsIt() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sh = FakeShell()
        FeatureEngine.apply(ctx, sh, "com.game", mapOf("game_filter" to "shadow"))
        val set = sh.log.single { it.startsWith("service call SurfaceFlinger 1015 i32 1") }
        assertEquals(16, Regex(" f ").findAll(set).count())
        assertEquals(com.kyro.game.space.gs.feature.ColorGrade.command(com.kyro.game.space.gs.feature.ColorGrade.preset("shadow")!!), set)
        FeatureEngine.revert(sh, Prefs.pendingRevert)
        assertEquals("service call SurfaceFlinger 1015 i32 0", sh.log.last())
    }

    @Test
    fun changingTheColorGradeDoesNotClearTheScreenInBetween() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sh = FakeShell()
        val old = mapOf("game_filter" to "hdr")
        val r = FeatureEngine.apply(ctx, sh, "com.game", old)
        val undo = LinkedHashMap(r.undoById)
        sh.log.clear()
        FeatureEngine.update(ctx, sh, "com.game", old, mapOf("game_filter" to "c:1.30,1.10,0.20,0.05"), undo, r.applied)
        assertTrue(sh.log.none { it == "service call SurfaceFlinger 1015 i32 0" }) // no revert flash
        assertEquals(1, sh.log.count { it.startsWith("service call SurfaceFlinger 1015 i32 1") })
        assertEquals(listOf("service call SurfaceFlinger 1015 i32 0"), undo["game_filter"])
    }

    @Test
    fun sessionRecordKeepsItsFeatures() {
        val feats = mapOf("dns" to "dns.google", "heat_guard" to "1", "refresh" to "90")
        val r = com.kyro.game.space.gs.core.SessionRecord("com.x", 1L, 90_000L, 60, 41f, 90, 80, false, 30, 1234L, 1, feats)
        val back = com.kyro.game.space.gs.core.SessionRecord.fromJson(org.json.JSONObject(r.toJson().toString()))
        assertEquals(r, back)
        // records saved before features were kept still load
        val old = org.json.JSONObject(r.toJson().toString()).apply { remove("feat") }
        assertEquals(emptyMap<String, String>(), com.kyro.game.space.gs.core.SessionRecord.fromJson(old).features)
    }
}
