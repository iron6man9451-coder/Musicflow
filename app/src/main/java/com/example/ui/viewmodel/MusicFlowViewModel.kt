package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.MusicFlowApplication
import com.example.data.local.DownloadedTrackEntity
import com.example.data.local.PreferencesManager
import com.example.data.repository.MusicRepository
import com.example.data.repository.StorageStats
import com.example.model.Album
import com.example.model.Artist
import com.example.model.AudioQuality
import com.example.model.EqualizerPreset
import com.example.model.GenreCategory
import com.example.model.MoodCategory
import com.example.model.PlayerUiState
import com.example.model.PlaylistWithTracks
import com.example.model.SleepTimerOption
import com.example.model.Track
import com.example.model.UserPreferences
import com.example.player.PlayerController
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeFeedState(
    val trending: List<Track> = emptyList(),
    val newReleases: List<Track> = emptyList(),
    val recommended: List<Track> = emptyList(),
    val recentlyPlayed: List<Track> = emptyList(),
    val mostPlayed: List<Pair<Track, Int>> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val genres: List<GenreCategory> = emptyList(),
    val moods: List<MoodCategory> = emptyList()
)

data class SearchResultsState(
    val query: String = "",
    val selectedMoodFilter: String? = null,
    val selectedGenreFilter: String? = null,
    val tracks: List<Track> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val albums: List<Album> = emptyList(),
    val isSearchingOnline: Boolean = false
)

