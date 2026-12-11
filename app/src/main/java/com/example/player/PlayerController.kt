package com.example.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.local.PreferencesManager
import com.example.model.EqualizerPreset
import com.example.model.PlayerUiState
import com.example.model.RepeatMode
import com.example.model.SleepTimerOption
import com.example.model.Track
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlayerController(
    private val context: Context,
    private val preferencesManager: PreferencesManager,
    private val resolveOfflineUri: suspend (String) -> String?,
    private val onTrackStarted: (Track) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var positionJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var lastRecordedTrackId: String? = null

    private val trackLookup = mutableMapOf<String, Track>()

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        connect()
        observeEqualizerState()
    }

    private fun observeEqualizerState() {
        scope.launch {
            EqualizerBridge.state.collect { eq ->
                _uiState.update {
                    it.copy(
                        equalizerAvailable = eq.available,
                        equalizerBandsHz = eq.bandCenterHz,
                        equalizerBandLevelsMb = eq.bandLevelsMb,
                        equalizerMinMb = eq.minLevelMb,
                        equalizerMaxMb = eq.maxLevelMb
                    )
                }
            }
        }
    }

    fun connect() {
        if (controllerFuture != null) return
        val sessionToken = SessionToken(context, ComponentName(context, MusicPlaybackService::class.java))
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    val controller = future.get()
                    mediaController = controller
                    controller.addListener(playerListener)
                    syncFromPlayer(controller)
                } catch (e: Exception) {
                    Log.e("PlayerController", "Failed to connect MediaController", e)
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            mediaController?.let { syncFromPlayer(it) }
            if (isPlaying) startPositionPolling() else stopPositionPolling()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            mediaController?.let { syncFromPlayer(it) }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            mediaController?.let { controller ->
                syncFromPlayer(controller)
                val trackId = mediaItem?.mediaId
                val track = trackId?.let { trackLookup[it] }
                if (track != null && track.id != lastRecordedTrackId) {
                    lastRecordedTrackId = track.id
                    onTrackStarted(track)
                }
                if (_uiState.value.sleepTimerEndOfTrack && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                    controller.pause()
                    _uiState.update { it.copy(sleepTimerEndOfTrack = false, sleepTimerRemainingMs = 0L) }
                }
            }
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _uiState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _uiState.update { it.copy(repeatMode = mapRepeatMode(repeatMode)) }
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            _uiState.update { it.copy(playbackSpeed = playbackParameters.speed) }
        }

        override fun onPlayerError(error: PlaybackException) {
            _uiState.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = error.localizedMessage ?: "Playback failed for this track"
                )
            }
        }
    }

    private fun syncFromPlayer(player: MediaController) {
        val currentId = player.currentMediaItem?.mediaId
        val queueTracks = (0 until player.mediaItemCount).mapNotNull { idx ->
            val id = player.getMediaItemAt(idx).mediaId
            trackLookup[id]
        }
        val currentTrack = currentId?.let { trackLookup[it] } ?: queueTracks.getOrNull(player.currentMediaItemIndex)
        val rawDuration = player.duration.takeIf { it > 0 } ?: currentTrack?.durationMs ?: 0L
        _uiState.update {
            it.copy(
                currentTrack = currentTrack,
                queue = queueTracks,
                currentIndex = player.currentMediaItemIndex,
                isPlaying = player.isPlaying,
                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                positionMs = player.currentPosition.coerceAtLeast(0L),
                durationMs = rawDuration,
                shuffleEnabled = player.shuffleModeEnabled,
                repeatMode = mapRepeatMode(player.repeatMode),
                playbackSpeed = player.playbackParameters.speed
            )
        }
    }

    private fun startPositionPolling() {
        if (positionJob?.isActive == true) return
        positionJob = scope.launch {
            while (isActive) {
                mediaController?.let { controller ->
                    if (controller.isPlaying) {
                        val dur = controller.duration.takeIf { it > 0 }
                            ?: _uiState.value.currentTrack?.durationMs
                            ?: 0L
                        _uiState.update {
                            it.copy(
                                positionMs = controller.currentPosition.coerceAtLeast(0L),
                                durationMs = dur
                            )
                        }
                    }
                }
                delay(400L)
            }
        }
    }

    private fun stopPositionPolling() {
        positionJob?.cancel()
        positionJob = null
    }

    fun playTracksSequentially(tracks: List<Track>, startIndex: Int = 0) {
        playTracks(tracks = tracks, startIndex = startIndex, disableShuffle = true)
    }

    fun playTracks(tracks: List<Track>, startIndex: Int = 0, disableShuffle: Boolean = false) {
        if (tracks.isEmpty()) return
        scope.launch {
            tracks.forEach { trackLookup[it.id] = it }
            val mediaItems = tracks.mapNotNull { track -> buildMediaItem(track) }
            if (mediaItems.isEmpty()) {
                _uiState.update { it.copy(errorMessage = "No playable audio source found") }
                return@launch
            }
            val safeIndex = startIndex.coerceIn(0, mediaItems.lastIndex)
            val controller = mediaController ?: run {
                connect()
                return@launch
            }
            _uiState.update { it.copy(errorMessage = null) }
            if (disableShuffle) {
                controller.shuffleModeEnabled = false
            }
            controller.setMediaItems(mediaItems, safeIndex, 0L)
            controller.prepare()
            controller.play()
            val startedTrack = tracks.getOrNull(safeIndex)
            if (startedTrack != null && startedTrack.id != lastRecordedTrackId) {
                lastRecordedTrackId = startedTrack.id
                onTrackStarted(startedTrack)
            }
        }
    }

    fun playTrack(track: Track) = playTracks(listOf(track), 0)

    fun addToQueue(track: Track) {
        scope.launch {
            trackLookup[track.id] = track
            val item = buildMediaItem(track) ?: return@launch
            val controller = mediaController ?: return@launch
            if (controller.mediaItemCount == 0) {
                playTrack(track)
            } else {
                controller.addMediaItem(item)
                syncFromPlayer(controller)
            }
        }
    }

    fun playNext(track: Track) {
        scope.launch {
            trackLookup[track.id] = track
            val item = buildMediaItem(track) ?: return@launch
            val controller = mediaController ?: return@launch
            if (controller.mediaItemCount == 0) {
                playTrack(track)
            } else {
                val insertIdx = (controller.currentMediaItemIndex + 1).coerceAtMost(controller.mediaItemCount)
                controller.addMediaItem(insertIdx, item)
                syncFromPlayer(controller)
            }
        }
    }

    fun removeFromQueue(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.removeMediaItem(index)
            syncFromPlayer(controller)
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val controller = mediaController ?: return
        if (fromIndex in 0 until controller.mediaItemCount && toIndex in 0 until controller.mediaItemCount) {
            controller.moveMediaItem(fromIndex, toIndex)
            syncFromPlayer(controller)
        }
    }

    fun jumpToQueueIndex(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.seekToDefaultPosition(index)
            controller.play()
        }
    }

    fun clearQueue() {
        val controller = mediaController ?: return
        val currentIdx = controller.currentMediaItemIndex
        if (controller.mediaItemCount <= 1) return
        for (i in controller.mediaItemCount - 1 downTo 0) {
            if (i != currentIdx) controller.removeMediaItem(i)
        }
        syncFromPlayer(controller)
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0L)
            }
            controller.play()
        }
    }

    fun skipToNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            controller.play()
        }
    }

    fun skipToPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3500L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
            controller.play()
        } else {
            controller.seekTo(0L)
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        controller.seekTo(positionMs.coerceAtLeast(0L))
        _uiState.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        controller.repeatMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        mediaController?.setPlaybackSpeed(clamped)
        _uiState.update { it.copy(playbackSpeed = clamped) }
    }

    fun setSleepTimer(option: SleepTimerOption) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        when (option) {
            SleepTimerOption.OFF -> {
                _uiState.update { it.copy(sleepTimerRemainingMs = 0L, sleepTimerEndOfTrack = false) }
            }
            SleepTimerOption.END_OF_TRACK -> {
                _uiState.update { it.copy(sleepTimerRemainingMs = 0L, sleepTimerEndOfTrack = true) }
            }
            else -> {
                val totalMs = option.minutes * 60_000L
                _uiState.update { it.copy(sleepTimerRemainingMs = totalMs, sleepTimerEndOfTrack = false) }
                sleepTimerJob = scope.launch {
                    var remaining = totalMs
                    while (remaining > 0L && isActive) {
                        delay(1000L)
                        remaining = (remaining - 1000L).coerceAtLeast(0L)
                        _uiState.update { it.copy(sleepTimerRemainingMs = remaining) }
                    }
                    if (isActive) {
                        mediaController?.pause()
                        _uiState.update { it.copy(sleepTimerRemainingMs = 0L) }
                    }
                }
            }
        }
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        EqualizerBridge.setEnabled(enabled)
        scope.launch { preferencesManager.setEqualizerEnabled(enabled) }
    }

    fun applyEqualizerPreset(preset: EqualizerPreset) {
        EqualizerBridge.setBandLevels(preset.bandLevelsMb)
        scope.launch { preferencesManager.setEqualizerPreset(preset) }
    }

    fun setEqualizerBand(bandIndex: Int, levelMb: Int) {
        EqualizerBridge.setBandLevel(bandIndex, levelMb)
        scope.launch {
            preferencesManager.setCustomEqualizerBands(EqualizerBridge.state.value.bandLevelsMb)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private suspend fun buildMediaItem(track: Track): MediaItem? {
        val offlinePath = resolveOfflineUri(track.id)
        val uri: Uri? = when {
            offlinePath != null -> Uri.parse(offlinePath)
            !track.localUri.isNullOrBlank() -> Uri.parse(track.localUri)
            track.rawResId != null -> Uri.parse("android.resource://${context.packageName}/${track.rawResId}")
            !track.streamUrl.isNullOrBlank() -> Uri.parse(track.streamUrl)
            else -> null
        }
        if (uri == null) return null

        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artistName)
            .setAlbumTitle(track.albumTitle)
            .setGenre(track.genre)
        if (!track.artworkUrl.isNullOrBlank()) {
            metadataBuilder.setArtworkUri(Uri.parse(track.artworkUrl))
        }

        return MediaItem.Builder()
            .setMediaId(track.id)
            .setUri(uri)
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }

    private fun mapRepeatMode(mode: Int): RepeatMode = when (mode) {
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        else -> RepeatMode.OFF
    }

    fun release() {
        stopPositionPolling()
        sleepTimerJob?.cancel()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
    }
}
