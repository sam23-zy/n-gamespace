package com.kyro.game.space.ui.screens

import android.content.Context
import android.os.PowerManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.R
import com.kyro.game.space.data.energy.NoxEnergyManager
import com.kyro.game.space.data.model.ConnectionOverview
import com.kyro.game.space.data.model.DeviceStats
import com.kyro.game.space.data.model.GameApiTarget
import com.kyro.game.space.data.model.GameCustomConfig
import com.kyro.game.space.data.model.GameItem
import com.kyro.game.space.data.model.GameOptimizationMode
import com.kyro.game.space.data.model.formatDownscaleClean
import com.kyro.game.space.data.repository.GameSpaceRepository
import com.kyro.game.space.ui.ToolSubScreen
import com.kyro.game.space.ui.components.ChamferShape
import com.kyro.game.space.ui.components.DottedSlider
import com.kyro.game.space.ui.components.GameBoostDialog
import com.kyro.game.space.ui.components.GlassButton
import com.kyro.game.space.ui.components.GlassPanel
import com.kyro.game.space.ui.components.GlowButton
import com.kyro.game.space.ui.components.HudBadge
import com.kyro.game.space.ui.components.HudMetricTile
import com.kyro.game.space.ui.components.HudProgressBar
import com.kyro.game.space.ui.components.NoxEnergyBadge
import com.kyro.game.space.ui.components.NoxInsufficientEnergyDialog
import com.kyro.game.space.ui.components.NoxLineChart
import com.kyro.game.space.ui.components.NoxSegmented
import com.kyro.game.space.ui.components.NoxSpaceBackground
import com.kyro.game.space.ui.components.animatedInt
import com.kyro.game.space.ui.components.appear
import com.kyro.game.space.ui.components.diagonalStripes
import com.kyro.game.space.ui.components.getDeviceSupportedFpsLimits
import com.kyro.game.space.ui.components.hudBrackets
import com.kyro.game.space.ui.components.pressScale
import com.kyro.game.space.ui.components.rememberMotionEnabled
import com.kyro.game.space.ui.theme.KyroAccent
import com.kyro.game.space.ui.theme.KyroBackground
import com.kyro.game.space.ui.theme.KyroCyan
import com.kyro.game.space.ui.theme.KyroGreen
import com.kyro.game.space.ui.theme.KyroOrange
import com.kyro.game.space.ui.theme.KyroPrimary
import com.kyro.game.space.ui.theme.KyroRedDeep
import com.kyro.game.space.ui.theme.KyroViolet
import com.kyro.game.space.ui.theme.NoxDisplayFamily
import com.kyro.game.space.ui.theme.appStrings
import com.kyro.game.space.util.AppIconCache
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Game Space console: the in-app "gaming room". A side rail (landscape / tablets) or a top tab
 * strip (portrait phones) switches between Games, Performance, Battery and Tuning.
 */

enum class ConsolePage(val icon: ImageVector, val color: Color) {
    GAMES(Icons.Default.SportsEsports, KyroAccent),
    PERFORMANCE(Icons.Default.Speed, KyroCyan),
    BATTERY(Icons.Default.BatteryChargingFull, KyroGreen),
    TUNING(Icons.Default.Tune, KyroViolet)
}

private fun ConsoleStrings.labelOf(page: ConsolePage) = when (page) {
    ConsolePage.GAMES -> tabGames
    ConsolePage.PERFORMANCE -> performance
    ConsolePage.BATTERY -> battery
    ConsolePage.TUNING -> tuning
}

/** Rolling history of the live metrics while the console is open. */
class ConsoleHistory {
    val cpuTemp: SnapshotStateList<Float> = mutableStateListOf()
    val ram: SnapshotStateList<Float> = mutableStateListOf()
    val ping: SnapshotStateList<Float> = mutableStateListOf()
    val batteryTemp: SnapshotStateList<Float> = mutableStateListOf()
    /** Battery temperatures for the whole session (not trimmed to 60). */
    val sessionBatteryTemps: SnapshotStateList<Float> = mutableStateListOf()

    fun add(s: DeviceStats) {
        fun push(list: MutableList<Float>, v: Float?) {
            if (v == null) return
            list.add(v)
            if (list.size > 60) list.removeAt(0)
        }
        push(cpuTemp, s.cpuTempC)
        if (s.totalRamMb > 0) push(ram, s.ramUsagePercent.toFloat())
        push(ping, s.pingMs?.toFloat())
        push(batteryTemp, s.batteryTempC)
        s.batteryTempC?.let {
            sessionBatteryTemps.add(it)
            if (sessionBatteryTemps.size > 3600) sessionBatteryTemps.removeAt(0)
        }
    }
}

