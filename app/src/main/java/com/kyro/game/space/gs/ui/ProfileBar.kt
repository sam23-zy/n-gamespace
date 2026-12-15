package com.kyro.game.space.gs.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.gs.core.AppRepo
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.feature.FeatureEngine
import com.kyro.game.space.gs.feature.Preset
import com.kyro.game.space.gs.feature.Profiles
import com.kyro.game.space.gs.shell.ShellManager

private fun presetColor(p: Preset): Color = when (p) {
    Preset.COOL -> GS.Cyan
    Preset.BALANCED -> GS.Green
    Preset.MAX -> GS.Red
    Preset.SAVER -> GS.Amber
}

/** Tuning: one-tap presets for the selected game, and its profile code. */
@Composable
fun PresetBar(pkg: String?, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val all by Prefs.gameSettings.collectAsState()
    val core by ShellManager.status.collectAsState()
    val maxHz = remember { FeatureEngine.maxRefresh(ctx) }
    val sel = remember(all, pkg) { Prefs.settingsFor(pkg) }
    val current = remember(sel, core.hasRoot) { Profiles.match(sel, maxHz, core.hasRoot) }
    var codeOpen by remember { mutableStateOf(false) }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("PRESET", color = GS.Dim, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(10.dp))
        Row(Modifier.weight(1f).hScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Preset.entries.forEach { p ->
                val on = p == current
                val c = presetColor(p)
                Column(
                    Modifier.widthIn(min = 92.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (on) c.copy(alpha = .16f) else Color.White.copy(alpha = .04f))
                        .border(1.dp, c.copy(alpha = if (on) .9f else .3f), RoundedCornerShape(12.dp))
                        .clickable(enabled = pkg != null) {
                            val g = pkg ?: return@clickable
                            Prefs.putGame(g, Profiles.apply(Prefs.settingsFor(g), p, maxHz, ShellManager.status.value.hasRoot))
                            ctx.toast("{0} preset on • {1}".replace("{0}", com.kyro.game.space.gs.i18n.tr(p.title)).replace("{1}", AppRepo.label(ctx, g)))
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(p.title, color = if (on) c else GS.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(p.sub, color = GS.Faint, fontSize = 9.sp, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        SmallButton("⇄ Code", primary = false, enabled = pkg != null) { codeOpen = true }
    }
    if (codeOpen && pkg != null) ProfileCodeDialog(pkg) { codeOpen = false }
}

/** Copy or share the game's profile code, or paste one to use it on this game. */
@Composable
fun ProfileCodeDialog(pkg: String, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val all by Prefs.gameSettings.collectAsState()
    val code = remember(all, pkg) { Profiles.encode(Prefs.settingsFor(pkg)) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val label = AppRepo.label(ctx, pkg)
    GlassDialog(onDismiss, "Profile code") {
        Text(
            "The features of {0} as a short code. Send it to a friend or keep it to use on another phone. App blocker is not included.".replace("{0}", label),
            color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            code, color = GS.Text, fontSize = 11.sp, fontFamily = FontFamily.Monospace, maxLines = 4, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = .05f)).padding(10.dp),
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
            SmallButton("COPY", primary = false) {
                ctx.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("NOX profile", code))
                ctx.toast("Code copied")
            }
            SmallButton("SHARE") {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, "NOX Game Space profile • $label\n$code")
                ctx.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
        Spacer(Modifier.height(14.dp))
        Divider()
        Spacer(Modifier.height(10.dp))
        Text("Use a code", color = GS.Text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("Paste a code: its features replace the features of {0}.".replace("{0}", label), color = GS.Dim, fontSize = 11.sp, lineHeight = 15.sp)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlassField(input, { input = it; error = null }, "NOX1-…", Modifier.weight(1f), mono = true)
            Spacer(Modifier.width(8.dp))
            SmallButton("PASTE", primary = false) {
                input = clipText(ctx).orEmpty(); error = null
            }
        }
        error?.let { Text(it, color = GS.RedSoft, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)) }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
            SmallButton("CLOSE", primary = false, onClick = onDismiss)
            SmallButton("USE CODE", enabled = input.isNotBlank()) {
                val m = Profiles.decode(input)
                if (m == null || m.isEmpty()) {
                    error = com.kyro.game.space.gs.i18n.tr("This is not a NOX profile code")
                } else {
                    // App blocker stays as it was on this phone.
                    val keep = Prefs.settingsFor(pkg).filterKeys { it == "app_block" }
                    Prefs.putGame(pkg, m + keep)
                    ctx.toast("{0} features set for {1}".replace("{0}", "${m.size}").replace("{1}", label))
                    onDismiss()
                }
            }
        }
    }
}

private fun clipText(ctx: Context): String? = try {
    ctx.getSystemService(ClipboardManager::class.java)?.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString()
} catch (_: Throwable) {
    null
}
