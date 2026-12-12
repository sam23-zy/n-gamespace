package com.kyro.game.space.ui.screens

import com.kyro.game.space.ui.components.EnterGameSpaceHero
import com.kyro.game.space.ui.components.GlassButton
import com.kyro.game.space.ui.components.appear
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import com.kyro.game.space.ui.theme.NoxDisplayFamily
import com.kyro.game.space.ui.components.noxGlow
import com.kyro.game.space.ui.components.GlowButton
import com.kyro.game.space.ui.components.GlassPanel
import com.kyro.game.space.ui.components.HudSectionTitle
import androidx.compose.foundation.lazy.itemsIndexed
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.data.model.ConnectionOverview
import com.kyro.game.space.data.model.DeviceStats
import com.kyro.game.space.data.model.GameItem
import com.kyro.game.space.data.repository.GameSpaceRepository
import com.kyro.game.space.ui.components.AdbCommandDialog
import com.kyro.game.space.ui.components.ConnectionStatusCard
import com.kyro.game.space.ui.components.GameCard
import com.kyro.game.space.ui.components.GameCustomizeDialog
import com.kyro.game.space.ui.components.PerformanceCards
import com.kyro.game.space.ui.components.RequiredPermissionsCard
import kotlinx.coroutines.launch

import com.kyro.game.space.data.model.ExecutionMethod
import com.kyro.game.space.data.model.PlayBoostTier
import com.kyro.game.space.ui.components.ManualAdbPairingDialog
import com.kyro.game.space.ui.components.GameBoostDialog
import com.kyro.game.space.ui.components.PermissionRequiredBanner
import com.kyro.game.space.ui.components.PlayBoostSettingsDialog
import com.kyro.game.space.ui.theme.KyroAccent
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroGreen
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.appStrings
import com.kyro.game.space.ui.theme.rememberResponsiveMetrics
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import com.kyro.game.space.data.energy.NoxEnergyManager
import com.kyro.game.space.ui.components.NoxInsufficientEnergyDialog

