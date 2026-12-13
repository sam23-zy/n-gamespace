package com.kyro.game.space.gs.ads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.kyro.game.space.ads.AdMobManager

/**
 * Nox's AdMob banner (anchored adaptive size). Shown only after ad consent allows requesting ads,
 * so nothing is loaded before the user answered the consent form.
 */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current) return
    val allowed by RewardAds.adsAllowed.collectAsState()
    if (!allowed) return
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val ctx = LocalContext.current
        val width = maxWidth.value.toInt().coerceAtLeast(320)
        val size = remember(width) { AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, width) }
        val view = remember(width) {
            runCatching {
                AdView(ctx).apply {
                    adUnitId = AdMobManager.currentBannerAdId
                    setAdSize(size)
                    loadAd(AdRequest.Builder().build())
                }
            }.getOrNull()
        } ?: return@BoxWithConstraints
        DisposableEffect(view) { onDispose { view.destroy() } }
        Box(Modifier.fillMaxWidth().height(size.height.dp), contentAlignment = Alignment.Center) {
            AndroidView({ view })
        }
    }
}
