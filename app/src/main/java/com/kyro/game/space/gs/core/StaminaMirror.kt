package com.kyro.game.space.gs.core

import android.content.Context
import android.provider.Settings
import androidx.core.content.edit
import com.kyro.game.space.data.energy.NoxEnergyManager
import com.kyro.game.space.gs.shell.Shell
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.MessageDigest

/**
 * A copy of the stamina balance and its countdown kept OUTSIDE the app's data, in two system settings
 * written through the core (Shizuku / Root / LibADB). Clearing the app data or reinstalling the app does
 * not remove them (only a factory reset does), so stamina comes back exactly as it was instead of
 * starting full again.
 *
 * The copy is signed and tied to this phone (ANDROID_ID, which stays the same for this app after a
 * reinstall), and carries a counter: the newest valid copy wins, so restoring an old backup of the app
 * data does not bring old stamina back either.
 */
object StaminaMirror {
    internal const val KEY_GLOBAL = "nox_gs_sync"
    internal const val KEY_SECURE = "nox_gs_sync2"
    private const val PREFS = "nox_secure_mirror"
    private const val SALT = "NOX_STAMINA_MIRROR_v1"

    internal data class Rec(val seq: Long, val value: Int, val progress: Long, val wall: Long, val elapsed: Long, val boot: Int)

    private val mutex = Mutex()

    /** Counter of the last copy this app data wrote or restored (0 = none, e.g. just after data was cleared). */
    internal fun localSeq(ctx: Context): Long = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong("seq", 0)

    private fun setLocalSeq(ctx: Context, seq: Long) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit(commit = true) { putLong("seq", seq) }

    /** Set once the copy has been checked with the current app data. Until then a fresh vault waits for it. */
    internal fun checked(ctx: Context): Boolean = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("checked", false)

    private fun setChecked(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit(commit = true) { putBoolean("checked", true) }

    private fun deviceId(ctx: Context) = try {
        Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID)
    } catch (_: Throwable) {
        null
    } ?: "nox"

    private fun sign(ctx: Context, r: Rec): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest("$SALT:${r.seq}:${r.value}:${r.progress}:${r.wall}:${r.elapsed}:${r.boot}:${deviceId(ctx)}".toByteArray())
            .joinToString("") { "%02x".format(it) }.take(40)
    }

    internal fun encode(ctx: Context, r: Rec) = "1.${r.seq}.${r.value}.${r.progress}.${r.wall}.${r.elapsed}.${r.boot}.${sign(ctx, r)}"

    /** A valid copy, or null when the text is missing, edited or from another phone. */
    internal fun decode(ctx: Context, text: String?): Rec? {
        val p = text?.trim()?.split('.') ?: return null
        if (p.size != 8 || p[0] != "1") return null
        val r = try {
            Rec(p[1].toLong(), p[2].toInt(), p[3].toLong(), p[4].toLong(), p[5].toLong(), p[6].toInt())
        } catch (_: Throwable) {
            return null
        }
        if (r.value !in 0..NoxEnergyManager.MAX_ENERGY || r.progress !in 0..Stamina.REGEN_MS) return null
        return r.takeIf { sign(ctx, it) == p[7] }
    }

    private suspend fun read(ctx: Context, sh: Shell): Rec? {
        val out = sh.exec("settings get global $KEY_GLOBAL; echo '#--#'; settings get secure $KEY_SECURE", 8_000).out
        return out.split("#--#").mapNotNull { decode(ctx, it.lines().firstOrNull { l -> l.isNotBlank() }) }.maxByOrNull { it.seq }
    }

    private suspend fun write(ctx: Context, sh: Shell, r: Rec): Boolean {
        val v = encode(ctx, r)
        val res = sh.exec("settings put global $KEY_GLOBAL '$v'; settings put secure $KEY_SECURE '$v'", 8_000)
        return res.ok && !res.out.contains("Exception")
    }

    /**
     * Brings the app's stamina and the copy together. Called whenever the core is available:
     * a newer copy is restored (app data cleared, reinstall, old backup), then the current state is
     * written back with a higher counter.
     */
    suspend fun sync(ctx: Context, sh: Shell) = mutex.withLock {
        val app = ctx.applicationContext
        val copy = try {
            read(app, sh)
        } catch (_: Throwable) {
            null
        }
        val local = localSeq(app)
        if (copy != null && copy.seq > local && Stamina.refresh().locked.let { it == null || it == Stamina.LOCK_SYNC }) {
            if (NoxEnergyManager.restoreEnergy(app, copy.value)) {
                Stamina.SignedClock.save(app, copy.progress, Stamina.Clock(copy.progress, copy.wall, copy.elapsed, copy.boot))
                setLocalSeq(app, copy.seq)
            }
        }
        setChecked(app)
        val s = Stamina.refresh()
        if (s.locked == null) {
            val clock = Stamina.SignedClock.load(app) ?: return@withLock
            val next = maxOf(localSeq(app), copy?.seq ?: 0) + 1
            val ok = try {
                write(app, sh, Rec(next, s.value, clock.progress, clock.wall, clock.elapsed, clock.boot))
            } catch (_: Throwable) {
                false
            }
            if (ok) {
                setLocalSeq(app, next)
                Stamina.mirrored(s)
            }
        }
    }
}
