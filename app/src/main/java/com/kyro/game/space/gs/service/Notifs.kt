package com.kyro.game.space.gs.service

import android.app.NotificationChannel
import com.kyro.game.space.gs.i18n.tr
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.kyro.game.space.R
import com.kyro.game.space.gs.feature.AppliedFeature
import com.kyro.game.space.gs.ui.GameSpaceActivity

object Notifs {
    const val CH_BOOST = "boost"
    const val CH_ALERT = "alerts"
    const val CH_PAIR = "adb_pair"
    const val ID_BOOST = 1001
    const val ID_DONE = 1002
    const val ID_PAIR = 1003
    const val ID_REPORT = 1004
    const val ID_HEAT = 1005
    const val RED = 0xFFFF1E3C.toInt()

    fun createChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH_BOOST, tr("Active game session"), NotificationManager.IMPORTANCE_LOW).apply {
            description = "Shows which Game Space features are active"
            setShowBadge(false)
        })
        nm.createNotificationChannel(NotificationChannel(CH_ALERT, tr("Session alerts"), NotificationManager.IMPORTANCE_DEFAULT))
        nm.createNotificationChannel(NotificationChannel(CH_PAIR, tr("Wireless debugging pairing"), NotificationManager.IMPORTANCE_HIGH))
    }

    private fun openSpace(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx, 0, Intent(ctx, GameSpaceActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun stopAction(ctx: Context): PendingIntent = PendingIntent.getService(
        ctx, 1, Intent(ctx, GameBoostService::class.java).setAction(GameBoostService.ACTION_STOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** Opens a confirmation dialog first; the restore itself runs only after the user agrees. */
    private fun restoreAction(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx, 2,
        Intent(ctx, com.kyro.game.space.gs.ui.RestoreConfirmActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    fun preparing(ctx: Context, label: String) = NotificationCompat.Builder(ctx, CH_BOOST)
        .setSmallIcon(R.drawable.gs_ic_notif)
        .setColor(RED)
        .setContentTitle(tr("Game Space • $label"))
        .setContentText(tr("Activating selected features…"))
        .setProgress(0, 0, true)
        .setOngoing(true)
        .setContentIntent(openSpace(ctx))
        .build()

    fun active(ctx: Context, label: String, features: List<AppliedFeature>, extra: List<String>) = run {
        val ok = features.filter { it.ok }
        val lines = ok.map { f ->
            val opt = com.kyro.game.space.gs.feature.Features[f.id]?.label(f.value).orEmpty()
            "✔ ${f.title}" + (if (opt.isNotEmpty()) " ($opt)" else "") + (f.note?.let { " · $it" } ?: "")
        } + extra.map { "✔ $it" } + features.filter { !it.ok }.map { "✖ ${it.title}" + (it.note?.let { n -> " · $n" } ?: "") }
        NotificationCompat.Builder(ctx, CH_BOOST)
            .setSmallIcon(R.drawable.gs_ic_notif)
            .setColor(RED)
            .setColorized(true)
            .setContentTitle(tr("Game Space active • $label"))
            .setContentText(tr("${ok.size + extra.size} features active • RESTORE resets all and closes the game"))
            .setStyle(NotificationCompat.BigTextStyle().bigText(lines.joinToString("\n") { tr(it) }.ifEmpty { tr("No features selected") }))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openSpace(ctx))
            .addAction(0, tr("RESTORE"), restoreAction(ctx))
            .addAction(0, tr("DISABLE ALL"), stopAction(ctx))
            .addAction(0, "GAME SPACE", openSpace(ctx))
            .build()
    }

    fun done(ctx: Context, title: String, text: String) {
        val n = NotificationCompat.Builder(ctx, CH_ALERT)
            .setSmallIcon(R.drawable.gs_ic_notif)
            .setColor(RED)
            .setContentTitle(tr(title))
            .setContentText(tr(text))
            .setAutoCancel(true)
            .setTimeoutAfter(8000)
            .setContentIntent(openSpace(ctx))
            .build()
        try {
            ctx.getSystemService(NotificationManager::class.java).notify(ID_DONE, n)
        } catch (_: SecurityException) {
        }
    }

    private fun post(ctx: Context, id: Int, n: android.app.Notification) {
        try {
            ctx.getSystemService(NotificationManager::class.java).notify(id, n)
        } catch (_: SecurityException) {
        }
    }

    /** Session report when a game session ends. [restored] is the "settings restored" line, if any. */
    fun report(ctx: Context, label: String, r: com.kyro.game.space.gs.core.SessionRecord, restored: String?) {
        val log = com.kyro.game.space.gs.core.SessionLog
        val lines = buildList {
            restored?.let { add(tr(it)) }
            add(tr("Played: {0}".replace("{0}", log.fmtDuration(r.durationMs))))
            add(tr("Average FPS: {0}".replace("{0}", r.avgFps?.toString() ?: "—")))
            add(tr("Max battery temp: {0}°C".replace("{0}", "%.1f".format(java.util.Locale.US, r.maxTemp))))
            add(tr((if (r.charging) "Battery: {0}% → {1}% (charging)" else "Battery: {0}% → {1}%").replace("{0}", "${r.batStart}").replace("{1}", "${r.batEnd}")))
            r.avgPing?.let { add(tr("Average ping: {0} ms".replace("{0}", "$it"))) }
            add(tr("Data used: {0}".replace("{0}", log.fmtBytes(r.dataBytes))))
            if (r.heatEvents > 0) add(tr("Heat guard cooled the phone {0}×".replace("{0}", "${r.heatEvents}")))
        }
        val summary = listOfNotNull(
            log.fmtDuration(r.durationMs),
            r.avgFps?.let { "$it FPS" },
            "%.1f°C".format(java.util.Locale.US, r.maxTemp),
            log.fmtBytes(r.dataBytes).takeIf { r.dataBytes >= 0 },
        ).joinToString(" • ")
        val n = NotificationCompat.Builder(ctx, CH_ALERT)
            .setSmallIcon(R.drawable.gs_ic_notif)
            .setColor(RED)
            .setContentTitle(tr("Session report • {0}".replace("{0}", label)))
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(lines.joinToString("\n")))
            .setAutoCancel(true)
            .setContentIntent(openHome(ctx))
            .build()
        ctx.getSystemService(NotificationManager::class.java)?.cancel(ID_DONE)
        post(ctx, ID_REPORT, n)
    }

    /** Heat guard warning: the phone reached the hot limit during a session. */
    fun heat(ctx: Context, label: String, temp: Float) {
        val n = NotificationCompat.Builder(ctx, CH_ALERT)
            .setSmallIcon(R.drawable.gs_ic_notif)
            .setColor(0xFFFFA726.toInt())
            .setContentTitle(tr("Phone is hot • {0}°C".replace("{0}", "%.1f".format(java.util.Locale.US, temp))))
            .setContentText(tr("Heat guard set the screen to 60 Hz to cool {0} down. It goes back at 40°C.".replace("{0}", label)))
            .setStyle(NotificationCompat.BigTextStyle().bigText(tr("Heat guard set the screen to 60 Hz to cool {0} down. It goes back at 40°C.".replace("{0}", label))))
            .setOnlyAlertOnce(true)
            .setContentIntent(openSpace(ctx))
            .build()
        post(ctx, ID_HEAT, n)
    }

    fun cancelHeat(ctx: Context) {
        ctx.getSystemService(NotificationManager::class.java)?.cancel(ID_HEAT)
    }

    private fun openHome(ctx: Context): PendingIntent {
        val i = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
            ?: Intent(ctx, GameSpaceActivity::class.java)
        return PendingIntent.getActivity(
            ctx, 3, i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