@Composable
fun GameSpaceConsole(
    repository: GameSpaceRepository,
    overview: ConnectionOverview,
    stats: DeviceStats,
    homeGames: List<GameItem>,
    onExit: () -> Unit,
    onOpenTool: (ToolSubScreen) -> Unit,
    onAddGames: () -> Unit,
    onOpenEnergy: () -> Unit,
    modifier: Modifier = Modifier,
    startPage: ConsolePage = ConsolePage.GAMES
) {
    val context = LocalContext.current
    val language by repository.appLanguage.collectAsState()
    val cs = remember(language) { consoleStringsFor(language) }
    val strings = appStrings()
    val scope = rememberCoroutineScope()

    var page by rememberSaveable { mutableStateOf(startPage) }
    var selectedPkg by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = homeGames.firstOrNull { it.packageName == selectedPkg }
        ?: homeGames.maxByOrNull { it.lastPlayedTimestamp }
    var boostingGame by remember { mutableStateOf<GameItem?>(null) }
    var blockedMessage by remember { mutableStateOf<String?>(null) }
    var energyTarget by remember { mutableStateOf<Triple<String, Int, () -> Unit>?>(null) }
    val history = remember { ConsoleHistory() }

    LaunchedEffect(stats) { history.add(stats) }
    BackHandler(onBack = onExit)

    fun play(game: GameItem?) {
        when {
            game == null -> Toast.makeText(context, cs.noGames, Toast.LENGTH_SHORT).show()
            !overview.isAnyPermissionActive -> blockedMessage = strings.permBlockedPlayMsg
            else -> boostingGame = game
        }
    }

    fun applyConfig(game: GameItem, config: GameCustomConfig) {
        if (!overview.isAnyPermissionActive) {
            blockedMessage = strings.permBlockedTuneMsg
            return
        }
        val run = {
            if (NoxEnergyManager.consumeEnergy(context, NoxEnergyManager.COST_GAME_TUNE)) {
                scope.launch {
                    val res = repository.saveAndApplyGameConfig(game.packageName, config)
                    Toast.makeText(context, res.getOrElse { "Saved profile for ${game.appName}" }, Toast.LENGTH_SHORT).show()
                }
            }
        }
        if (NoxEnergyManager.hasEnergy(context, NoxEnergyManager.COST_GAME_TUNE)) {
            run()
        } else {
            energyTarget = Triple("Game Tune (${game.appName})", NoxEnergyManager.COST_GAME_TUNE) { run() }
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(KyroBackground)
            .testTag("game_space_console")
    ) {
        NoxSpaceBackground()
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val wide = maxWidth >= 600.dp || maxWidth > maxHeight
            val compactHeight = maxHeight < 420.dp
            if (wide) {
                Row(Modifier.fillMaxSize()) {
                    ConsoleRail(page, cs, onPage = { page = it }, onExit = onExit)
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(start = 6.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
                    ) {
                        ConsolePages(
                            page, true, compactHeight, cs, repository, overview, stats, history, homeGames, selected,
                            onSelect = { selectedPkg = it }, onPlay = ::play, onApply = ::applyConfig,
                            onOpenTool = onOpenTool, onAddGames = onAddGames, onOpenEnergy = onOpenEnergy,
                            onPage = { page = it }
                        )
                    }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    ConsoleTopTabs(page, cs, onPage = { page = it }, onExit = onExit)
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        ConsolePages(
                            page, false, false, cs, repository, overview, stats, history, homeGames, selected,
                            onSelect = { selectedPkg = it }, onPlay = ::play, onApply = ::applyConfig,
                            onOpenTool = onOpenTool, onAddGames = onAddGames, onOpenEnergy = onOpenEnergy,
                            onPage = { page = it }
                        )
                    }
                }
            }
        }
    }

    boostingGame?.let { game ->
        GameBoostDialog(game = game, repository = repository, onDismiss = { boostingGame = null })
    }
    blockedMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { blockedMessage = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text(strings.permRequiredTitle, fontWeight = FontWeight.Bold) },
            text = { Text(msg, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = {
                    blockedMessage = null
                    repository.requestShizukuPermission()
                }) { Text(strings.btnConnectShizuku, color = KyroCyan, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { blockedMessage = null }) { Text(strings.btnClose) }
            }
        )
    }
    energyTarget?.let { (name, cost, proceed) ->
        NoxInsufficientEnergyDialog(
            featureName = name,
            requiredCost = cost,
            onDismiss = { energyTarget = null },
            onEnergyGranted = {
                energyTarget = null
                proceed()
            }
        )
    }
}

@Composable
private fun ConsolePages(
    page: ConsolePage,
    wide: Boolean,
    compact: Boolean,
    cs: ConsoleStrings,
    repository: GameSpaceRepository,
    overview: ConnectionOverview,
    stats: DeviceStats,
    history: ConsoleHistory,
    games: List<GameItem>,
    selected: GameItem?,
    onSelect: (String) -> Unit,
    onPlay: (GameItem?) -> Unit,
    onApply: (GameItem, GameCustomConfig) -> Unit,
    onOpenTool: (ToolSubScreen) -> Unit,
    onAddGames: () -> Unit,
    onOpenEnergy: () -> Unit,
    onPage: (ConsolePage) -> Unit
) {
    val motion = rememberMotionEnabled()
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            val dir = if (targetState.ordinal > initialState.ordinal) 1 else -1
            if (!motion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                (slideInVertically(tween(340, easing = FastOutSlowInEasing)) { dir * it / 10 } + fadeIn(tween(260))) togetherWith
                    (slideOutVertically(tween(220)) { -dir * it / 14 } + fadeOut(tween(160)))
            }
        },
        label = "console_page"
    ) { p ->
        when (p) {
            ConsolePage.GAMES -> GamesPage(
                wide, compact, cs, repository, overview, stats, games, selected,
                onSelect, onPlay, onOpenTool, onAddGames, onOpenEnergy, onTune = { onPage(ConsolePage.TUNING) }
            )
            ConsolePage.PERFORMANCE -> PerformancePage(wide, cs, repository, overview, stats, history, onOpenTool)
            ConsolePage.BATTERY -> BatteryPage(wide, cs, repository, overview, stats, history)
            ConsolePage.TUNING -> TuningPage(wide, cs, games, selected, onSelect, onApply, onOpenTool, repository)
        }
    }
}

// ───────────────────────────── Navigation ─────────────────────────────

