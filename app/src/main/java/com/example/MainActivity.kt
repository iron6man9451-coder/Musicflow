package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.model.Track
import com.example.ui.components.ConvertSelectionToPlaylistDialog
import com.example.ui.components.MiniPlayer
import com.example.ui.components.SelectionActionBar
import com.example.ui.components.TrackOptionsBottomSheet
import com.example.ui.navigation.AlbumRoute
import com.example.ui.navigation.ArtistRoute
import com.example.ui.navigation.EqualizerRoute
import com.example.ui.navigation.ExploreRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.LibraryRoute
import com.example.ui.navigation.NowPlayingRoute
import com.example.ui.navigation.PlaylistRoute
import com.example.ui.navigation.SearchRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.ArtistDetailScreen
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MusicFlowTheme
import com.example.ui.viewmodel.MusicFlowViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MusicFlowViewModel = viewModel(factory = MusicFlowViewModel.Factory)
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            MusicFlowTheme(
                themeMode = prefs.themeMode,
                accentPalette = prefs.accentPalette,
                useDynamicColor = prefs.useDynamicColor
            ) {
                MusicFlowApp(viewModel = viewModel)
            }
        }
    }
}

private data class TopLevelTab(
    val label: String,
    val route: Any,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun MusicFlowApp(viewModel: MusicFlowViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val homeFeed by viewModel.homeFeed.collectAsStateWithLifecycle()
    val searchState by viewModel.searchResults.collectAsStateWithLifecycle()
    val allTracks by viewModel.allTracks.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteTrackIds.collectAsStateWithLifecycle()
    val followedArtistIds by viewModel.followedArtistIds.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val downloadedIds by viewModel.downloadedTrackIds.collectAsStateWithLifecycle()
    val downloadedTracks by viewModel.downloadedTracks.collectAsStateWithLifecycle()
    val downloadingIds by viewModel.downloadingTrackIds.collectAsStateWithLifecycle()
    val importedTracks by viewModel.importedTracks.collectAsStateWithLifecycle()
    val onlineTracks by viewModel.onlineTracks.collectAsStateWithLifecycle()
    val onlineStatusMessage by viewModel.onlineStatusMessage.collectAsStateWithLifecycle()
    val storageStats by viewModel.storageStats.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isSelectionMode by viewModel.isSelectionMode.collectAsStateWithLifecycle()
    val selectedTrackIds by viewModel.selectedTrackIds.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTrackForOptions by remember { mutableStateOf<Track?>(null) }
    var showConvertPlaylistDialog by remember { mutableStateOf(false) }

    // Graceful runtime notification permission request for media controls on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { _ -> }
    )
    var askedNotificationPermission by remember { mutableStateOf(false) }

    LaunchedEffect(playerState.isPlaying) {
        if (playerState.isPlaying && !askedNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askedNotificationPermission = true
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let { viewModel.importLocalAudio(it) }
        }
    )

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(playerState.errorMessage) {
        playerState.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
            viewModel.playerController.clearError()
        }
    }

    val tabs = remember {
        listOf(
            TopLevelTab("Home", HomeRoute, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            TopLevelTab("Explore", ExploreRoute, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
            TopLevelTab("Search", SearchRoute, Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
            TopLevelTab("Library", LibraryRoute, Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_library"),
            TopLevelTab("Settings", SettingsRoute, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
        )
    }

    val isFullScreenOverlay = currentDest?.hasRoute<NowPlayingRoute>() == true ||
        currentDest?.hasRoute<EqualizerRoute>() == true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isFullScreenOverlay && !useRail) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        SelectionActionBar(
                            visible = isSelectionMode,
                            selectedCount = selectedTrackIds.size,
                            onClearSelection = { viewModel.clearTrackSelection() },
                            onPlaySequentially = { viewModel.playSelectedSequentially() },
                            onConvertToPlaylist = { showConvertPlaylistDialog = true }
                        )
                        MiniPlayer(
                            playerState = playerState,
                            isFavorite = playerState.currentTrack?.let { favoriteIds.contains(it.id) } ?: false,
                            onExpand = { navController.navigate(NowPlayingRoute) },
                            onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                            onSkipNext = { viewModel.playerController.skipToNext() },
                            onSkipPrevious = { viewModel.playerController.skipToPrevious() },
                            onToggleFavorite = {
                                playerState.currentTrack?.let { viewModel.toggleFavorite(it.id) }
                            }
                        )
                        NavigationBar {
                            tabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    is HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
                                    is ExploreRoute -> currentDest?.hasRoute<ExploreRoute>() == true
                                    is SearchRoute -> currentDest?.hasRoute<SearchRoute>() == true
                                    is LibraryRoute -> currentDest?.hasRoute<LibraryRoute>() == true
                                    is SettingsRoute -> currentDest?.hasRoute<SettingsRoute>() == true
                                    else -> false
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!isFullScreenOverlay && useRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        tabs.forEach { tab ->
                            val selected = when (tab.route) {
                                is HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
                                is ExploreRoute -> currentDest?.hasRoute<ExploreRoute>() == true
                                is SearchRoute -> currentDest?.hasRoute<SearchRoute>() == true
                                is LibraryRoute -> currentDest?.hasRoute<LibraryRoute>() == true
                                is SettingsRoute -> currentDest?.hasRoute<SettingsRoute>() == true
                                else -> false
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (!isFullScreenOverlay) Modifier.windowInsetsPadding(WindowInsets.statusBars)
                                else Modifier
                            )
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                feed = homeFeed,
                                listenerName = preferences.listenerName,
                                currentTrackId = playerState.currentTrack?.id,
                                favoriteIds = favoriteIds,
                                downloadedIds = downloadedIds,
                                downloadingIds = downloadingIds,
                                isSelectionMode = isSelectionMode,
                                selectedTrackIds = selectedTrackIds,
                                onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                                onPlayShuffled = { list ->
                                    val shuffled = list.shuffled()
                                    viewModel.playTracks(shuffled, 0)
                                },
                                onMoodClick = { mood ->
                                    viewModel.selectMoodFilter(mood.title)
                                    navigateTopLevel(SearchRoute)
                                },
                                onAlbumClick = { albumId -> navController.navigate(AlbumRoute(albumId)) },
                                onArtistClick = { artistId -> navController.navigate(ArtistRoute(artistId)) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onMoreTrackClick = { selectedTrackForOptions = it },
                                onToggleTrackSelection = { viewModel.toggleTrackSelection(it) },
                                onLongPressTrack = { viewModel.startSelectionWith(it) },
                                onEnterSelectionMode = {
                                    if (isSelectionMode) viewModel.clearTrackSelection()
                                    else viewModel.enterSelectionMode()
                                },
                                onNavigateToExplore = { navigateTopLevel(ExploreRoute) }
                            )
                        }

                        composable<ExploreRoute> {
                            ExploreScreen(
                                genres = homeFeed.genres,
                                moods = homeFeed.moods,
                                onlineTracks = onlineTracks,
                                onlineStatusMessage = onlineStatusMessage,
                                currentTrackId = playerState.currentTrack?.id,
                                favoriteIds = favoriteIds,
                                downloadedIds = downloadedIds,
                                downloadingIds = downloadingIds,
                                isSelectionMode = isSelectionMode,
                                selectedTrackIds = selectedTrackIds,
                                onGenreClick = { genre ->
                                    viewModel.selectGenreFilter(genre.title)
                                    navigateTopLevel(SearchRoute)
                                },
                                onMoodClick = { mood ->
                                    viewModel.selectMoodFilter(mood.title)
                                    navigateTopLevel(SearchRoute)
                                },
                                onRefreshOnline = { viewModel.refreshOnlineCatalog() },
                                onImportLocalAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onMoreTrackClick = { selectedTrackForOptions = it },
                                onToggleTrackSelection = { viewModel.toggleTrackSelection(it) },
                                onLongPressTrack = { viewModel.startSelectionWith(it) }
                            )
                        }

                        composable<SearchRoute> {
                            SearchScreen(
                                state = searchState,
                                genres = homeFeed.genres,
                                moods = homeFeed.moods,
                                currentTrackId = playerState.currentTrack?.id,
                                favoriteIds = favoriteIds,
                                downloadedIds = downloadedIds,
                                downloadingIds = downloadingIds,
                                isSelectionMode = isSelectionMode,
                                selectedTrackIds = selectedTrackIds,
                                onQueryChange = { viewModel.updateSearchQuery(it) },
                                onSelectMood = { viewModel.selectMoodFilter(it) },
                                onSelectGenre = { viewModel.selectGenreFilter(it) },
                                onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onMoreTrackClick = { selectedTrackForOptions = it },
                                onToggleTrackSelection = { viewModel.toggleTrackSelection(it) },
                                onLongPressTrack = { viewModel.startSelectionWith(it) },
                                onSelectAllMatching = { viewModel.selectAllTracks(it) },
                                onArtistClick = { artistId -> navController.navigate(ArtistRoute(artistId)) },
                                onAlbumClick = { albumId -> navController.navigate(AlbumRoute(albumId)) }
                            )
                        }

                        composable<LibraryRoute> {
                            val followedArtists = remember(homeFeed.artists, followedArtistIds) {
                                homeFeed.artists.filter { followedArtistIds.contains(it.id) }
                            }
                            LibraryScreen(
                                playlists = playlists,
                                allTracks = allTracks,
                                favoriteIds = favoriteIds,
                                downloadedTracks = downloadedTracks,
                                downloadedIds = downloadedIds,
                                downloadingIds = downloadingIds,
                                followedArtists = followedArtists,
                                recentlyPlayed = homeFeed.recentlyPlayed,
                                mostPlayed = homeFeed.mostPlayed,
                                importedTracks = importedTracks,
                                currentTrackId = playerState.currentTrack?.id,
                                isSelectionMode = isSelectionMode,
                                selectedTrackIds = selectedTrackIds,
                                onCreatePlaylistWithTracks = { name, desc, ids, playSeq ->
                                    viewModel.createPlaylistWithTracks(name, desc, ids, playSeq)
                                },
                                onPlaylistClick = { id -> navController.navigate(PlaylistRoute(id)) },
                                onArtistClick = { id -> navController.navigate(ArtistRoute(id)) },
                                onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                                onPlaySequentially = { list -> viewModel.playTracksSequentially(list, 0) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onRemoveDownload = { id ->
                                    allTracks.find { it.id == id }?.let { viewModel.toggleDownload(it) }
                                },
                                onMoreTrackClick = { selectedTrackForOptions = it },
                                onToggleTrackSelection = { viewModel.toggleTrackSelection(it) },
                                onLongPressTrack = { viewModel.startSelectionWith(it) },
                                onEnterSelectionMode = {
                                    if (isSelectionMode) viewModel.clearTrackSelection()
                                    else viewModel.enterSelectionMode()
                                },
                                onClearHistory = { viewModel.clearHistory() },
                                onImportLocalAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) }
                            )
                        }

                        composable<SettingsRoute> {
                            SettingsScreen(
                                preferences = preferences,
                                storageStats = storageStats,
                                syncBackendName = viewModel.syncBackendName,
                                onThemeModeChange = { viewModel.setThemeMode(it) },
                                onAccentPaletteChange = { viewModel.setAccentPalette(it) },
                                onDynamicColorChange = { viewModel.setUseDynamicColor(it) },
                                onAudioQualityChange = { viewModel.setAudioQuality(it) },
                                onDataSaverChange = { viewModel.setDataSaverMode(it) },
                                onListenerNameChange = { viewModel.setListenerName(it) },
                                onClearCache = { viewModel.clearCache() },
                                onClearDownloads = { viewModel.clearAllDownloads() },
                                onOpenEqualizer = { navController.navigate(EqualizerRoute) }
                            )
                        }

                        composable<ArtistRoute> { entry ->
                            val route = entry.toRoute<ArtistRoute>()
                            val artist = homeFeed.artists.find { it.id == route.artistId }
                            val tracks = allTracks.filter { it.artistId == route.artistId }
                            val albums = homeFeed.albums.filter { it.artistId == route.artistId }
                            ArtistDetailScreen(
                                artist = artist,
                                artistTracks = tracks,
                                artistAlbums = albums,
                                isFollowing = followedArtistIds.contains(route.artistId),
                                currentTrackId = playerState.currentTrack?.id,
                                favoriteIds = favoriteIds,
                                downloadedIds = downloadedIds,
                                downloadingIds = downloadingIds,
                                onBack = { navController.popBackStack() },
                                onToggleFollow = { viewModel.toggleFollowArtist(route.artistId) },
                                onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                                onPlayShuffled = { list -> viewModel.playTracks(list.shuffled(), 0) },
                                onAlbumClick = { albumId -> navController.navigate(AlbumRoute(albumId)) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onMoreTrackClick = { selectedTrackForOptions = it }
                            )
                        }

                        composable<AlbumRoute> { entry ->
                            val route = entry.toRoute<AlbumRoute>()
                            val album = homeFeed.albums.find { it.id == route.albumId }
                            val tracks = allTracks.filter { it.albumId == route.albumId }
                            AlbumDetailScreen(
                                album = album,
                                tracks = tracks,
                                currentTrackId = playerState.currentTrack?.id,
                                favoriteIds = favoriteIds,
                                downloadedIds = downloadedIds,
                                downloadingIds = downloadingIds,
                                onBack = { navController.popBackStack() },
                                onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                                onPlayShuffled = { list -> viewModel.playTracks(list.shuffled(), 0) },
                                onDownloadAlbum = { list -> viewModel.downloadAlbum(list) },
                                onArtistClick = { artistId -> navController.navigate(ArtistRoute(artistId)) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onMoreTrackClick = { selectedTrackForOptions = it }
                            )
                        }

                        composable<PlaylistRoute> { entry ->
                            val route = entry.toRoute<PlaylistRoute>()
                            val playlist = playlists.find { it.id == route.playlistId }
                            PlaylistDetailScreen(
                                playlist = playlist,
                                currentTrackId = playerState.currentTrack?.id,
                                favoriteIds = favoriteIds,
                                downloadedIds = downloadedIds,
                                downloadingIds = downloadingIds,
                                onBack = { navController.popBackStack() },
                                onEditPlaylist = { id, name, desc -> viewModel.updatePlaylist(id, name, desc) },
                                onDeletePlaylist = { id -> viewModel.deletePlaylist(id) },
                                onRemoveTrack = { pid, tid -> viewModel.removeTrackFromPlaylist(pid, tid) },
                                onPlayTrack = { track, queue ->
                                    val idx = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
                                    viewModel.playTracksSequentially(queue, idx)
                                },
                                onPlayShuffled = { list -> viewModel.playTracks(list.shuffled(), 0) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) }
                            )
                        }

                        composable<NowPlayingRoute> {
                            NowPlayingScreen(
                                playerState = playerState,
                                isFavorite = playerState.currentTrack?.let { favoriteIds.contains(it.id) } ?: false,
                                isDownloaded = playerState.currentTrack?.let { downloadedIds.contains(it.id) } ?: false,
                                onCollapse = { navController.popBackStack() },
                                onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                                onSkipNext = { viewModel.playerController.skipToNext() },
                                onSkipPrevious = { viewModel.playerController.skipToPrevious() },
                                onSeekTo = { viewModel.playerController.seekTo(it) },
                                onToggleShuffle = { viewModel.playerController.toggleShuffle() },
                                onCycleRepeat = { viewModel.playerController.cycleRepeatMode() },
                                onPlaybackSpeedChange = { viewModel.playerController.setPlaybackSpeed(it) },
                                onSelectSleepTimer = { viewModel.setSleepTimer(it) },
                                onToggleFavorite = {
                                    playerState.currentTrack?.let { viewModel.toggleFavorite(it.id) }
                                },
                                onToggleDownload = {
                                    playerState.currentTrack?.let { viewModel.toggleDownload(it) }
                                },
                                onOpenEqualizer = { navController.navigate(EqualizerRoute) },
                                onJumpToQueueIndex = { viewModel.playerController.jumpToQueueIndex(it) },
                                onRemoveFromQueue = { viewModel.playerController.removeFromQueue(it) },
                                onMoveQueueItem = { f, t -> viewModel.playerController.moveQueueItem(f, t) },
                                onClearQueue = { viewModel.playerController.clearQueue() },
                                onMoreTrackOptions = { selectedTrackForOptions = it }
                            )
                        }

                        composable<EqualizerRoute> {
                            EqualizerScreen(
                                playerState = playerState,
                                preferences = preferences,
                                onBack = { navController.popBackStack() },
                                onToggleEnabled = { viewModel.setEqualizerEnabled(it) },
                                onSelectPreset = { viewModel.applyEqualizerPreset(it) },
                                onBandLevelChange = { idx, mb -> viewModel.setEqualizerBand(idx, mb) }
                            )
                        }
                    }

                    if (!isFullScreenOverlay && useRail) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            SelectionActionBar(
                                visible = isSelectionMode,
                                selectedCount = selectedTrackIds.size,
                                onClearSelection = { viewModel.clearTrackSelection() },
                                onPlaySequentially = { viewModel.playSelectedSequentially() },
                                onConvertToPlaylist = { showConvertPlaylistDialog = true }
                            )
                            MiniPlayer(
                                playerState = playerState,
                                isFavorite = playerState.currentTrack?.let { favoriteIds.contains(it.id) } ?: false,
                                onExpand = { navController.navigate(NowPlayingRoute) },
                                onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                                onSkipNext = { viewModel.playerController.skipToNext() },
                                onSkipPrevious = { viewModel.playerController.skipToPrevious() },
                                onToggleFavorite = {
                                    playerState.currentTrack?.let { viewModel.toggleFavorite(it.id) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConvertPlaylistDialog) {
        ConvertSelectionToPlaylistDialog(
            selectedCount = selectedTrackIds.size,
            onDismiss = { showConvertPlaylistDialog = false },
            onConfirm = { name, desc, playSeq ->
                viewModel.convertSelectionToPlaylist(name, desc, playSeq)
                showConvertPlaylistDialog = false
            }
        )
    }

    selectedTrackForOptions?.let { track ->
        TrackOptionsBottomSheet(
            track = track,
            isFavorite = favoriteIds.contains(track.id),
            isDownloaded = downloadedIds.contains(track.id),
            playlists = playlists,
            onDismiss = { selectedTrackForOptions = null },
            onPlayNext = { viewModel.playNext(track) },
            onAddToQueue = { viewModel.addToQueue(track) },
            onToggleFavorite = { viewModel.toggleFavorite(track.id) },
            onToggleDownload = { viewModel.toggleDownload(track) },
            onAddToPlaylist = { pid -> viewModel.addTrackToPlaylist(pid, track.id) },
            onCreatePlaylistWithTrack = { name ->
                viewModel.createPlaylist(name = name, initialTrackId = track.id)
            },
            onSelectMultipleSongs = { viewModel.startSelectionWith(track.id) },
            onGoToArtist = { navController.navigate(ArtistRoute(track.artistId)) },
            onGoToAlbum = { navController.navigate(AlbumRoute(track.albumId)) }
        )
    }
}
