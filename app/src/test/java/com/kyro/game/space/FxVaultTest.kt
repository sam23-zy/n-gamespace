package com.kyro.game.space

import com.kyro.game.space.gs.fx.FxVault
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class FxVaultTest {
    private fun masked(raw: ByteArray) = raw.mapIndexed { i, b -> "%02x".format((b.toInt() and 0xFF) xor FxVault.mask(i)) }.joinToString("")

    @Test fun roundTrip() {
        val key = FxVault.key(masked(Random(1).nextBytes(32)))!!
        val plain = Random(2).nextBytes(5000)
        val blob = FxVault.encrypt(plain, key, Random(3).nextBytes(12))
        assertArrayEquals(plain, FxVault.decrypt(blob, key))
    }

    @Test fun wrongKeyOrTamperedFails() {
        val key = FxVault.key(masked(Random(1).nextBytes(32)))!!
        val other = FxVault.key(masked(Random(9).nextBytes(32)))!!
        val blob = FxVault.encrypt(Random(2).nextBytes(500), key, Random(3).nextBytes(12))
        assertTrue(runCatching { FxVault.decrypt(blob, other) }.isFailure)
        blob[40] = (blob[40] + 1).toByte()
        assertTrue(runCatching { FxVault.decrypt(blob, key) }.isFailure)
    }

    @Test fun noKeyInThisBuildMeansNoIntro() {
        assertNull(FxVault.key(""))
        assertNull(FxVault.key("abc"))
    }

    @Test fun shippedIntroIsNotAPlainVideo() {
        val f = listOf("src/main/assets/fx/n1.bin", "app/src/main/assets/fx/n1.bin").map(::File).first { it.exists() }
        val head = f.readBytes().copyOfRange(0, 16).toString(Charsets.ISO_8859_1)
        assertFalse(head.contains("ftyp"))
        assertEquals(true, f.length() > 1_000_000)
    }
}