class MusicFlowViewModel(
    private val repository: MusicRepository,
    private val preferencesManager: PreferencesManager,
    val playerController: PlayerController
) : ViewModel() {

    val playerState: StateFlow<PlayerUiState> = playerController.uiState

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UserPreferences()
    )

    val allTracks: StateFlow<List<Track>> = repository.allTracksFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val favoriteTrackIds: StateFlow<Set<String>> = repository.favoriteTrackIdsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptySet()
    )

    val followedArtistIds: StateFlow<Set<String>> = repository.followedArtistIdsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptySet()
    )

    val playlists: StateFlow<List<PlaylistWithTracks>> = repository.playlistsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val downloadedTrackIds: StateFlow<Set<String>> = repository.downloadedTrackIdsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptySet()
    )

    val downloadedTracks: StateFlow<List<DownloadedTrackEntity>> = repository.downloadedTracksFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val importedTracks: StateFlow<List<Track>> = repository.importedTracksFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val onlineTracks: StateFlow<List<Track>> = repository.onlineTracksFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val onlineStatusMessage: StateFlow<String?> = repository.onlineStatusMessage.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = null
    )

    val homeFeed: StateFlow<HomeFeedState> = combine(
        repository.allTracksFlow,
        repository.recentlyPlayedFlow,
        repository.mostPlayedFlow,
        repository.albumsFlow,
        repository.artistsFlow
    ) { tracks, recent, most, albums, artists ->
        HomeFeedState(
            trending = tracks.filter { it.isTrending }.ifEmpty { tracks.take(5) },
            newReleases = tracks.filter { it.isNewRelease }.ifEmpty { tracks.take(5) },
            recommended = tracks.filter { it.isRecommended }.ifEmpty { tracks.take(6) },
            recentlyPlayed = recent,
            mostPlayed = most,
            albums = albums,
            artists = artists
        )
    }.combine(
        combine(repository.genresFlow, repository.moodsFlow) { g, m -> g to m }
    ) { feed, (genres, moods) ->
        feed.copy(genres = genres, moods = moods)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = HomeFeedState()
    )

    private val _searchQuery = MutableStateFlow("")
    private val _selectedMood = MutableStateFlow<String?>(null)
    private val _selectedGenre = MutableStateFlow<String?>(null)
    private val _isSearchingOnline = MutableStateFlow(false)

    @OptIn(FlowPreview::class)
    val searchResults: StateFlow<SearchResultsState> = combine(
        _searchQuery,
        _selectedMood,
        _selectedGenre,
        allTracks,
        combine(repository.artistsFlow, repository.albumsFlow, _isSearchingOnline) { a, al, online ->
            Triple(a, al, online)
        }
    ) { query, mood, genre, tracks, (artists, albums, searchingOnline) ->
        val q = query.trim().lowercase()
        val filteredTracks = tracks.filter { t ->
            val matchesQuery = q.isEmpty() ||
                t.title.lowercase().contains(q) ||
                t.artistName.lowercase().contains(q) ||
                t.albumTitle.lowercase().contains(q) ||
                t.genre.lowercase().contains(q) ||
                t.mood.lowercase().contains(q)
            val matchesMood = mood == null || t.mood.equals(mood, ignoreCase = true)
            val matchesGenre = genre == null || t.genre.equals(genre, ignoreCase = true)
            matchesQuery && matchesMood && matchesGenre
        }
        val filteredArtists = if (q.isEmpty()) artists else artists.filter {
            it.name.lowercase().contains(q) || it.genre.lowercase().contains(q)
        }
        val filteredAlbums = if (q.isEmpty()) albums else albums.filter {
            it.title.lowercase().contains(q) || it.artistName.lowercase().contains(q)
        }
        SearchResultsState(
            query = query,
            selectedMoodFilter = mood,
            selectedGenreFilter = genre,
            tracks = filteredTracks,
            artists = filteredArtists,
            albums = filteredAlbums,
            isSearchingOnline = searchingOnline
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SearchResultsState()
    )

    private val _storageStats = MutableStateFlow(StorageStats())
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _downloadingTrackIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadingTrackIds: StateFlow<Set<String>> = _downloadingTrackIds.asStateFlow()

    private val _selectedTrackIds = MutableStateFlow<List<String>>(emptyList())
    val selectedTrackIds: StateFlow<List<String>> = _selectedTrackIds.asStateFlow()

    private val _isSelectionMode = MutableStateFlow(false)
    val isSelectionMode: StateFlow<Boolean> = _isSelectionMode.asStateFlow()

    init {
        viewModelScope.launch {
            downloadedTracks.collect { list ->
                _storageStats.value = repository.getStorageStats(list.size)
            }
        }
        viewModelScope.launch {
            @OptIn(FlowPreview::class)
            _searchQuery.debounce(450L).collect { q ->
                if (q.trim().length >= 3 && !preferences.value.dataSaverMode) {
                    _isSearchingOnline.value = true
                    repository.searchOnlineTracks(q)
                    _isSearchingOnline.value = false
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectMoodFilter(mood: String?) {
        _selectedMood.value = if (_selectedMood.value == mood) null else mood
    }

    fun selectGenreFilter(genre: String?) {
        _selectedGenre.value = if (_selectedGenre.value == genre) null else genre
    }

    fun refreshOnlineCatalog() {
        viewModelScope.launch {
            _isSearchingOnline.value = true
            repository.refreshOnlineCatalog()
            _isSearchingOnline.value = false
        }
    }

    fun playTrack(track: Track, contextQueue: List<Track> = allTracks.value) {
        val list = if (contextQueue.any { it.id == track.id }) contextQueue else listOf(track)
        val idx = list.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playerController.playTracks(list, idx)
    }

    fun playTracks(tracks: List<Track>, startIndex: Int = 0) {
        playerController.playTracks(tracks, startIndex)
    }

    fun playTracksSequentially(tracks: List<Track>, startIndex: Int = 0) {
        playerController.playTracksSequentially(tracks, startIndex)
    }

    fun enterSelectionMode() {
        _isSelectionMode.value = true
    }

    fun startSelectionWith(trackId: String) {
        _isSelectionMode.value = true
        if (!_selectedTrackIds.value.contains(trackId)) {
            _selectedTrackIds.value = _selectedTrackIds.value + trackId
        }
    }

    fun toggleTrackSelection(trackId: String) {
        val current = _selectedTrackIds.value
        val updated = if (current.contains(trackId)) current - trackId else current + trackId
        _selectedTrackIds.value = updated
        if (!_isSelectionMode.value && updated.isNotEmpty()) {
            _isSelectionMode.value = true
        }
    }

    fun selectAllTracks(tracks: List<Track>) {
        _isSelectionMode.value = true
        _selectedTrackIds.value = tracks.map { it.id }.distinct()
    }

    fun clearTrackSelection() {
        _selectedTrackIds.value = emptyList()
        _isSelectionMode.value = false
    }

    fun playSelectedSequentially() {
        val trackMap = allTracks.value.associateBy { it.id }
        val ordered = _selectedTrackIds.value.mapNotNull { trackMap[it] }
        if (ordered.isEmpty()) return
        playerController.playTracksSequentially(ordered, 0)
        clearTrackSelection()
        _snackbarMessage.value = "Playing ${ordered.size} tracks sequentially"
    }

    fun convertSelectionToPlaylist(
        name: String,
        description: String = "",
        playSequentially: Boolean = true
    ) {
        val ids = _selectedTrackIds.value
        if (ids.isEmpty()) return
        createPlaylistWithTracks(
            name = name,
            description = description,
            trackIds = ids,
            playSequentially = playSequentially
        )
        clearTrackSelection()
    }

    fun createPlaylistWithTracks(
        name: String,
        description: String = "",
        trackIds: List<String>,
        playSequentially: Boolean = true
    ) {
        if (trackIds.isEmpty()) return
        viewModelScope.launch {
            val cleanName = name.trim().ifEmpty { "Curated Mix" }
            repository.createPlaylistWithTracks(cleanName, description, trackIds)
            val trackMap = allTracks.value.associateBy { it.id }
            val orderedTracks = trackIds.mapNotNull { trackMap[it] }
            if (playSequentially && orderedTracks.isNotEmpty()) {
                playerController.playTracksSequentially(orderedTracks, 0)
                _snackbarMessage.value = "Created \"$cleanName\" (${orderedTracks.size} songs) — playing 1 by 1"
            } else {
                _snackbarMessage.value = "Created playlist \"$cleanName\" with ${orderedTracks.size} songs"
            }
        }
    }

    fun addToQueue(track: Track) {
        playerController.addToQueue(track)
        _snackbarMessage.value = "Added \"${track.title}\" to queue"
    }

    fun playNext(track: Track) {
        playerController.playNext(track)
        _snackbarMessage.value = "\"${track.title}\" will play next"
    }

    fun toggleFavorite(trackId: String) {
        viewModelScope.launch {
            val isFav = favoriteTrackIds.value.contains(trackId)
            repository.toggleFavorite(trackId, isFav)
        }
    }

    fun toggleFollowArtist(artistId: String) {
        viewModelScope.launch {
            val isFollowing = followedArtistIds.value.contains(artistId)
            repository.toggleFollowArtist(artistId, isFollowing)
        }
    }

    fun createPlaylist(name: String, description: String = "", initialTrackId: String? = null) {
        viewModelScope.launch {
            val newId = repository.createPlaylist(name, description)
            if (initialTrackId != null) {
                repository.addTrackToPlaylist(newId, initialTrackId)
            }
            _snackbarMessage.value = "Playlist \"$name\" created"
        }
    }

    fun updatePlaylist(playlistId: Long, name: String, description: String) {
        viewModelScope.launch {
            repository.updatePlaylist(playlistId, name, description)
            _snackbarMessage.value = "Playlist updated"
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
            _snackbarMessage.value = "Playlist deleted"
        }
    }

    fun addTrackToPlaylist(playlistId: Long, trackId: String) {
        viewModelScope.launch {
            repository.addTrackToPlaylist(playlistId, trackId)
            _snackbarMessage.value = "Added to playlist"
        }
    }

    fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        viewModelScope.launch {
            repository.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    fun toggleDownload(track: Track) {
        val isDownloaded = downloadedTrackIds.value.contains(track.id)
        viewModelScope.launch {
            if (isDownloaded) {
                repository.removeDownload(track.id)
                _snackbarMessage.value = "Removed offline download"
            } else {
                _downloadingTrackIds.value = _downloadingTrackIds.value + track.id
                val result = repository.downloadTrack(track)
                _downloadingTrackIds.value = _downloadingTrackIds.value - track.id
                _snackbarMessage.value = if (result.isSuccess) {
                    "Downloaded \"${track.title}\" for offline playback"
                } else {
                    "Download failed: ${result.exceptionOrNull()?.message ?: "Unknown error"}"
                }
            }
        }
    }

    fun downloadAlbum(tracks: List<Track>) {
        viewModelScope.launch {
            tracks.forEach { track ->
                if (!downloadedTrackIds.value.contains(track.id)) {
                    _downloadingTrackIds.value = _downloadingTrackIds.value + track.id
                    repository.downloadTrack(track)
                    _downloadingTrackIds.value = _downloadingTrackIds.value - track.id
                }
            }
            _snackbarMessage.value = "Album saved for offline playback"
        }
    }

    fun importLocalAudio(uri: Uri) {
        viewModelScope.launch {
            val res = repository.importLocalAudio(uri)
            if (res.isSuccess) {
                val track = res.getOrThrow()
                _snackbarMessage.value = "Imported \"${track.title}\""
                playTrack(track, allTracks.value + track)
            } else {
                _snackbarMessage.value = "Could not import audio file"
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _snackbarMessage.value = "Listening history cleared"
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearImageAndHttpCache()
            _storageStats.value = repository.getStorageStats(downloadedTracks.value.size)
            _snackbarMessage.value = "Cache cleared"
        }
    }

    fun clearAllDownloads() {
        viewModelScope.launch {
            repository.clearAllDownloads()
            _storageStats.value = repository.getStorageStats(0)
            _snackbarMessage.value = "All offline downloads removed"
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun setAccentPalette(palette: AccentPalette) {
        viewModelScope.launch { preferencesManager.setAccentPalette(palette) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setUseDynamicColor(enabled) }
    }

    fun setAudioQuality(quality: AudioQuality) {
        viewModelScope.launch { preferencesManager.setAudioQuality(quality) }
    }

    fun setDataSaverMode(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setDataSaverMode(enabled) }
    }

    fun setListenerName(name: String) {
        viewModelScope.launch { preferencesManager.setListenerName(name) }
    }

    fun setSleepTimer(option: SleepTimerOption) {
        playerController.setSleepTimer(option)
        _snackbarMessage.value = when (option) {
            SleepTimerOption.OFF -> "Sleep timer cancelled"
            SleepTimerOption.END_OF_TRACK -> "Playback will pause after this track"
            else -> "Sleep timer set for ${option.label}"
        }
    }

    fun setEqualizerEnabled(enabled: Boolean) = playerController.setEqualizerEnabled(enabled)
    fun applyEqualizerPreset(preset: EqualizerPreset) = playerController.applyEqualizerPreset(preset)
    fun setEqualizerBand(bandIndex: Int, levelMb: Int) = playerController.setEqualizerBand(bandIndex, levelMb)

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    val syncBackendName: String
        get() = repository.syncBackend.backendName

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MusicFlowApplication
                MusicFlowViewModel(
                    repository = app.musicRepository,
                    preferencesManager = app.preferencesManager,
                    playerController = app.playerController
                )
            }
        }
    }
}