@Composable
private fun ConsoleRail(page: ConsolePage, cs: ConsoleStrings, onPage: (ConsolePage) -> Unit, onExit: () -> Unit) {
    Column(
        Modifier
            .fillMaxHeight()
            .width(76.dp)
            .background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.15f))))
            .drawBehind {
                drawLine(Color.White.copy(alpha = 0.07f), Offset(size.width - 0.5f, 0f), Offset(size.width - 0.5f, size.height), 1f)
            }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ConsoleLogo()
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ConsolePage.entries.forEach { p ->
                val sel = p == page
                val bar by animateDpAsState(if (sel) 22.dp else 0.dp, spring(dampingRatio = 0.6f, stiffness = 400f), label = "rail_bar")
                val bg by animateColorAsState(if (sel) p.color.copy(alpha = 0.16f) else Color.Transparent, label = "rail_bg")
                val tint by animateColorAsState(if (sel) p.color else Color.White.copy(alpha = 0.55f), label = "rail_tint")
                val sc by animateFloatAsState(if (sel) 1.12f else 1f, spring(dampingRatio = 0.5f, stiffness = 500f), label = "rail_sc")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .width(3.dp)
                            .height(bar)
                            .clip(RoundedCornerShape(2.dp))
                            .background(p.color)
                    )
                    Spacer(Modifier.width(7.dp))
                    Box(
                        Modifier
                            .size(width = 50.dp, height = 44.dp)
                            .clip(ChamferShape(cut = 9.dp, radius = 12.dp))
                            .background(bg)
                            .testTag("console_tab_${p.name.lowercase()}")
                            .selectable(selected = sel, role = Role.Tab, onClick = { onPage(p) }),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            p.icon,
                            contentDescription = cs.labelOf(p),
                            tint = tint,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer { scaleX = sc; scaleY = sc }
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        ExitButton(cs, onExit)
    }
}

@Composable
private fun ConsoleTopTabs(page: ConsolePage, cs: ConsoleStrings, onPage: (ConsolePage) -> Unit, onExit: () -> Unit) {
    Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ConsoleLogo()
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(cs.kicker, color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                Text(
                    cs.labelOf(page),
                    color = Color.White,
                    fontFamily = NoxDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    maxLines = 1
                )
            }
            ExitButton(cs, onExit)
        }
        Spacer(Modifier.height(10.dp))
        NoxSegmented(
            options = ConsolePage.entries,
            selected = page,
            onSelect = onPage,
            label = { cs.labelOf(it) },
            accent = page.color.copy(alpha = 0.9f),
            modifier = Modifier.fillMaxWidth(),
            tagPrefix = "console_tab_index",
            fontSize = 11.5.sp
        )
    }
}

@Composable
private fun ConsoleLogo() {
    Box(
        Modifier
            .size(44.dp)
            .clip(ChamferShape(cut = 10.dp, radius = 12.dp))
            .background(Brush.linearGradient(listOf(KyroViolet.copy(alpha = 0.35f), KyroPrimary.copy(alpha = 0.35f))))
            .border(1.dp, Color.White.copy(alpha = 0.15f), ChamferShape(cut = 10.dp, radius = 12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painterResource(R.drawable.ic_nox_logo),
            contentDescription = null,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun ExitButton(cs: ConsoleStrings, onExit: () -> Unit) {
    Box(
        Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .testTag("console_exit_button")
            .clickable(onClick = onExit),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.PowerSettingsNew, contentDescription = cs.exit, tint = Color.White, modifier = Modifier.size(21.dp))
    }
}

@Composable
private fun PageHeader(cs: ConsoleStrings, title: String, wide: Boolean, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (wide) {
            Column(Modifier.weight(1f)) {
                Text(cs.kicker, color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
                Text(title, color = Color.White, fontFamily = NoxDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, maxLines = 1)
            }
        } else {
            Spacer(Modifier.weight(1f))
        }
        trailing()
    }
}

@Composable
private fun ConsoleClock() {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000)
        }
    }
    Text(
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
        color = Color.White,
        fontFamily = NoxDisplayFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp
    )
}

// ───────────────────────────── Games ─────────────────────────────

@Composable
private fun GamesPage(
    wide: Boolean,
    compact: Boolean,
    cs: ConsoleStrings,
    repository: GameSpaceRepository,
    overview: ConnectionOverview,
    stats: DeviceStats,
    games: List<GameItem>,
    selected: GameItem?,
    onSelect: (String) -> Unit,
    onPlay: (GameItem?) -> Unit,
    onOpenTool: (ToolSubScreen) -> Unit,
    onAddGames: () -> Unit,
    onOpenEnergy: () -> Unit,
    onTune: () -> Unit
) {
    val strings = appStrings()
    val btnH = if (compact) 46.dp else 54.dp
    Column(Modifier.fillMaxSize()) {
        PageHeader(cs, cs.selectGame, wide) {
            NoxEnergyBadge(onClick = onOpenEnergy)
            if (wide) {
                Spacer(Modifier.width(14.dp))
                ConsoleClock()
            }
        }
        Spacer(Modifier.height(if (compact) 8.dp else 12.dp))

        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val cardW = (maxHeight * 1.0f).coerceAtMost(maxWidth * 0.5f)
            if (!wide) {
                androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                    columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(games, key = { it.packageName }) { game ->
                        GameCover(
                            game = game,
                            selected = game.packageName == selected?.packageName,
                            subtitle = if (game.totalPlaytimeMs > 0) "⏱ ${game.formattedPlaytime}" else cs.notPlayed,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.82f)
                                .appear(games.indexOf(game)),
                            onClick = { onSelect(game.packageName) }
                        )
                    }
                    item(key = "add") {
                        AddGameTile(cs, Modifier.fillMaxWidth().aspectRatio(0.82f), onAddGames)
                    }
                }
                return@BoxWithConstraints
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(games, key = { it.packageName }) { game ->
                    GameCover(
                        game = game,
                        selected = game.packageName == selected?.packageName,
                        subtitle = if (game.totalPlaytimeMs > 0) "⏱ ${game.formattedPlaytime}" else cs.notPlayed,
                        modifier = Modifier
                            .width(cardW)
                            .fillMaxHeight()
                            .appear(games.indexOf(game)),
                        onClick = { onSelect(game.packageName) }
                    )
                }
                item {
                    AddGameTile(cs, Modifier.width(if (games.isEmpty()) cardW else 120.dp).fillMaxHeight(), onAddGames)
                }
            }
        }

        Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
        GamesActionPanel(wide, compact, btnH, cs, repository, overview, stats, selected, onPlay, onOpenTool, onTune)
    }
}

