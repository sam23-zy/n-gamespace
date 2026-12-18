package com.kyro.game.space.gs.fx

import android.content.Context
import android.content.pm.PackageManager
import com.kyro.game.space.BuildConfig
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Protected media (the intro animation). The file in the APK is AES-256-GCM encrypted and is
 * only ever decrypted into memory, never to a file. The key is made at build time from the
 * owner's signing key (CI secret), so it is not in the source code, and the media only opens in
 * a copy of the app signed by the owner.
 */
object FxVault {
    const val INTRO = "fx/n1.bin"

    /** SHA-256 of the signing certificates allowed to open the media. */
    private val TRUSTED = setOf(
        "4bd0390c4c010c518b0abeb48f732432e7a0f1fd4ad492b8d7bfe99214133d84",
    )

    private const val NONCE = 12
    private val AAD = "nox-fx".toByteArray()

    /** Bytes of [asset], or null when it cannot be opened here (unofficial build or copy). */
    fun open(ctx: Context, asset: String): ByteArray? = runCatching {
        if (!trusted(ctx)) return null
        val key = key(BuildConfig.NOX_FX) ?: return null
        decrypt(ctx.assets.open(asset).use { it.readBytes() }, key)
    }.getOrNull()

    /** The media key from the build's masked [masked] value, or null if this build has none. */
    fun key(masked: String): ByteArray? {
        if (masked.length != 64) return null
        val raw = ByteArray(32) { i -> (masked.substring(i * 2, i * 2 + 2).toInt(16) xor mask(i)).toByte() }
        return hmac(raw, "splash-v1".toByteArray())
    }

    /** The masking the build applies (see app/build.gradle.kts); it only keeps the value out of plain sight. */
    fun mask(i: Int): Int = (0x5A + i * 29) and 0xFF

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

    private fun trusted(ctx: Context): Boolean {
        val info = ctx.packageManager.getPackageInfo(ctx.packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo ?: return false
        val certs = if (info.hasMultipleSigners()) info.apkContentsSigners else info.signingCertificateHistory
        return certs.orEmpty().any { sha256(it.toByteArray()) in TRUSTED }
    }

    private fun sha256(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }
}
