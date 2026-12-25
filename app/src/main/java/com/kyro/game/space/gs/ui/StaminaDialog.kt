package com.kyro.game.space.gs.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size
import com.kyro.game.space.gs.ads.RewardAds
import com.kyro.game.space.gs.core.Stamina

fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

/** Stamina info + "watch an ad for +30" (rewarded interstitial, opt-in only). */
@Composable
fun StaminaDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val act = ctx.findActivity()
    val stamina by Stamina.state.collectAsState()
    val ad by RewardAds.state.collectAsState()
    LaunchedEffect(Unit) { act?.let { RewardAds.prepare(it) } }
    val full = stamina.value >= stamina.max
    val locked = stamina.locked != null

    GlassDialog(onDismiss, "Stamina") {
        StaminaBar(
            stamina.value, stamina.max,
            when {
                locked -> "Locked"
                full -> "Full • countdown stopped"
                stamina.nextInMs <= 0 -> "Daily refill done • watch ads for more"
                else -> "+${Stamina.REGEN_AMOUNT} in ${Stamina.fmt(stamina.nextInMs)}"
            },
        )
        Spacer(Modifier.height(10.dp))
        if (locked) {
            GlassCard(Modifier.fillMaxWidth(), corner = 14.dp, accent = GS.Red) {
                Text(if (stamina.locked == Stamina.LOCK_SYNC) "Checking stamina" else "Stamina is locked", color = GS.Red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    if (stamina.locked == Stamina.LOCK_SYNC) "Checking your saved stamina… This takes a moment."
                    else if (stamina.locked == Stamina.LOCK_TAMPER) "Its saved data was changed outside the app, so it can no longer be used."
                    else "A hooking tool (Xposed, LSPosed, Frida…) or a debugger is attached to NOX. Remove it and reopen the app.",
                    color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp,
                )
            }
            Spacer(Modifier.height(10.dp))
        }
        Text(
            "Each PLAY uses ${Stamina.COST}. Once a day stamina refills +${Stamina.REGEN_AMOUNT}, up to ${Stamina.REGEN_CAP} only. " +
                "Above ${Stamina.REGEN_CAP} (up to ${Stamina.MAX}) only by watching ads.",
            color = GS.Dim, fontSize = 12.sp, lineHeight = 17.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text("Or watch a short ad to get +${Stamina.AD_REWARD} now.", color = GS.Dim, fontSize = 12.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(14.dp))
        GlassCard(Modifier.fillMaxWidth(), corner = 16.dp, accent = GS.Amber, highlight = !full && !locked) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                    Text("Watch ad  •  +${Stamina.AD_REWARD} ⚡", color = GS.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        when {
                            locked -> "Stamina is locked"
                            full -> "Stamina is already full"
                            ad == RewardAds.State.READY -> "Ready • you can skip, no reward then"
                            ad == RewardAds.State.LOADING -> "Loading ad…"
                            ad == RewardAds.State.FAILED -> "No ad available right now, try later"
                            else -> "Preparing…"
                        },
                        color = GS.Dim, fontSize = 11.sp,
                    )
                }
                if (ad == RewardAds.State.LOADING && !full && !locked) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = GS.Amber, strokeWidth = 2.dp)
                } else {
                    SmallButton(if (ad == RewardAds.State.FAILED) "RETRY" else "WATCH", enabled = !full && !locked && act != null) {
                        val a = act ?: return@SmallButton
                        if (ad == RewardAds.State.READY) RewardAds.show(a) { ok ->
                            ctx.toast(if (ok) "+${Stamina.AD_REWARD} stamina" else "Ad closed early, no reward")
                        } else RewardAds.prepare(a)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            SmallButton("CLOSE", primary = false, onClick = onDismiss)
        }
    }
}
