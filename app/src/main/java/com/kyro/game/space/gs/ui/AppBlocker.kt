package com.kyro.game.space.gs.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.gs.core.AppInfo
import com.kyro.game.space.gs.core.AppRepo
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.feature.Feature
import com.kyro.game.space.gs.feature.FeatureEngine
import com.kyro.game.space.gs.shell.CoreStatus

/** Apps people usually want quiet while they play; shown first in the list. */
private val SUGGESTED = listOf(
    "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger", "com.instagram.android", "com.facebook.katana",
    "com.facebook.orca", "com.zhiliaoapp.musically", "com.ss.android.ugc.trill", "com.google.android.youtube",
    "com.twitter.android", "com.snapchat.android", "com.facebook.lite", "com.shopee.id", "com.tokopedia.tkpd",
    "com.lazada.android", "com.netflix.mediaclient", "com.google.android.gm", "com.linkedin.android",
)

/** Phone, launcher and other apps that must keep working, never offered. */
private fun critical(pkg: String) = listOf("dialer", "telecom", "launcher", "settings", "systemui", "shizuku", "inputmethod", "contacts", "android.phone", "emergency")
    .any { pkg.contains(it, true) }

/** App blocker row: a switch plus the chosen apps. Turning it on opens the app list. */
@Composable
fun AppBlockSwitch(f: Feature, game: String?, sel: Map<String, String>, core: CoreStatus, set: (String, String?) -> Unit) {
    val ctx = LocalContext.current
    val supported = FeatureEngine.isSupported(f, core.hasRoot)
    val chosen = FeatureEngine.blockedApps(sel[f.id])
    var picking by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(f.title, color = if (supported) GS.Text else GS.Faint, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp)); Pill("NEW", GS.Amber)
                }
                Text(f.desc, color = GS.Dim, fontSize = 11.sp, lineHeight = 14.sp)
            }
            NeonSwitch(chosen.isNotEmpty(), enabled = supported && game != null) { on ->
                if (on) picking = true
                else {
                    game?.let { Prefs.setLastBlocked(it, sel[f.id]) }
                    set(f.id, null)
                }
            }
        }
        if (chosen.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).hScroll(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    chosen.take(8).forEach { AppIcon(it, 22.dp) }
                    Spacer(Modifier.width(4.dp))
                    Text("{0} apps paused while playing".replace("{0}", "${chosen.size}"), color = GS.Dim, fontSize = 11.sp, maxLines = 1)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "CHOOSE APPS", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(9.dp)).background(Color.White.copy(alpha = .05f))
                        .border(1.dp, GS.Red.copy(alpha = .5f), RoundedCornerShape(9.dp))
                        .clickable { picking = true }.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
    if (picking && game != null) AppBlockDialog(game, chosen.ifEmpty { FeatureEngine.blockedApps(Prefs.lastBlocked(game)) }, onSave = { list ->
        set(f.id, list.takeIf { it.isNotEmpty() }?.joinToString(","))
        Prefs.setLastBlocked(game, list.takeIf { it.isNotEmpty() }?.joinToString(","))
        picking = false
        if (list.isNotEmpty()) ctx.toast("{0} apps will be paused while you play".replace("{0}", "${list.size}"))
    }, onDismiss = { picking = false })
}

@Composable
internal fun AppBlockDialog(game: String, initial: List<String>, onSave: (List<String>) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    fun usable(l: List<AppInfo>?) = l?.filter { it.pkg != game && !critical(it.pkg) && (!it.system || it.pkg in SUGGESTED) }
    val apps by produceState(usable(AppRepo.cached)) { value = usable(AppRepo.load(ctx)) }
    val picked = remember { mutableStateListOf<String>().apply { addAll(initial) } }
    var query by remember { mutableStateOf("") }
    GlassDialog(onDismiss, "App blocker") {
        Text(
            "Chosen apps are paused while {0} runs: no notifications, and they cannot be opened. They are unpaused as soon as the game closes."
                .replace("{0}", AppRepo.label(ctx, game)),
            color = GS.Dim, fontSize = 12.sp, lineHeight = 16.sp,
        )
        Spacer(Modifier.height(10.dp))
        GlassField(query, { query = it }, "Search apps…", Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        val list = apps
        if (list == null) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = GS.Red) }
        } else {
            val order = remember(list) {
                list.sortedWith(
                    compareByDescending<AppInfo> { it.pkg in initial }.thenByDescending { it.pkg in SUGGESTED }
                        .thenBy { it.isGame }.thenBy { it.label.lowercase() },
                )
            }
            val shown = order.filter { query.isBlank() || it.label.contains(query, true) || it.pkg.contains(query, true) }
            if (shown.isEmpty()) Text("No apps found", color = GS.Dim, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
            shown.forEach { app ->
                val on = app.pkg in picked
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { if (on) picked.remove(app.pkg) else picked.add(app.pkg) }
                        .padding(vertical = 7.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(app.pkg, 32.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(app.label, color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            if (app.pkg in SUGGESTED) {
                                Spacer(Modifier.width(6.dp)); Pill("SUGGESTED", GS.Violet)
                            }
                        }
                        Text(app.pkg, color = GS.Faint, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(
                        Modifier.size(24.dp).clip(RoundedCornerShape(7.dp)).background(if (on) GS.Red else Color.White.copy(alpha = .05f))
                            .border(1.dp, if (on) GS.Red else Color.White.copy(alpha = .2f), RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center,
                    ) { if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(15.dp)) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
            Text("{0} chosen".replace("{0}", "${picked.size}"), color = GS.Dim, fontSize = 12.sp, modifier = Modifier.weight(1f))
            SmallButton("CANCEL", primary = false, onClick = onDismiss)
            SmallButton("SAVE") { onSave(picked.toList()) }
        }
    }
}