@Composable
fun HomeScreen(
    repository: GameSpaceRepository,
    overview: ConnectionOverview,
    stats: DeviceStats,
    homeGames: List<GameItem>,
    isUsageAccessGranted: Boolean,
    isOverlayGranted: Boolean,
    isNotificationGranted: Boolean,
    onRequestNotification: () -> Unit,
    onNavigateToApps: () -> Unit,
    onNavigateToNetworkOptimizer: () -> Unit = {},
    onNavigateToAotCompiler: () -> Unit = {},
    onOpenGameSpace: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val responsive = rememberResponsiveMetrics()
    val strings = appStrings()
    val appLanguage by repository.appLanguage.collectAsState()
    val consoleStrings = remember(appLanguage) { consoleStringsFor(appLanguage) }
    val scope = rememberCoroutineScope()
    val playBoostConfig by repository.playBoostConfig.collectAsState()
    var showTerminalDialog by remember { mutableStateOf(false) }
    var showPairingDialog by remember { mutableStateOf(false) }
    var showPlayBoostSettingsDialog by remember { mutableStateOf(false) }
    var customizingGame by remember { mutableStateOf<GameItem?>(null) }
    var boostingGame by remember { mutableStateOf<GameItem?>(null) }
    var showPermissionBlockedDialog by remember { mutableStateOf<String?>(null) }
    var insufficientEnergyTarget by remember { mutableStateOf<Triple<String, Int, () -> Unit>?>(null) }

    androidx.compose.runtime.LaunchedEffect(overview.method) {
        repository.refreshActiveExecutionMethodStatus()
    }

    androidx.compose.runtime.LaunchedEffect(homeGames) {
        if (homeGames.isNotEmpty()) {
            com.kyro.game.space.util.AppIconCache.preloadIconsAsync(
                context,
                homeGames.map { it.packageName }
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            start = responsive.screenHorizontalPadding,
            end = responsive.screenHorizontalPadding,
            top = 8.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(responsive.sectionSpacing)
    ) {
        // Hero: door into the Game Space console
        item {
            EnterGameSpaceHero(
                cs = consoleStrings,
                gameCount = homeGames.size,
                unlocked = overview.isAnyPermissionActive,
                statusText = if (overview.isAnyPermissionActive) {
                    "${overview.activePermissionName ?: ""} · ${consoleStrings.sessionReady.lowercase()}"
                } else {
                    strings.bannerOnePermRequired
                },
                onEnter = onOpenGameSpace,
                onAddGames = onNavigateToApps,
                modifier = Modifier.appear(0)
            )
        }

        // Section A: Connection Status Card
        item {
            ConnectionStatusCard(
                overview = overview,
                onReconnect = {
                    scope.launch {
                        when (overview.method) {
                            ExecutionMethod.SHIZUKU -> {
                                repository.updateShizukuStatus()
                                val shizuku = repository.connectionState.value.shizuku
                                val msg = when {
                                    shizuku.isPermissionGranted -> strings.toastShizukuActive
                                    shizuku.isRunning -> strings.toastShizukuGrantPrompt
                                    else -> strings.toastShizukuNotRunning
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                            ExecutionMethod.MANUAL_ADB -> {
                                val alive = repository.checkDaemonAndSyncState()
                                val msg = if (alive) {
                                    strings.toastDaemonActive
                                } else {
                                    strings.toastDaemonRefreshed
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                            ExecutionMethod.ROOT -> {
                                val rootInfo = repository.checkRootStatus(triggerPrompt = true)
                                Toast.makeText(context, rootInfo.statusMessage, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                onRequestPermission = {
                    when (overview.method) {
                        ExecutionMethod.MANUAL_ADB -> {
                            showPairingDialog = true
                        }
                        ExecutionMethod.ROOT -> {
                            scope.launch {
                                val rootInfo = repository.requestRootPermission()
                                Toast.makeText(context, rootInfo.statusMessage, Toast.LENGTH_SHORT).show()
                            }
                        }
                        ExecutionMethod.SHIZUKU -> {
                            val status = repository.requestShizukuPermission()
                            when (status) {
                                "ALREADY_GRANTED" -> Toast.makeText(context, strings.toastShizukuActive, Toast.LENGTH_SHORT).show()
                                "REQUESTED" -> Toast.makeText(context, strings.toastShizukuRequesting, Toast.LENGTH_SHORT).show()
                                "OPENED_SHIZUKU" -> Toast.makeText(context, strings.toastShizukuOpenApp, Toast.LENGTH_LONG).show()
                                "NOT_INSTALLED" -> Toast.makeText(context, strings.toastShizukuNotInstalled, Toast.LENGTH_LONG).show()
                                else -> Toast.makeText(context, status, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                onOpenTerminal = {
                    showTerminalDialog = true
                }
            )
        }

        // Section A.1: Prominent Permission Lock Barrier Banner if no permission active
        if (!overview.isAnyPermissionActive) {
            item {
                PermissionRequiredBanner(
                    overview = overview,
                    onConnectShizuku = {
                        val status = repository.requestShizukuPermission()
                        if (status != "ALREADY_GRANTED") {
                            Toast.makeText(context, strings.toastOpeningShizuku, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onPairAdb = { showPairingDialog = true },
                    onRequestRoot = {
                        scope.launch {
                            val rootInfo = repository.requestRootPermission()
                            Toast.makeText(context, rootInfo.statusMessage, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }

        // Section B: Device Performance Cards (Temperature, RAM, Ping)
        item {
            PerformanceCards(
                stats = stats,
                onOpenNetworkOptimizer = onNavigateToNetworkOptimizer
            )
        }

        // Section C: My Games
        item {
            val tierBadgeColor = when (playBoostConfig.tier) {
                PlayBoostTier.ECO_PULSE -> KyroGreen
                PlayBoostTier.VELOCITY_CORE -> KyroCyan
                PlayBoostTier.NOX_OVERDRIVE -> KyroAccent
                PlayBoostTier.CUSTOM -> KyroOrange
            }

            HudSectionTitle(
                text = consoleStrings.gameLibrary,
                accent = KyroCyan,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = "${homeGames.size} ${strings.titlesSuffix}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(10.dp))
                GlassButton(
                    text = consoleStrings.addGame,
                    onClick = onNavigateToApps,
                    icon = Icons.Default.Add,
                    height = 36.dp,
                    tint = KyroCyan,
                    modifier = Modifier.testTag("home_add_game_button")
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            // Play Auto-Boost Settings Button
            GlassPanel(
                corner = 18.dp,
                accent = tierBadgeColor,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                onClick = { showPlayBoostSettingsDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_play_boost_settings_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(tierBadgeColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Boost Settings",
                            tint = tierBadgeColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.playBoostTitle.uppercase(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            maxLines = 1
                        )
                        Text(
                            text = playBoostConfig.tier.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = tierBadgeColor,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (homeGames.isEmpty()) {
            item {
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_games_card"),
                    contentPadding = PaddingValues(28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .noxGlow(KyroCyan, 20.dp, 0.6f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(KyroCyan.copy(alpha = 0.12f))
                                .border(1.dp, KyroCyan.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gamepad,
                                contentDescription = null,
                                tint = KyroCyan,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = strings.emptyGamesTitle,
                            fontFamily = NoxDisplayFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.emptyGamesSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        GlowButton(
                            text = strings.btnBrowseInstalledApps,
                            onClick = onNavigateToApps,
                            icon = Icons.Default.Add,
                            height = 46.dp,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            val library = homeGames.sortedByDescending { it.lastPlayedTimestamp }
            val cardFor: @Composable (GameItem, Boolean, Modifier) -> Unit = { game, featured, mod ->
                GameCard(
                    game = game,
                    featured = featured,
                    modifier = mod,
                    onPlayClick = {
                        if (!overview.isAnyPermissionActive) {
                            showPermissionBlockedDialog = strings.permBlockedPlayMsg
                        } else {
                            boostingGame = game
                        }
                    },
                    onCustomizeClick = {
                        if (!overview.isAnyPermissionActive) {
                            showPermissionBlockedDialog = strings.permBlockedTuneMsg
                        } else {
                            customizingGame = game
                        }
                    },
                    onRemoveClick = {
                        scope.launch {
                            repository.setAddedToHome(game.packageName, false)
                            Toast.makeText(context, "${strings.toastRemovedFromHomePrefix} ${game.appName}", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
            item(key = library.first().packageName, contentType = "home_game_featured") {
                cardFor(library.first(), true, Modifier.appear(1))
            }
            val rest = library.drop(1)
            if (responsive.isExpandedWidth) {
                itemsIndexed(
                    items = rest.chunked(2),
                    key = { _, row -> row.joinToString("|") { it.packageName } },
                    contentType = { _, _ -> "home_game_row" }
                ) { index, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(responsive.sectionSpacing)) {
                        row.forEach { game -> cardFor(game, false, Modifier.weight(1f).appear(index + 2)) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                itemsIndexed(
                    items = rest,
                    key = { _, game -> game.packageName },
                    contentType = { _, _ -> "home_game_card" }
                ) { index, game ->
                    cardFor(game, false, Modifier.appear(index + 2))
                }
            }
        }

        // Section D: Required Permissions
        item {
            val isSelectedExecMethodGranted = when (overview.method) {
                ExecutionMethod.SHIZUKU -> overview.shizuku.isPermissionGranted
                ExecutionMethod.MANUAL_ADB -> overview.manualAdb.isDaemonInjected || overview.manualAdb.isConnected
                ExecutionMethod.ROOT -> overview.root.isRootGranted
            }
            RequiredPermissionsCard(
                isShizukuGranted = isSelectedExecMethodGranted,
                isUsageAccessGranted = isUsageAccessGranted,
                isOverlayGranted = isOverlayGranted,
                isNotificationGranted = isNotificationGranted,
                executionMethod = overview.method,
                onRequestShizuku = {
                    when (overview.method) {
                        ExecutionMethod.MANUAL_ADB -> {
                            showPairingDialog = true
                        }
                        ExecutionMethod.ROOT -> {
                            scope.launch {
                                val rootInfo = repository.requestRootPermission()
                                Toast.makeText(context, rootInfo.statusMessage, Toast.LENGTH_SHORT).show()
                            }
                        }
                        ExecutionMethod.SHIZUKU -> {
                            val status = repository.requestShizukuPermission()
                            when (status) {
                                "ALREADY_GRANTED" -> Toast.makeText(context, strings.toastShizukuActive, Toast.LENGTH_SHORT).show()
                                "REQUESTED" -> Toast.makeText(context, strings.toastShizukuRequesting, Toast.LENGTH_SHORT).show()
                                "OPENED_SHIZUKU" -> Toast.makeText(context, strings.toastShizukuOpenApp, Toast.LENGTH_LONG).show()
                                "NOT_INSTALLED" -> Toast.makeText(context, strings.toastShizukuNotInstalled, Toast.LENGTH_LONG).show()
                                else -> Toast.makeText(context, status, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                onRequestNotification = onRequestNotification
            )
        }
    }

    if (showPairingDialog) {
        ManualAdbPairingDialog(
            manualAdbInfo = overview.manualAdb,
            onPair = { h, p, c -> repository.pairManualAdb(h, p, c) },
            onConnect = { h, p -> repository.connectManualAdb(h, p) },
            onInjectDaemon = { repository.injectManualAdbDaemon() },
            onStartAutoScan = { notif -> repository.startWirelessAdbScan(notif) },
            onDisconnect = { repository.disconnectManualAdb() },
            onDismiss = { showPairingDialog = false }
        )
    }

    if (showTerminalDialog) {
        AdbCommandDialog(
            onDismiss = { showTerminalDialog = false },
            onExecute = { cmd -> repository.executeCommand(cmd) },
            executorName = overview.method.name
        )
    }

    customizingGame?.let { targetGame ->
        // Keep up-to-date with latest config from homeGames if available
        val liveGame = homeGames.firstOrNull { it.packageName == targetGame.packageName } ?: targetGame
        GameCustomizeDialog(
            game = liveGame,
            onDismiss = { customizingGame = null },
            onSaveConfig = { newConfig ->
                if (!NoxEnergyManager.hasEnergy(context, NoxEnergyManager.COST_GAME_TUNE)) {
                    insufficientEnergyTarget = Triple("Game Tune (${liveGame.appName})", NoxEnergyManager.COST_GAME_TUNE) {
                        if (NoxEnergyManager.consumeEnergy(context, NoxEnergyManager.COST_GAME_TUNE)) {
                            customizingGame = null
                            scope.launch {
                                val res = repository.saveAndApplyGameConfig(liveGame.packageName, newConfig)
                                val msg = res.getOrElse { "Saved profile for ${liveGame.appName}" }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } else {
                    if (NoxEnergyManager.consumeEnergy(context, NoxEnergyManager.COST_GAME_TUNE)) {
                        customizingGame = null
                        scope.launch {
                            val res = repository.saveAndApplyGameConfig(liveGame.packageName, newConfig)
                            val msg = res.getOrElse { "Saved profile for ${liveGame.appName}" }
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )
    }

    boostingGame?.let { targetGame ->
        GameBoostDialog(
            game = targetGame,
            repository = repository,
            onDismiss = { boostingGame = null }
        )
    }

    showPermissionBlockedDialog?.let { message ->
        AlertDialog(
            onDismissRequest = { showPermissionBlockedDialog = null },
            containerColor = Color(0xFF181D26),
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = KyroOrange
                    )
                    Text(
                        text = strings.permRequiredTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            text = {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFDCE1E8),
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPermissionBlockedDialog = null
                        val status = repository.requestShizukuPermission()
                        if (status != "ALREADY_GRANTED") {
                            Toast.makeText(context, strings.toastOpeningShizuku, Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KyroCyan,
                        contentColor = Color(0xFF0F1D2A)
                    )
                ) {
                    Text(strings.btnConnectShizuku, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionBlockedDialog = null }) {
                    Text(strings.btnClose, color = Color(0xFF98A2AF))
                }
            }
        )
    }

    if (showPlayBoostSettingsDialog) {
        PlayBoostSettingsDialog(
            initialConfig = playBoostConfig,
            onSaveConfig = { newCfg ->
                repository.savePlayBoostConfig(newCfg)
            },
            onRestoreDefaults = {
                scope.launch {
                    val res = repository.restorePlayBoostSystemDefaults()
                    val msg = res.getOrElse { it.message ?: "Failed to restore defaults" }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showPlayBoostSettingsDialog = false }
        )
    }

    insufficientEnergyTarget?.let { (featureName, cost, onProceed) ->
        NoxInsufficientEnergyDialog(
            featureName = featureName,
            requiredCost = cost,
            onDismiss = { insufficientEnergyTarget = null },
            onEnergyGranted = {
                insufficientEnergyTarget = null
                onProceed()
            }
        )
    }
}
