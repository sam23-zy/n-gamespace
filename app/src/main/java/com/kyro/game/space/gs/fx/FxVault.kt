package com.kyro.game.space.gs.fx

import android.content.Context
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Protected media (the intro animation). The file in the APK is AES-256-GCM encrypted, so it is not
 * a playable MP4 when the APK is unpacked, and it is only ever decrypted into memory, never to a
 * file. It does not depend on the signing key, so it works in every build (Play-signed included).
 */
object FxVault {
    const val INTRO = "fx/n1.bin"

    private const val NONCE = 12
    private val AAD = "nox-fx".toByteArray()

    // The key is kept as two halves that are combined at runtime, so it is not stored as one value.
    private val P1 = byteArrayOf(-41, -76, 46, 75, 119, -2, -35, 93, -48, -38, 123, -45, -82, 71, -108, -34, 57, -56, 48, -33, 123, -108, 51, -44, -115, 104, 55, -84, 21, 5, -58, 100)
    private val P2 = byteArrayOf(29, -49, -10, 87, 85, -69, -115, 112, -44, -122, 120, 30, 111, -62, 3, 86, 0, -107, 69, -43, 77, 30, 27, -11, 79, -85, 39, 22, -21, -57, -93, -117)

    /** Bytes of [asset], or null when it cannot be read or decrypted. */
    fun open(ctx: Context, asset: String): ByteArray? = runCatching {
        decrypt(ctx.assets.open(asset).use { it.readBytes() }, key())
    }.getOrNull()

    /** The media key. */
    fun key(): ByteArray {
        val raw = ByteArray(32) { i -> (P1[i].toInt() xor P2[i].toInt()).toByte() }
        return hmac(raw, "splash-v1".toByteArray())
    }

    fun decrypt(blob: ByteArray, key: ByteArray): ByteArray {
        require(blob.size > NONCE + 16)
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, blob, 0, NONCE))
        c.updateAAD(AAD)
        return c.doFinal(blob, NONCE, blob.size - NONCE)
    }

    fun encrypt(plain: ByteArray, key: ByteArray, nonce: ByteArray): ByteArray {
        require(nonce.size == NONCE)
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
        c.updateAAD(AAD)
        return nonce + c.doFinal(plain)
    }

    private fun hmac(key: ByteArray, msg: ByteArray): ByteArray =
        Mac.getInstance("HmacSHA256").run { init(SecretKeySpec(key, "HmacSHA256")); doFinal(msg) }
}
