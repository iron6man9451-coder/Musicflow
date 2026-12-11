package com.example

import android.app.Application
import com.example.data.local.MusicFlowDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.MusicRepository
import com.example.player.PlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MusicFlowApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: MusicFlowDatabase by lazy { MusicFlowDatabase.getInstance(this) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }
    val musicRepository: MusicRepository by lazy {
        MusicRepository(applicationContext, database.musicDao())
    }
    val playerController: PlayerController by lazy {
        PlayerController(
            context = applicationContext,
            preferencesManager = preferencesManager,
            resolveOfflineUri = { trackId -> musicRepository.resolveOfflineUri(trackId) },
            onTrackStarted = { track ->
                appScope.launch { musicRepository.recordPlay(track) }
            }
        )
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            val prefs = preferencesManager.preferencesFlow.first()
            musicRepository.initializeCatalog(allowNetwork = !prefs.dataSaverMode)
        }
    }
}