@Composable
private fun AddGameTile(cs: ConsoleStrings, modifier: Modifier, onAddGames: () -> Unit) {
    val shape = ChamferShape(cut = 16.dp, radius = 20.dp)
    Box(
        modifier
            .background(KyroCyan.copy(alpha = 0.05f))
            .diagonalStripes(KyroCyan.copy(alpha = 0.05f), spacing = 14.dp)
            .border(1.dp, KyroCyan.copy(alpha = 0.4f), shape)
            .testTag("console_add_game")
            .clickable(onClick = onAddGames),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Add, null, tint = KyroCyan, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(4.dp))
            Text(cs.addGame, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun GamesActionPanel(
    wide: Boolean,
    compact: Boolean,
    btnH: Dp,
    cs: ConsoleStrings,
    repository: GameSpaceRepository,
    overview: ConnectionOverview,
    stats: DeviceStats,
    selected: GameItem?,
    onPlay: (GameItem?) -> Unit,
    onOpenTool: (ToolSubScreen) -> Unit,
    onTune: () -> Unit
) {
    val strings = appStrings()
        GlassPanel(
            modifier = Modifier.fillMaxWidth(),
            corner = 20.dp,
            cut = 14.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = if (compact) 8.dp else 12.dp)
        ) {
            val stripStats: @Composable () -> Unit = {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val t = stats.cpuTempC ?: stats.batteryTempC
                    StripStat("TEMP", t?.let { String.format(Locale.US, "%.1f°C", it) } ?: "--", tempColor(t))
                    StripStat("RAM", if (stats.totalRamMb > 0) "${animatedInt(stats.ramUsagePercent)}%" else "--", KyroCyan)
                    StripStat(
                        "PING",
                        stats.pingMs?.let { "${animatedInt(it)} ms" } ?: "--",
                        when {
                            stats.pingMs == null -> Color.White
                            stats.pingMs < 60 -> KyroGreen
                            stats.pingMs < 120 -> KyroOrange
                            else -> KyroAccent
                        }
                    )
                    StripStat("BATTERY", "${stats.batteryLevel}%", if (stats.batteryLevel <= 15) KyroAccent else KyroGreen, last = true)
                }
            }
            val lightTexture: @Composable (Modifier) -> Unit = { mod ->
                LightTextureChip(
                    cs,
                    height = btnH,
                    modifier = mod,
                    onClick = {
                        selected?.let { repository.selectTextureTargetPackage(it.packageName) }
                        onOpenTool(ToolSubScreen.TEXTURE_TUNER)
                    }
                )
            }
            val tune: @Composable (Modifier) -> Unit = { mod ->
                GlassButton(
                    text = strings.btnTune,
                    onClick = onTune,
                    icon = Icons.Default.Tune,
                    height = btnH,
                    modifier = mod.testTag("console_tune_button")
                )
            }
            val play: @Composable (Modifier) -> Unit = { mod ->
                if (!overview.isAnyPermissionActive) {
                    GlowButton(
                        text = cs.setupCore,
                        onClick = { onPlay(selected) },
                        height = btnH,
                        modifier = mod.testTag("console_play_button")
                    )
                } else {
                    GlowButton(
                        text = selected?.appName?.take(16) ?: strings.btnPlay,
                        sub = selected?.formattedConfigSummary?.replace(" • ", " · "),
                        icon = Icons.Default.PlayArrow,
                        onClick = { onPlay(selected) },
                        enabled = selected != null,
                        height = btnH,
                        modifier = mod.testTag("console_play_button")
                    )
                }
            }
            val actions: @Composable () -> Unit = {
                lightTexture(Modifier)
                Spacer(Modifier.width(10.dp))
                tune(Modifier)
                Spacer(Modifier.width(10.dp))
                play(Modifier)
            }
            if (wide) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { stripStats() }
                    Spacer(Modifier.width(10.dp))
                    actions()
                }
            } else {
                stripStats()
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    lightTexture(Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    tune(Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                play(Modifier.fillMaxWidth())
            }
        }
}

