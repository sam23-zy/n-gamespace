package com.kyro.game.space

import com.kyro.game.space.gs.fx.FxVault
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class FxVaultTest {
    @Test
    fun roundTrip() {
        val key = FxVault.key()
        val plain = Random(2).nextBytes(1000)
        val blob = FxVault.encrypt(plain, key, Random(3).nextBytes(12))
        assertArrayEquals(plain, FxVault.decrypt(blob, key))
    }

    @Test
    fun wrongKeyOrTamperFails() {
        val key = FxVault.key()
        val other = key.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        val blob = FxVault.encrypt(Random(2).nextBytes(500), key, Random(3).nextBytes(12))
        assertTrue(runCatching { FxVault.decrypt(blob, other) }.isFailure)
        blob[40] = (blob[40].toInt() xor 1).toByte()
        assertTrue(runCatching { FxVault.decrypt(blob, key) }.isFailure)
    }

    /** The shipped intro is not a plain MP4, and the app's own key opens it (no signing key needed). */
    @Test
    fun shippedIntroOpens() {
        val f = listOf(File("src/main/assets/${FxVault.INTRO}"), File("app/src/main/assets/${FxVault.INTRO}")).first { it.exists() }
        val blob = f.readBytes()
        assertFalse(String(blob, 4, 4) == "ftyp")
        val plain = FxVault.decrypt(blob, FxVault.key())
        assertEquals("ftyp", String(plain, 4, 4))
    }
}
