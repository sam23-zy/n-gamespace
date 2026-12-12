package com.kyro.game.space.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.R
import com.kyro.game.space.ui.GameSpaceTab
import com.kyro.game.space.ui.theme.KyroPrimary
import com.kyro.game.space.ui.theme.KyroViolet
import com.kyro.game.space.ui.theme.NoxDisplayFamily

/** Header: NOX emblem (or back button on tool pages), eyebrow label and screen title. */
@Composable
fun HudTopBar(
    title: String,
    showBack: Boolean,
    onBack: () -> Unit,
    titleSize: TextUnit,
    actions: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val tileShape = RoundedCornerShape(15.dp)
        if (showBack) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(tileShape)
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), tileShape)
                    .clickable(onClick = onBack)
                    .testTag("network_optimizer_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .noxGlow(KyroPrimary, 15.dp, 0.8f)
                    .clip(tileShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF3A1A2A), Color(0xFF1A1220))))
                    .border(1.dp, Brush.linearGradient(listOf(KyroPrimary.copy(alpha = 0.8f), KyroViolet.copy(alpha = 0.5f))), tileShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_nox_logo),
                    contentDescription = "NOX",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "NOX GAME SPACE",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.5.sp,
                maxLines = 1
            )
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = NoxDisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = titleSize.value.coerceAtLeast(20f).sp,
                lineHeight = 26.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** Floating pill navigation; the selected tab expands into a gradient chip with its label. */
@Composable
fun HudNavBar(
    selectedTab: GameSpaceTab?,
    labelFor: (GameSpaceTab) -> String,
    onSelect: (GameSpaceTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Color(0xE61A1F28), Color(0xF20E1117))))
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                .padding(6.dp)
                .animateContentSize(spring(stiffness = 500f))
                .testTag("bottom_nav_bar"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameSpaceTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val label = labelFor(tab)
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(CircleShape)
                        .then(
                            if (selected) {
                                Modifier
                                    .background(Brush.horizontalGradient(listOf(KyroViolet.copy(alpha = 0.55f), KyroPrimary.copy(alpha = 0.55f))))
                                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab) })
                        .padding(horizontal = if (selected) 18.dp else 16.dp)
                        .testTag("tab_${tab.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label,
                        tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    AnimatedVisibility(
                        visible = selected,
                        enter = fadeIn() + expandHorizontally(),
                        exit = fadeOut() + shrinkHorizontally()
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
