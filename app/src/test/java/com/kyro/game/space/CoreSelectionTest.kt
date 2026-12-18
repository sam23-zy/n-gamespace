package com.kyro.game.space

import com.kyro.game.space.gs.shell.Backend
import com.kyro.game.space.gs.shell.CoreStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The chosen core is strict: only it counts, with no fallback to another granted core. */
class CoreSelectionTest {
    private val shizukuOnly = CoreStatus(shizukuRunning = true, shizukuGranted = true, shizukuUid = 2000)
    private val rootOnly = CoreStatus(rootGranted = true)
    private val adbOnly = CoreStatus(adbSerial = "127.0.0.1:5555", adbBundled = true)

    @Test fun autoTakesAnyGrantedCore() {
        assertTrue(shizukuOnly.copy(selected = null).anyGranted)
        assertTrue(rootOnly.copy(selected = null).anyGranted)
        assertTrue(adbOnly.copy(selected = null).anyGranted)
        assertFalse(CoreStatus(selected = null).anyGranted)
    }

    @Test fun pickingRootWithoutRootStaysLocked() {
        // Shizuku is granted, but the user picked Root and there is no root.
        val s = shizukuOnly.copy(selected = Backend.ROOT)
        assertFalse(s.anyGranted)
    }

    @Test fun pickingAGrantedCoreUnlocks() {
        assertTrue(rootOnly.copy(selected = Backend.ROOT).anyGranted)
        assertTrue(shizukuOnly.copy(selected = Backend.SHIZUKU).anyGranted)
        assertTrue(adbOnly.copy(selected = Backend.ADB).anyGranted)
    }

    @Test fun adbNeedsItsBinary() {
        assertFalse(CoreStatus(adbSerial = "127.0.0.1:5555", adbBundled = false, selected = Backend.ADB).anyGranted)
    }

    @Test fun hasRootFollowsSelection() {
        // Shizuku running as root (uid 0) counts as root under Auto and under the Shizuku choice.
        val sz0 = CoreStatus(shizukuRunning = true, shizukuGranted = true, shizukuUid = 0)
        assertTrue(sz0.copy(selected = null).hasRoot)
        assertTrue(sz0.copy(selected = Backend.SHIZUKU).hasRoot)
        // But if the user picked LibADB, no root features even though Shizuku-root exists.
        assertFalse(sz0.copy(selected = Backend.ADB).hasRoot)
    }

    @Test fun grantedOfIgnoresChoice() {
        val both = CoreStatus(shizukuRunning = true, shizukuGranted = true, rootGranted = true, selected = Backend.ADB)
        assertTrue(both.grantedOf(Backend.ROOT))
        assertTrue(both.grantedOf(Backend.SHIZUKU))
        assertFalse(both.grantedOf(Backend.ADB))
        assertEquals(false, both.anyGranted) // chosen core (ADB) not ready
    }
}