@Composable
private fun GameCover(
    game: GameItem,
    selected: Boolean,
    subtitle: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val icon = remember(game.packageName) { AppIconCache.getIcon(context, game.packageName)?.asImageBitmap() }
    val shape = ChamferShape(cut = 18.dp, radius = 22.dp)
    val source = remember { MutableInteractionSource() }
    val border by animateColorAsState(if (selected) KyroPrimary else Color.White.copy(alpha = 0.08f), label = "cover_border")
    Box(
        modifier
            .pressScale(source)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF3A0E16), Color(0xFF14070B))))
            .border(if (selected) 2.dp else 1.dp, border, shape)
            .then(if (selected) Modifier.hudBrackets(KyroAccent.copy(alpha = 0.9f), length = 16.dp, inset = 8.dp) else Modifier)
            .testTag("console_game_${game.packageName}")
            .clickable(interactionSource = source, indication = null, onClick = onClick)
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.32f,
                filterQuality = FilterQuality.Low,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))))
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Image(icon, contentDescription = game.appName, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Default.VideogameAsset, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(game.appName, color = Color.White, fontFamily = NoxDisplayFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (selected) {
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(KyroPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StripStat(label: String, value: String, color: Color, last: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.padding(horizontal = 10.dp)) {
            Text(label, color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            Text(value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1)
        }
        if (!last) {
            Box(
                Modifier
                    .width(1.dp)
                    .height(30.dp)
                    .background(Color.White.copy(alpha = 0.08f))
            )
        }
    }
}

@Composable
private fun LightTextureChip(cs: ConsoleStrings, height: Dp, modifier: Modifier, onClick: () -> Unit) {
    val shape = ChamferShape(cut = 10.dp, radius = 14.dp)
    Row(
        modifier
            .height(height)
            .clip(shape)
            .background(KyroViolet.copy(alpha = 0.08f))
            .border(1.dp, KyroViolet.copy(alpha = 0.5f), shape)
            .testTag("console_light_texture")
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Layers, null, tint = KyroViolet, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(appStrings().toolTextureTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(cs.lightTextureSub, color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp, maxLines = 1)
        }
    }
}

private fun tempColor(t: Float?): Color = when {
    t == null -> Color.White
    t >= 45f -> KyroAccent
    t >= 40f -> KyroOrange
    else -> KyroGreen
}

@Composable
private fun TempChip(cs: ConsoleStrings, t: Float?) {
    val c = tempColor(t)
    val label = when {
        t == null -> "--"
        t >= 45f -> cs.tempHot
        t >= 40f -> cs.tempWarm
        else -> cs.tempNormal
    }
    Row(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, c.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Thermostat, null, tint = c, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(t?.let { String.format(Locale.US, "%.0f°C ", it) } ?: "", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(label, color = c, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

/** Two panels side by side on wide screens, stacked (scrollable) on phones in portrait. */
@Composable
private fun SplitPanels(
    wide: Boolean,
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit
) {
    if (wide) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            first(
                Modifier
                    .weight(0.6f)
                    .fillMaxHeight()
            )
            second(
                Modifier
                    .weight(0.4f)
                    .fillMaxHeight()
            )
        }
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            first(Modifier.fillMaxWidth())
            second(Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ───────────────────────────── Performance ─────────────────────────────

@Composable
private fun PerformancePage(
    wide: Boolean,
    cs: ConsoleStrings,
    repository: GameSpaceRepository,
    overview: ConnectionOverview,
    stats: DeviceStats,
    history: ConsoleHistory,
    onOpenTool: (ToolSubScreen) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var metric by rememberSaveable { mutableStateOf("CPU") }
    var clearing by remember { mutableStateOf(false) }
    var lastResult by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        PageHeader(cs, cs.performance, wide) { TempChip(cs, stats.cpuTempC ?: stats.batteryTempC) }
        Spacer(Modifier.height(12.dp))
        SplitPanels(
            wide,
            first = { mod ->
                GlassPanel(modifier = mod.appear(0), corner = 22.dp, cut = 16.dp) {
                    val tiles: List<@Composable (Modifier) -> Unit> = listOf(
                        { m -> HudMetricTile(cs.cpuTemp, stats.cpuTempC?.let { String.format(Locale.US, "%.1f°", it) } ?: "--", KyroAccent, m, metric == "CPU") { metric = "CPU" } },
                        { m -> HudMetricTile("RAM", if (stats.totalRamMb > 0) "${animatedInt(stats.ramUsagePercent)}%" else "--", KyroCyan, m, metric == "RAM") { metric = "RAM" } },
                        { m -> HudMetricTile("Ping", stats.pingMs?.let { "${animatedInt(it)}ms" } ?: "--", KyroGreen, m, metric == "PING") { metric = "PING" } },
                        { m -> HudMetricTile(cs.batteryTemp, stats.batteryTempC?.let { String.format(Locale.US, "%.1f°", it) } ?: "--", KyroViolet, m, metric == "BAT") { metric = "BAT" } }
                    )
                    (if (wide) listOf(tiles) else tiles.chunked(2)).forEachIndexed { r, rowTiles ->
                        if (r > 0) Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowTiles.forEach { tile -> tile(Modifier.weight(1f)) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val (list, max, color) = when (metric) {
                        "RAM" -> Triple(history.ram, 100f, KyroCyan)
                        "PING" -> Triple(history.ping, (history.ping.maxOrNull() ?: 100f).coerceAtLeast(100f), KyroGreen)
                        "BAT" -> Triple(history.batteryTemp, 60f, KyroViolet)
                        else -> Triple(history.cpuTemp, 100f, KyroAccent)
                    }
                    Box(
                        Modifier
                            .then(if (wide) Modifier.weight(1f) else Modifier.height(180.dp))
                            .fillMaxWidth()
                            .clip(ChamferShape(cut = 12.dp, radius = 14.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                            .padding(12.dp)
                    ) {
                        NoxLineChart(
                            list.toList(),
                            max,
                            Modifier
                                .fillMaxSize()
                                .padding(bottom = 16.dp),
                            color
                        )
                        if (list.size < 2) {
                            Text(
                                cs.collecting,
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 12.sp,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        Text(cs.samples, color = Color.White.copy(alpha = 0.35f), fontSize = 10.sp, letterSpacing = 2.sp, modifier = Modifier.align(Alignment.BottomStart))
                        Text(cs.now, color = Color.White.copy(alpha = 0.35f), fontSize = 10.sp, letterSpacing = 2.sp, modifier = Modifier.align(Alignment.BottomEnd))
                    }
                }
            },
            second = { mod ->
                Column(mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    GlassPanel(modifier = Modifier.fillMaxWidth().appear(1), corner = 22.dp, cut = 16.dp, brackets = KyroCyan.copy(alpha = 0.35f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(cs.clearRam, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text(
                                if (stats.totalRamMb > 0) "${animatedInt(stats.ramUsagePercent)}%" else "--",
                                color = Color.White,
                                fontFamily = NoxDisplayFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        HudProgressBar(progress = stats.ramUsagePercent / 100f, colors = listOf(KyroViolet, KyroCyan), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        Text(
                            String.format(Locale.US, "%.1f / %.1f GB", stats.usedRamMb / 1024f, stats.totalRamMb / 1024f),
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            if (overview.isAnyPermissionActive) cs.clearRamDesc else cs.needsCore,
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        GlowButton(
                            text = cs.clearRam,
                            onClick = {
                                clearing = true
                                scope.launch {
                                    val before = repository.deviceStats.value.availRamMb
                                    repository.executeCommand("am kill-all")
                                    delay(2500)
                                    val after = repository.deviceStats.value.availRamMb
                                    val freed = (after - before).coerceAtLeast(0)
                                    lastResult = "${cs.freedPrefix} $freed MB"
                                    clearing = false
                                    Toast.makeText(context, lastResult, Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = overview.isAnyPermissionActive && !clearing,
                            icon = Icons.Default.Memory,
                            height = 46.dp,
                            fontSize = 13.sp,
                            colors = listOf(Color(0xFF175E7A), Color(0xFF2E93BF), KyroCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("console_clear_ram_button")
                        )
                        lastResult?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(it, color = KyroGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    GlassPanel(modifier = Modifier.fillMaxWidth().appear(2), corner = 22.dp, cut = 16.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconPlate(Icons.Default.NetworkCheck, KyroGreen)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(cs.network, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    "${stats.networkType} · ${stats.activeDnsName}",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(stats.pingMs?.let { "$it ms" } ?: "--", color = KyroGreen, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        GlassButton(
                            text = cs.optimize,
                            onClick = { onOpenTool(ToolSubScreen.NETWORK_OPTIMIZER) },
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            tint = KyroGreen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("console_network_button")
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun IconPlate(icon: ImageVector, tint: Color, size: Dp = 44.dp) {
    val shape = ChamferShape(cut = 9.dp, radius = 12.dp)
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .background(tint.copy(alpha = 0.12f))
            .border(1.dp, tint.copy(alpha = 0.35f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

// ───────────────────────────── Battery ─────────────────────────────

private fun isPowerSave(context: Context): Boolean =
    (context.getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isPowerSaveMode == true

@Composable
private fun BatteryPage(
    wide: Boolean,
    cs: ConsoleStrings,
    repository: GameSpaceRepository,
    overview: ConnectionOverview,
    stats: DeviceStats,
    history: ConsoleHistory
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var saverOn by remember { mutableStateOf(isPowerSave(context)) }
    val temps = history.sessionBatteryTemps.toList()
    val bt = stats.batteryTempC

    Column(Modifier.fillMaxSize()) {
        PageHeader(cs, cs.battery, wide) {
            val c = if (stats.isCharging) KyroCyan else KyroGreen
            Row(
                Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, c.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.BatteryChargingFull, null, tint = c, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (stats.isCharging) cs.charging else cs.onBattery, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        SplitPanels(
            wide,
            first = { mod ->
                GlassPanel(modifier = mod.appear(0), corner = 22.dp, cut = 16.dp) {
                    Column(if (wide) Modifier.verticalScroll(rememberScrollState()) else Modifier) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BatteryGlyph(stats.batteryLevel, stats.isCharging)
                            Spacer(Modifier.width(14.dp))
                            Text("${animatedInt(stats.batteryLevel)}", color = Color.White, fontFamily = NoxDisplayFamily, fontWeight = FontWeight.Black, fontSize = 40.sp)
                            Text("%", color = Color.White.copy(alpha = 0.55f), fontSize = 20.sp, modifier = Modifier.padding(top = 14.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HudMetricTile("TEMP", bt?.let { String.format(Locale.US, "%.1f°C", it) } ?: "--", tempColor(bt), Modifier.weight(1f))
                            HudMetricTile(cs.voltage, if (stats.batteryVoltageMv > 0) String.format(Locale.US, "%.2f V", stats.batteryVoltageMv / 1000f) else "--", Color.White, Modifier.weight(1f))
                            HudMetricTile(cs.health, stats.batteryHealth, if (stats.batteryHealth.equals("Good", true)) KyroGreen else KyroOrange, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(12.dp))
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(ChamferShape(cut = 12.dp, radius = 14.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Thermostat, null, tint = tempColor(bt), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(cs.sessionTemp, color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
                                Text(
                                    when {
                                        bt == null -> "--"
                                        bt >= 45f -> cs.tempHot
                                        bt >= 40f -> cs.tempWarm
                                        else -> cs.tempNormal
                                    },
                                    color = tempColor(bt),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            TempGauge(bt ?: 30f)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HudMetricTile(cs.start, temps.firstOrNull()?.let { String.format(Locale.US, "%.1f°", it) } ?: "--", Color.White, Modifier.weight(1f))
                                HudMetricTile(cs.avg, if (temps.isEmpty()) "--" else String.format(Locale.US, "%.1f°", temps.average()), Color.White, Modifier.weight(1f))
                                HudMetricTile(cs.max, temps.maxOrNull()?.let { String.format(Locale.US, "%.1f°", it) } ?: "--", tempColor(temps.maxOrNull()), Modifier.weight(1f))
                            }
                        }
                    }
                }
            },
            second = { mod ->
                Column(mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth().appear(1),
                        corner = 22.dp,
                        cut = 16.dp,
                        highlight = saverOn,
                        accent = KyroGreen
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconPlate(Icons.Default.Bolt, KyroAccent)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(cs.batterySaver, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(if (saverOn) cs.on else cs.off, color = if (saverOn) KyroGreen else Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                            }
                            Switch(
                                checked = saverOn,
                                enabled = overview.isAnyPermissionActive,
                                onCheckedChange = { on ->
                                    scope.launch {
                                        repository.executeCommand("cmd power set-mode ${if (on) 1 else 0}")
                                        delay(400)
                                        saverOn = isPowerSave(context)
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = KyroGreen),
                                modifier = Modifier.testTag("console_battery_saver_switch")
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (overview.isAnyPermissionActive) cs.batterySaverDesc else cs.needsCore,
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    GlassPanel(modifier = Modifier.fillMaxWidth().appear(2), corner = 22.dp, cut = 16.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconPlate(Icons.Default.BatteryChargingFull, if (stats.isCharging) KyroCyan else KyroGreen)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(cs.charging, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    if (stats.isCharging) cs.charging else cs.onBattery,
                                    color = if (stats.isCharging) KyroCyan else Color.White.copy(alpha = 0.55f),
                                    fontSize = 12.sp
                                )
                            }
                            Text("${stats.batteryLevel}%", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        HudProgressBar(
                            progress = stats.batteryLevel / 100f,
                            colors = if (stats.batteryLevel <= 15) listOf(KyroRedDeep, KyroAccent) else listOf(Color(0xFF1FA870), if (stats.isCharging) KyroCyan else KyroGreen),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun BatteryGlyph(level: Int, charging: Boolean) {
    Canvas(Modifier.size(width = 74.dp, height = 40.dp)) {
        val stroke = 3.dp.toPx()
        val bodyW = size.width - 7.dp.toPx()
        drawRoundRect(Color.White.copy(alpha = 0.7f), Offset(stroke / 2, stroke / 2), Size(bodyW - stroke, size.height - stroke), CornerRadius(8.dp.toPx()), style = Stroke(stroke))
        drawRoundRect(Color.White.copy(alpha = 0.7f), Offset(bodyW + 1.dp.toPx(), size.height * 0.32f), Size(5.dp.toPx(), size.height * 0.36f), CornerRadius(2.dp.toPx()))
        val pad = 6.dp.toPx()
        val fillW = (bodyW - 2 * pad) * (level / 100f).coerceIn(0.03f, 1f)
        drawRoundRect(
            Brush.horizontalGradient(if (level <= 15) listOf(KyroRedDeep, KyroAccent) else listOf(Color(0xFF1FA870), if (charging) KyroCyan else KyroGreen)),
            Offset(pad, pad),
            Size(fillW, size.height - 2 * pad),
            CornerRadius(4.dp.toPx())
        )
    }
}

@Composable
private fun TempGauge(t: Float) {
    val motion = rememberMotionEnabled()
    val shown by animateFloatAsState(((t - 30f) / 20f).coerceIn(0f, 1f), if (motion) spring(stiffness = 200f) else tween(0), label = "temp_gauge")
    Column {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            val h = 8.dp.toPx()
            val y = (size.height - h) / 2
            drawRoundRect(
                Brush.horizontalGradient(0f to Color(0xFF1F5F3A), 0.5f to Color(0xFF6B5320), 0.75f to Color(0xFF6B1E26), 1f to Color(0xFF7A1020)),
                Offset(0f, y),
                Size(size.width, h),
                CornerRadius(h / 2)
            )
            val x = shown * size.width
            drawRoundRect(tempColor(t), Offset(x - 3.dp.toPx(), 0f), Size(6.dp.toPx(), size.height), CornerRadius(3.dp.toPx()))
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            Text("30°", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text("40°", color = KyroOrange, fontSize = 11.sp, modifier = Modifier.weight(0.5f))
            Text("45°", color = KyroAccent, fontSize = 11.sp, modifier = Modifier.weight(0.5f))
            Text("50°", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
        }
    }
}

// ───────────────────────────── Tuning ─────────────────────────────

@Composable
private fun TuningPage(
    wide: Boolean,
    cs: ConsoleStrings,
    games: List<GameItem>,
    selected: GameItem?,
    onSelect: (String) -> Unit,
    onApply: (GameItem, GameCustomConfig) -> Unit,
    onOpenTool: (ToolSubScreen) -> Unit,
    repository: GameSpaceRepository
) {
    val context = LocalContext.current
    val strings = appStrings()
    val (_, fpsOptions) = remember(context) { getDeviceSupportedFpsLimits(context) }
    val base = selected?.customConfig ?: GameCustomConfig()
    var mode by remember(selected?.packageName, base) { mutableStateOf(base.mode) }
    var scale by remember(selected?.packageName, base) { mutableStateOf(base.downscaleFactor.coerceIn(0.3f, 1f)) }
    var fps by remember(selected?.packageName, base) { mutableStateOf(base.fpsLimit) }
    var api by remember(selected?.packageName, base) { mutableStateOf(base.apiTarget) }
    val fpsChoices = remember(fpsOptions, fps) { (fpsOptions + fps).distinct().sorted().takeLast(5) }

    Column(Modifier.fillMaxSize()) {
        PageHeader(cs, cs.tuning, wide) {
            GamePicker(cs, games, selected, onSelect)
            Spacer(Modifier.width(10.dp))
            GlassButton(
                text = if (wide) cs.reset else "",
                onClick = {
                    val d = GameCustomConfig()
                    mode = d.mode; scale = d.downscaleFactor; fps = d.fpsLimit; api = d.apiTarget
                },
                icon = Icons.Default.Restore,
                modifier = Modifier.testTag("console_reset_tune_button")
            )
        }
        Spacer(Modifier.height(12.dp))
        SplitPanels(
            wide,
            first = { mod ->
                GlassPanel(modifier = mod.appear(0), corner = 22.dp, cut = 16.dp) {
                    Column(if (wide) Modifier.verticalScroll(rememberScrollState()) else Modifier) {
                        PanelTitle(Icons.Default.Tune, cs.graphics, KyroViolet)
                        SettingLine(cs.fpsLimit, "$fps FPS") {
                            NoxSegmented(
                                options = fpsChoices,
                                selected = fps,
                                onSelect = { fps = it },
                                label = { "$it" },
                                accent = KyroViolet,
                                modifier = Modifier.fillMaxWidth(),
                                tagPrefix = "console_fps"
                            )
                        }
                        SettingLine(cs.resolution, "${formatDownscaleClean(scale)}x · ${(scale * 100).toInt()}%") {
                            DottedSlider(
                                value = scale,
                                onValueChange = { scale = it },
                                min = 0.3f,
                                max = 1.0f,
                                steps = 15,
                                accent = KyroViolet,
                                enabled = selected != null,
                                modifier = Modifier.testTag("console_resolution_slider")
                            )
                        }
                        SettingLine(cs.apiTarget, api.commandHint, last = true) {
                            NoxSegmented(
                                options = GameApiTarget.entries,
                                selected = api,
                                onSelect = { api = it },
                                label = { it.shortTag },
                                accent = KyroViolet,
                                modifier = Modifier.fillMaxWidth(),
                                tagPrefix = "console_api"
                            )
                        }
                    }
                }
            },
            second = { mod ->
                GlassPanel(modifier = mod.appear(1), corner = 22.dp, cut = 16.dp) {
                    Column(if (wide) Modifier.verticalScroll(rememberScrollState()) else Modifier) {
                        PanelTitle(Icons.Default.Speed, cs.performance.uppercase(), KyroAccent)
                        SettingLine(cs.gameMode, null) {
                            NoxSegmented(
                                options = GameOptimizationMode.entries,
                                selected = mode,
                                onSelect = { mode = it },
                                label = { it.label },
                                accent = KyroPrimary,
                                modifier = Modifier.fillMaxWidth(),
                                tagPrefix = "console_mode"
                            )
                        }
                        GlowButton(
                            text = "${cs.apply} · ${NoxEnergyManager.COST_GAME_TUNE}⚡",
                            onClick = {
                                selected?.let { g -> onApply(g, g.customConfig.copy(mode = mode, downscaleFactor = scale, fpsLimit = fps, apiTarget = api)) }
                            },
                            enabled = selected != null,
                            icon = Icons.Default.Check,
                            height = 46.dp,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("console_apply_tune_button")
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(cs.tools, color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        ToolLine(Icons.Default.Memory, strings.toolAotTitle, KyroOrange, "console_tool_aot") {
                            selected?.let { repository.selectAotTargetPackage(it.packageName) }
                            onOpenTool(ToolSubScreen.AOT_COMPILER)
                        }
                        ToolLine(Icons.Default.AspectRatio, strings.toolResolutionTitle, KyroPrimary, "console_tool_resolution") {
                            onOpenTool(ToolSubScreen.RESOLUTION_CHANGER)
                        }
                        ToolLine(Icons.Default.Layers, strings.toolTextureTitle, KyroCyan, "console_tool_texture") {
                            selected?.let { repository.selectTextureTargetPackage(it.packageName) }
                            onOpenTool(ToolSubScreen.TEXTURE_TUNER)
                        }
                        ToolLine(Icons.Default.NetworkCheck, strings.toolNetworkTitle, KyroGreen, "console_tool_network") {
                            onOpenTool(ToolSubScreen.NETWORK_OPTIMIZER)
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun PanelTitle(icon: ImageVector, text: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, letterSpacing = 3.sp)
    }
    Spacer(Modifier.height(10.dp))
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.5f), Color.White.copy(alpha = 0.04f))))
    )
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun ColumnScope.SettingLine(title: String, sub: String?, last: Boolean = false, control: @Composable () -> Unit) {
    Spacer(Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.Bottom) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
        if (sub != null) Text(sub, color = KyroViolet, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
    Spacer(Modifier.height(8.dp))
    control()
    Spacer(Modifier.height(10.dp))
    if (!last) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.06f))
        )
    }
}

@Composable
private fun ToolLine(icon: ImageVector, title: String, tint: Color, tag: String, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .pressScale(source)
            .clip(ChamferShape(cut = 8.dp, radius = 12.dp))
            .testTag(tag)
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconPlate(icon, tint, 36.dp)
        Spacer(Modifier.width(12.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White.copy(alpha = 0.45f), modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun GamePicker(cs: ConsoleStrings, games: List<GameItem>, selected: GameItem?, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val shape = ChamferShape(cut = 10.dp, radius = 14.dp)
    Box {
        Row(
            Modifier
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, KyroViolet.copy(alpha = 0.5f), shape)
                .testTag("console_game_picker")
                .clickable(enabled = games.isNotEmpty()) { open = true }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(selected?.appName ?: cs.noGames, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(140.dp))
                Text(cs.perGame, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, letterSpacing = 1.sp, maxLines = 1)
            }
            Text("▾", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(start = 6.dp))
        }
        androidx.compose.material3.DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            games.forEach { g ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(g.appName) },
                    onClick = {
                        onSelect(g.packageName)
                        open = false
                    }
                )
            }
        }
    }
}
