package com.kyro.game.space.gs

import android.app.Application
import com.kyro.game.space.gs.core.Prefs
import com.kyro.game.space.gs.core.Stamina
import com.kyro.game.space.gs.service.Notifs
import com.kyro.game.space.gs.shell.ShellManager
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class GameSpaceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        com.kyro.game.space.gs.i18n.GsI18n.init(this)
        Prefs.init(this)
        com.kyro.game.space.gs.core.SessionLog.init(this)
        Stamina.init(this)
        Stamina.refresh()
        Notifs.createChannels(this)
        ShellManager.init(this)
        // Every time a core becomes available, check / update the stamina backup kept outside the app data.
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default).launch {
            ShellManager.status.map { it.anyGranted }.distinctUntilChanged().collect { if (it) Stamina.requestSync() }
        }
    }
}
