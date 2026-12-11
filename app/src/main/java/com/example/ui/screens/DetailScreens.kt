package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Album
import com.example.model.Artist
import com.example.model.PlaylistWithTracks
import com.example.model.Track
import com.example.ui.components.ArtworkImage
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.TrackRowItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistDetailScreen(
    artist: Artist?,
    artistTracks: List<Track>,
    artistAlbums: List<Album>,
    isFollowing: Boolean,
    currentTrackId: String?,
    favoriteIds: Set<String>,
    downloadedIds: Set<String>,
    downloadingIds: Set<String>,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayShuffled: (List<Track>) -> Unit,
    onAlbumClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMoreTrackClick: (Track) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(artist?.name ?: "Artist") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("artist_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        if (artist == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Artist not found")
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("artist_detail_screen"),
            contentPadding = PaddingValues(bottom = 140.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(artist.accentHex).copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ArtworkImage(
                        artworkResId = artist.artworkResId,
                        artworkUrl = artist.artworkUrl,
                        accentHex = artist.accentHex,
                        contentDescription = artist.name,
                        modifier = Modifier.size(136.dp),
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(artist.name, style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "${artist.genre} • ${artist.monthlyListeners}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        artist.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { artistTracks.firstOrNull()?.let { onPlayTrack(it, artistTracks) } },
                            enabled = artistTracks.isNotEmpty()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play")
                        }
                        FilledTonalButton(
                            onClick = { if (artistTracks.isNotEmpty()) onPlayShuffled(artistTracks) },
                            enabled = artistTracks.isNotEmpty()
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shuffle")
                        }
                        OutlinedButton(
                            onClick = onToggleFollow,
                            modifier = Modifier.testTag("follow_artist_btn")
                        ) {
                            if (isFollowing) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Following")
                            } else {
                                Text("Follow")
                            }
                        }
                    }
                }
            }

            if (artistAlbums.isNotEmpty()) {
                item {
                    SectionHeader(title = "Albums")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(artistAlbums, key = { it.id }) { album ->
                            Column(
                                modifier = Modifier
                                    .width(136.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onAlbumClick(album.id) }
                                    .padding(4.dp)
                            ) {
                                ArtworkImage(
                                    artworkResId = album.artworkResId,
                                    artworkUrl = album.artworkUrl,
                                    accentHex = album.accentHex,
                                    contentDescription = album.title,
                                    modifier = Modifier.size(128.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(album.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${album.year}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item { SectionHeader(title = "Top Tracks") }
            items(artistTracks, key = { "art_tr_${it.id}" }) { track ->
                TrackRowItem(
                    track = track,
                    isPlayingNow = track.id == currentTrackId,
                    isFavorite = favoriteIds.contains(track.id),
                    isDownloaded = downloadedIds.contains(track.id),
                    isDownloading = downloadingIds.contains(track.id),
                    onClick = { onPlayTrack(track, artistTracks) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onMoreClick = { onMoreTrackClick(track) },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailScreen(
    album: Album?,
    tracks: List<Track>,
    currentTrackId: String?,
    favoriteIds: Set<String>,
    downloadedIds: Set<String>,
    downloadingIds: Set<String>,
    onBack: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayShuffled: (List<Track>) -> Unit,
    onDownloadAlbum: (List<Track>) -> Unit,
    onArtistClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMoreTrackClick: (Track) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(album?.title ?: "Album") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("album_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (album == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Album not found")
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("album_detail_screen"),
            contentPadding = PaddingValues(bottom = 140.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ArtworkImage(
                        artworkResId = album.artworkResId,
                        artworkUrl = album.artworkUrl,
                        accentHex = album.accentHex,
                        contentDescription = album.title,
                        modifier = Modifier.size(196.dp),
                        shape = RoundedCornerShape(20.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(album.title, style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = "${album.artistName} • ${album.genre} • ${album.year}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.clickable { onArtistClick(album.artistId) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { tracks.firstOrNull()?.let { onPlayTrack(it, tracks) } },
                            enabled = tracks.isNotEmpty()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play All")
                        }
                        FilledTonalButton(
                            onClick = { if (tracks.isNotEmpty()) onPlayShuffled(tracks) },
                            enabled = tracks.isNotEmpty()
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shuffle")
                        }
                        IconButton(
                            onClick = { onDownloadAlbum(tracks) },
                            modifier = Modifier.testTag("download_album_btn")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Download album offline")
                        }
                    }
                }
            }

            items(tracks, key = { "alb_tr_${it.id}" }) { track ->
                TrackRowItem(
                    track = track,
                    isPlayingNow = track.id == currentTrackId,
                    isFavorite = favoriteIds.contains(track.id),
                    isDownloaded = downloadedIds.contains(track.id),
                    isDownloading = downloadingIds.contains(track.id),
                    onClick = { onPlayTrack(track, tracks) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onMoreClick = { onMoreTrackClick(track) },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    playlist: PlaylistWithTracks?,
    currentTrackId: String?,
    favoriteIds: Set<String>,
    downloadedIds: Set<String>,
    downloadingIds: Set<String>,
    onBack: () -> Unit,
    onEditPlaylist: (Long, String, String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onRemoveTrack: (Long, String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayShuffled: (List<Track>) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(playlist?.name ?: "Playlist") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("playlist_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (playlist != null) {
                        IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("playlist_edit_btn")) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit playlist")
                        }
                        IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.testTag("playlist_delete_btn")) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete playlist")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (playlist == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Playlist not found")
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("playlist_detail_screen"),
            contentPadding = PaddingValues(bottom = 140.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val coverTrack = playlist.tracks.firstOrNull()
                    ArtworkImage(
                        artworkResId = coverTrack?.artworkResId,
                        artworkUrl = coverTrack?.artworkUrl,
                        accentHex = coverTrack?.accentHex ?: 0xFFFF4D6D,
                        contentDescription = playlist.name,
                        modifier = Modifier.size(164.dp),
                        shape = RoundedCornerShape(20.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(playlist.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    if (playlist.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            playlist.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "${playlist.tracks.size} tracks",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { if (playlist.tracks.isNotEmpty()) onPlayTrack(playlist.tracks.first(), playlist.tracks) },
                            enabled = playlist.tracks.isNotEmpty()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play 1-by-1")
                        }
                        FilledTonalButton(
                            onClick = { if (playlist.tracks.isNotEmpty()) onPlayShuffled(playlist.tracks) },
                            enabled = playlist.tracks.isNotEmpty()
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shuffle")
                        }
                    }
                }
            }

            if (playlist.tracks.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            "This playlist is empty. Tap the options menu (⋮) on any song to add it here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(playlist.tracks, key = { "pl_${playlist.id}_${it.id}" }) { track ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            TrackRowItem(
                                track = track,
                                isPlayingNow = track.id == currentTrackId,
                                isFavorite = favoriteIds.contains(track.id),
                                isDownloaded = downloadedIds.contains(track.id),
                                isDownloading = downloadingIds.contains(track.id),
                                onClick = { onPlayTrack(track, playlist.tracks) },
                                onToggleFavorite = { onToggleFavorite(track.id) },
                                onMoreClick = { onRemoveTrack(playlist.id, track.id) }
                            )
                        }
                        IconButton(onClick = { onRemoveTrack(playlist.id, track.id) }) {
                            Icon(
                                Icons.Default.RemoveCircleOutline,
                                contentDescription = "Remove from playlist",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && playlist != null) {
        CreatePlaylistDialog(
            initialName = playlist.name,
            initialDescription = playlist.description,
            titleText = "Edit Playlist",
            confirmLabel = "Save",
            onDismiss = { showEditDialog = false },
            onConfirm = { newName, newDesc ->
                onEditPlaylist(playlist.id, newName, newDesc)
                showEditDialog = false
            }
        )
    }

    if (showDeleteConfirm && playlist != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete \"${playlist.name}\"?") },
            text = { Text("This removes the playlist from your library. Downloaded tracks remain available.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePlaylist(playlist.id)
                        showDeleteConfirm = false
                        onBack()
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
