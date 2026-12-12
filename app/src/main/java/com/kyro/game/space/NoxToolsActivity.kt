package com.kyro.game.space

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.kyro.game.space.data.repository.GameSpaceRepository
import com.kyro.game.space.gs.ui.SpaceBackground
import com.kyro.game.space.ui.components.HudTopBar
import com.kyro.game.space.ui.components.NoxEnergyBadge
import com.kyro.game.space.ui.components.NoxEnergyTopUpDialog
import com.kyro.game.space.ui.screens.AotCompilerScreen
import com.kyro.game.space.ui.screens.NetworkOptimizerScreen
import com.kyro.game.space.ui.screens.ResolutionChangerScreen
import com.kyro.game.space.ui.screens.SettingsScreen
import com.kyro.game.space.ui.screens.TextureTunerScreen
import com.kyro.game.space.ui.theme.GameSpaceTheme
import com.kyro.game.space.ui.theme.LocalAppStrings
import com.kyro.game.space.ui.theme.stringsForLanguage
import kotlinx.coroutines.launch

/**
 * Hosts Nox's own tools (Network Optimizer, Resolution Changer, Texture Tuner, AOT compiler and the
 * Nox settings page with language, terminal, pairing and privacy) inside the Game Space look.
 */
class NoxToolsActivity : ComponentActivity() {

    enum class Tool { NETWORK, RESOLUTION, TEXTURE, AOT, SETTINGS }

    private lateinit var repository: GameSpaceRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        repository = GameSpaceRepository(applicationContext)
        val tool = Tool.entries.firstOrNull { it.name == intent?.getStringExtra(EXTRA_TOOL) } ?: Tool.SETTINGS

        setContent {
            GameSpaceTheme {
                val language by repository.appLanguage.collectAsState()
                val strings = remember(language) { stringsForLanguage(language) }
                val overview by repository.connectionState.collectAsState()
                val stats by repository.deviceStats.collectAsState()
                val homeGames by repository.homeGamesFlow.collectAsState(initial = emptyList())
                val allApps by repository.allGamesFlow.collectAsState(initial = emptyList())
                val refresh by repository.refreshIntervalMs.collectAsState()
                val hud by repository.floatingHudEnabled.collectAsState()
                var energyOpen by remember { mutableStateOf(false) }
                BackHandler { finish() }

                val fx by com.kyro.game.space.gs.core.Prefs.effects.collectAsState()
                CompositionLocalProvider(LocalAppStrings provides strings, com.kyro.game.space.gs.ui.LocalEffects provides fx) {
                    Box(Modifier.fillMaxSize()) {
                        SpaceBackground()
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                            topBar = {
                                HudTopBar(
                                    title = when (tool) {
                                        Tool.NETWORK -> strings.topTitleNetwork
                                        Tool.RESOLUTION -> strings.topTitleResolution
                                        Tool.TEXTURE -> strings.topTitleTexture
                                        Tool.AOT -> strings.topTitleAot
                                        Tool.SETTINGS -> strings.topTitleSettings
                                    },
                                    showBack = true,
                                    onBack = { finish() },
                                    titleSize = 20.sp,
                                    actions = { NoxEnergyBadge(onClick = { energyOpen = true }) }
                                )
                            }
                        ) { pad ->
                            Box(Modifier.fillMaxSize().padding(pad)) {
                                when (tool) {
                                    Tool.NETWORK -> NetworkOptimizerScreen(repository = repository, stats = stats, onBack = { finish() })
                                    Tool.RESOLUTION -> ResolutionChangerScreen(repository = repository, onBack = { finish() })
                                    Tool.TEXTURE -> TextureTunerScreen(repository = repository, allApps = allApps, onBack = { finish() })
                                    Tool.AOT -> AotCompilerScreen(repository = repository, homeGames = homeGames, allApps = allApps, onBack = { finish() })
                                    Tool.SETTINGS -> SettingsScreen(
                                        repository = repository,
                                        overview = overview,
                                        refreshIntervalMs = refresh,
                                        floatingHudEnabled = hud,
                                        isOverlayGranted = repository.hasOverlayPermission()
                                    )
                                }
                            }
                        }
                        if (energyOpen) NoxEnergyTopUpDialog(onDismiss = { energyOpen = false })
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        repository.updateShizukuStatus()
        lifecycleScope.launch {
            try {
                repository.checkDaemonAndSyncState()
            } catch (_: Throwable) {
            }
        }
    }

    override fun onDestroy() {
        repository.cleanUp()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_TOOL = "nox_tool"

        fun open(ctx: Context, tool: Tool) {
            ctx.startActivity(Intent(ctx, NoxToolsActivity::class.java).putExtra(EXTRA_TOOL, tool.name))
        }
    }
}
