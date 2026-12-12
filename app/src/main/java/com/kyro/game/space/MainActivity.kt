package com.kyro.game.space

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.kyro.game.space.ads.AdMobManager
import com.kyro.game.space.data.repository.GameSpaceRepository
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.core.Stamina
import com.kyro.game.space.gs.shell.ShellManager
import com.kyro.game.space.gs.ui.GameSpaceTheme
import com.kyro.game.space.gs.ui.LocalEffects
import com.kyro.game.space.gs.ui.LocalNoxTool
import com.kyro.game.space.gs.ui.MainScreen
import com.kyro.game.space.gs.ui.MainTabs
import com.kyro.game.space.ui.screens.SplashScreen
import kotlinx.coroutines.launch
import com.kyro.game.space.ui.theme.GameSpaceTheme as NoxTheme

/**
 * Launcher. Nox start-up (AdMob, Play updates, energy vault, splash + app-open ad), then the
 * Game Space main screen: Home · List Apps · Settings, with the landscape Game Space one tap away.
 */
class MainActivity : ComponentActivity() {

    private lateinit var repository: GameSpaceRepository
    private val tab = mutableIntStateOf(MainTabs.TAB_HOME)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.decorView.isForceDarkAllowed = false
        }

        // Google AdMob, Play in-app updates & reviews, NOX secure energy vault
        AdMobManager.initialize(applicationContext)
        com.kyro.game.space.util.GooglePlayManager.init(applicationContext)
        com.kyro.game.space.util.GooglePlayManager.checkForUpdate(applicationContext)
        com.kyro.game.space.data.energy.NoxEnergyManager.init(applicationContext)

        repository = GameSpaceRepository(applicationContext)
        tab.intValue = intent?.getIntExtra(MainTabs.EXTRA_TAB, MainTabs.TAB_HOME) ?: MainTabs.TAB_HOME

        setContent {
            var showSplash by rememberSaveable { mutableStateOf(true) }
            val fx by Prefs.effects.collectAsState()
            AnimatedContent(showSplash, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "splash") { splash ->
                if (splash) {
                    NoxTheme {
                        val overview by repository.connectionState.collectAsState()
                        SplashScreen(
                            overview = overview,
                            onSplashFinished = {
                                AdMobManager.showAppOpenAdIfAvailable(this@MainActivity) { showSplash = false }
                            }
                        )
                    }
                } else {
                    GameSpaceTheme {
                        CompositionLocalProvider(
                            LocalEffects provides fx,
                            LocalNoxTool provides { NoxToolsActivity.open(this@MainActivity, it) },
                        ) {
                            MainScreen(tab.intValue) { tab.intValue = it }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        tab.intValue = intent.getIntExtra(MainTabs.EXTRA_TAB, tab.intValue)
    }

    override fun onResume() {
        super.onResume()
        ShellManager.recheck()
        Stamina.refresh()
        repository.updateShizukuStatus()
        com.kyro.game.space.util.GooglePlayManager.checkForUpdate(applicationContext)
        lifecycleScope.launch {
            try {
                repository.checkDaemonAndSyncState()
            } catch (_: Throwable) {
            }
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            repository.deactivateTextureSessionOnExit()
        }
        repository.cleanUp()
        com.kyro.game.space.util.GooglePlayManager.cleanUp()
        super.onDestroy()
    }
}
