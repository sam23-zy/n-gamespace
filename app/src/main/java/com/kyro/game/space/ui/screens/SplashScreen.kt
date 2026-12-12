package com.kyro.game.space.ui.screens

import com.kyro.game.space.ui.theme.NoxDisplayFamily

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.res.painterResource
import com.kyro.game.space.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.data.model.ConnectionOverview
import com.kyro.game.space.ui.components.HudBadge
import com.kyro.game.space.ui.components.HudProgressBar
import com.kyro.game.space.ui.components.NoxSpaceBackground
import com.kyro.game.space.ui.components.noxGlow
import com.kyro.game.space.ui.components.rememberMotionEnabled
import com.kyro.game.space.ui.theme.KyroAccent
import com.kyro.game.space.ui.theme.KyroGlass
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.KyroViolet
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroGreen
import com.kyro.game.space.ui.theme.KyroPrimary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    overview: ConnectionOverview,
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var statusText by remember { mutableStateOf("Initializing NOX Core Engine...") }
    var progressStep by remember { mutableStateOf(0.15f) }

    val animatedProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = progressStep,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    LaunchedEffect(Unit) {
        delay(600)
        statusText = "Initializing NOX Core Engine & Hardware HAL..."
        progressStep = 0.25f
        delay(750)
        statusText = "Checking Shizuku • Wireless ADB • Root..."
        progressStep = 0.55f
        delay(750)
        statusText = "Probing GPU & ANGLE Vulkan subsystem..."
        progressStep = 0.80f
        delay(650)
        statusText = if (overview.isAnyPermissionActive) {
            "Permission Verified: ${overview.activePermissionName} Ready"
        } else {
            "Ready • Execution Backend Required"
        }
        progressStep = 1.0f
        delay(600)
        onSplashFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        NoxSpaceBackground()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            // Emblem: glowing logo tile inside a gradient ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(124.dp)
                    .noxGlow(KyroPrimary, 62.dp, 0.55f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(KyroPrimary.copy(alpha = 0.28f), KyroGlass)
                            )
                        )
                        .border(
                            2.dp,
                            Brush.sweepGradient(listOf(KyroViolet, KyroPrimary, KyroOrange, KyroViolet)),
                            CircleShape
                        )
                )

                // NOX Official Emblem Logo
                Image(
                    painter = painterResource(id = R.drawable.ic_nox_logo),
                    contentDescription = "NOX - Game Space",
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "NOX",
                fontFamily = NoxDisplayFamily,
                fontWeight = FontWeight.Black,
                fontSize = 44.sp,
                letterSpacing = 10.sp,
                color = Color.White
            )
            Text(
                text = "GAME SPACE",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 6.sp,
                color = KyroAccent
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Tactical performance & game booster",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Progress bar
            HudProgressBar(
                progress = animatedProgress,
                height = 6.dp,
                modifier = Modifier.fillMaxWidth(0.7f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "LOADING  ${(animatedProgress * 100).toInt()}%",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                color = KyroOrange
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Status Ticker
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (rememberMotionEnabled()) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 1.5.dp,
                        color = KyroAccent
                    )
                } else {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(KyroAccent)
                    )
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tech feature pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudBadge(text = "Shizuku", color = KyroCyan, icon = Icons.Default.Bolt)
                HudBadge(text = "Wireless ADB", color = KyroViolet, icon = Icons.Default.Memory)
                HudBadge(text = "Root (su)", color = KyroOrange, icon = Icons.Default.Security)
            }
        }
    }
}
