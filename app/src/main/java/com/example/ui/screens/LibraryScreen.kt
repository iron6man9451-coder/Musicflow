package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DownloadedTrackEntity
import com.example.model.Artist
import com.example.model.PlaylistWithTracks
import com.example.model.Track
import com.example.ui.components.ArtworkImage
import com.example.ui.components.MultiSongPlaylistBuilderSheet
import com.example.ui.components.TrackRowItem
import com.example.ui.components.formatBytes

@Composable
fun LibraryScreen(
    playlists: List<PlaylistWithTracks>,
    allTracks: List<Track>,
    favoriteIds: Set<String>,
    downloadedTracks: List<DownloadedTrackEntity>,
    downloadedIds: Set<String>,
    downloadingIds: Set<String>,
    followedArtists: List<Artist>,
    recentlyPlayed: List<Track>,
    mostPlayed: List<Pair<Track, Int>>,
    importedTracks: List<Track>,
    currentTrackId: String?,
    isSelectionMode: Boolean,
    selectedTrackIds: List<String>,
    onCreatePlaylistWithTracks: (String, String, List<String>, Boolean) -> Unit,
    onPlaylistClick: (Long) -> Unit,
    onArtistClick: (String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlaySequentially: (List<Track>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRemoveDownload: (String) -> Unit,
    onMoreTrackClick: (Track) -> Unit,
    onToggleTrackSelection: (String) -> Unit,
    onLongPressTrack: (String) -> Unit,
    onEnterSelectionMode: () -> Unit,
    onClearHistory: () -> Unit,
    onImportLocalAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Playlists", "Favorites", "Downloads", "Artists", "History", "Local")
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showBuilderSheet by remember { mutableStateOf(false) }

    val favoriteTracks = remember(allTracks, favoriteIds) {
        allTracks.filter { favoriteIds.contains(it.id) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("library_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Library", style = MaterialTheme.typography.headlineLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = onImportLocalAudio,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("library_import_btn")
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import")
                }
                Button(
                    onClick = { showBuilderSheet = true },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("library_new_playlist_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Build Mix")
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs.size) { index ->
                FilterChip(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    label = { Text(tabs[index]) },
                    modifier = Modifier.testTag("library_tab_${tabs[index].lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 140.dp, top = 8.dp)
        ) {
            when (selectedTab) {
                // Playlists
                0 -> {
                    if (playlists.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                icon = Icons.AutoMirrored.Filled.QueueMusic,
                                title = "No playlists yet",
                                body = "Select multiple songs and convert them into a playlist that plays sequentially 1 by 1.",
                                actionLabel = "Select Songs & Build Playlist",
                                onAction = { showBuilderSheet = true }
                            )
                        }
                    } else {
                        items(playlists, key = { it.id }) { pl ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 5.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onPlaylistClick(pl.id) }
                                    .testTag("playlist_card_${pl.id}"),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val firstTrack = pl.tracks.firstOrNull()
                                    ArtworkImage(
                                        artworkResId = firstTrack?.artworkResId,
                                        artworkUrl = firstTrack?.artworkUrl,
                                        accentHex = firstTrack?.accentHex ?: 0xFFE5C17B,
                                        contentDescription = pl.name,
                                        modifier = Modifier.size(56.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${pl.tracks.size} tracks" +
                                                if (pl.description.isNotBlank()) " • ${pl.description}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (pl.tracks.isNotEmpty()) {
                                        TextButton(onClick = { onPlaySequentially(pl.tracks) }) {
                                            Text("Play")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // Favorites
                1 -> {
                    if (favoriteTracks.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                icon = Icons.Default.Favorite,
                                title = "No favorite songs yet",
                                body = "Tap the heart icon on any song or in the mini player to save it here."
                            )
                        }
                    } else {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${favoriteTracks.size} favorites", style = MaterialTheme.typography.labelLarge)
                                TextButton(onClick = onEnterSelectionMode) {
                                    Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Select")
                                }
                            }
                        }
                        items(favoriteTracks, key = { "fav_${it.id}" }) { track ->
                            val selIdx = selectedTrackIds.indexOf(track.id)
                            TrackRowItem(
                                track = track,
                                isPlayingNow = track.id == currentTrackId,
                                isFavorite = true,
                                isDownloaded = downloadedIds.contains(track.id),
                                isDownloading = downloadingIds.contains(track.id),
                                isSelectionMode = isSelectionMode,
                                isSelected = selIdx >= 0,
                                selectionOrder = if (selIdx >= 0) selIdx + 1 else null,
                                onClick = {
                                    if (isSelectionMode) onToggleTrackSelection(track.id)
                                    else onPlayTrack(track, favoriteTracks)
                                },
                                onLongClick = { onLongPressTrack(track.id) },
                                onToggleFavorite = { onToggleFavorite(track.id) },
                                onMoreClick = { onMoreTrackClick(track) },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
                // Downloads
                2 -> {
                    if (downloadedTracks.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                icon = Icons.Default.DownloadDone,
                                title = "No offline downloads",
                                body = "Open the options menu on any track or album and tap Download for offline listening."
                            )
                        }
                    } else {
                        val trackMap = allTracks.associateBy { it.id }
                        items(downloadedTracks, key = { "dl_${it.trackId}" }) { dl ->
                            val track = trackMap[dl.trackId]
                            if (track != null) {
                                val selIdx = selectedTrackIds.indexOf(track.id)
                                TrackRowItem(
                                    track = track,
                                    isPlayingNow = track.id == currentTrackId,
                                    isFavorite = favoriteIds.contains(track.id),
                                    isDownloaded = true,
                                    isDownloading = false,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = selIdx >= 0,
                                    selectionOrder = if (selIdx >= 0) selIdx + 1 else null,
                                    onClick = {
                                        if (isSelectionMode) onToggleTrackSelection(track.id)
                                        else {
                                            val offlineList = downloadedTracks.mapNotNull { trackMap[it.trackId] }
                                            onPlayTrack(track, offlineList)
                                        }
                                    },
                                    onLongClick = { onLongPressTrack(track.id) },
                                    onToggleFavorite = { onToggleFavorite(track.id) },
                                    onMoreClick = { onMoreTrackClick(track) },
                                    subtitleOverride = "${track.artistName} • ${formatBytes(dl.fileSizeBytes)} offline",
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dl.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${dl.artistName} • ${formatBytes(dl.fileSizeBytes)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRemoveDownload(dl.trackId) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove download")
                                    }
                                }
                            }
                        }
                    }
                }
                // Followed Artists
                3 -> {
                    if (followedArtists.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                icon = Icons.Default.MusicNote,
                                title = "No followed artists",
                                body = "Open an artist page from Home or Search and tap Follow to keep them here."
                            )
                        }
                    } else {
                        items(followedArtists, key = { "fa_${it.id}" }) { artist ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 5.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onArtistClick(artist.id) },
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ArtworkImage(
                                        artworkResId = artist.artworkResId,
                                        artworkUrl = artist.artworkUrl,
                                        accentHex = artist.accentHex,
                                        contentDescription = artist.name,
                                        modifier = Modifier.size(52.dp),
                                        shape = CircleShape
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(artist.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${artist.genre} • ${artist.monthlyListeners}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                // History
                4 -> {
                    if (recentlyPlayed.isEmpty() && mostPlayed.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                icon = Icons.Default.History,
                                title = "Listening history is empty",
                                body = "Tracks you play will appear here along with your most played rotation."
                            )
                        }
                    } else {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Recently Played", style = MaterialTheme.typography.titleLarge)
                                TextButton(onClick = onClearHistory) { Text("Clear History") }
                            }
                        }
                        items(recentlyPlayed, key = { "hist_rec_${it.id}" }) { track ->
                            val selIdx = selectedTrackIds.indexOf(track.id)
                            TrackRowItem(
                                track = track,
                                isPlayingNow = track.id == currentTrackId,
                                isFavorite = favoriteIds.contains(track.id),
                                isDownloaded = downloadedIds.contains(track.id),
                                isDownloading = downloadingIds.contains(track.id),
                                isSelectionMode = isSelectionMode,
                                isSelected = selIdx >= 0,
                                selectionOrder = if (selIdx >= 0) selIdx + 1 else null,
                                onClick = {
                                    if (isSelectionMode) onToggleTrackSelection(track.id)
                                    else onPlayTrack(track, recentlyPlayed)
                                },
                                onLongClick = { onLongPressTrack(track.id) },
                                onToggleFavorite = { onToggleFavorite(track.id) },
                                onMoreClick = { onMoreTrackClick(track) },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                        if (mostPlayed.isNotEmpty()) {
                            item { SectionHeader(title = "Most Played") }
                            items(mostPlayed, key = { "hist_most_${it.first.id}" }) { (track, count) ->
                                val selIdx = selectedTrackIds.indexOf(track.id)
                                TrackRowItem(
                                    track = track,
                                    isPlayingNow = track.id == currentTrackId,
                                    isFavorite = favoriteIds.contains(track.id),
                                    isDownloaded = downloadedIds.contains(track.id),
                                    isDownloading = downloadingIds.contains(track.id),
                                    isSelectionMode = isSelectionMode,
                                    isSelected = selIdx >= 0,
                                    selectionOrder = if (selIdx >= 0) selIdx + 1 else null,
                                    onClick = {
                                        if (isSelectionMode) onToggleTrackSelection(track.id)
                                        else onPlayTrack(track, mostPlayed.map { it.first })
                                    },
                                    onLongClick = { onLongPressTrack(track.id) },
                                    onToggleFavorite = { onToggleFavorite(track.id) },
                                    onMoreClick = { onMoreTrackClick(track) },
                                    subtitleOverride = "${track.artistName} • Played $count times",
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }
                // Imported Local Audio Files
                5 -> {
                    if (importedTracks.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                icon = Icons.Default.AudioFile,
                                title = "No imported local files",
                                body = "Add legal MP3, M4A, FLAC, or WAV files stored on your device.",
                                actionLabel = "Import Audio File",
                                onAction = onImportLocalAudio
                            )
                        }
                    } else {
                        items(importedTracks, key = { "imp_${it.id}" }) { track ->
                            val selIdx = selectedTrackIds.indexOf(track.id)
                            TrackRowItem(
                                track = track,
                                isPlayingNow = track.id == currentTrackId,
                                isFavorite = favoriteIds.contains(track.id),
                                isDownloaded = downloadedIds.contains(track.id),
                                isDownloading = downloadingIds.contains(track.id),
                                isSelectionMode = isSelectionMode,
                                isSelected = selIdx >= 0,
                                selectionOrder = if (selIdx >= 0) selIdx + 1 else null,
                                onClick = {
                                    if (isSelectionMode) onToggleTrackSelection(track.id)
                                    else onPlayTrack(track, importedTracks)
                                },
                                onLongClick = { onLongPressTrack(track.id) },
                                onToggleFavorite = { onToggleFavorite(track.id) },
                                onMoreClick = { onMoreTrackClick(track) },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBuilderSheet) {
        MultiSongPlaylistBuilderSheet(
            allTracks = allTracks,
            onDismiss = { showBuilderSheet = false },
            onCreatePlaylist = onCreatePlaylistWithTracks
        )
    }
}

@Composable
private fun EmptyLibraryCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}
