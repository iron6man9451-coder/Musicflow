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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GenreCategory
import com.example.model.MoodCategory
import com.example.model.Track
import com.example.ui.components.TrackRowItem

@Composable
fun ExploreScreen(
    genres: List<GenreCategory>,
    moods: List<MoodCategory>,
    onlineTracks: List<Track>,
    onlineStatusMessage: String?,
    currentTrackId: String?,
    favoriteIds: Set<String>,
    downloadedIds: Set<String>,
    downloadingIds: Set<String>,
    isSelectionMode: Boolean,
    selectedTrackIds: List<String>,
    onGenreClick: (GenreCategory) -> Unit,
    onMoodClick: (MoodCategory) -> Unit,
    onRefreshOnline: () -> Unit,
    onImportLocalAudio: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMoreTrackClick: (Track) -> Unit,
    onToggleTrackSelection: (String) -> Unit,
    onLongPressTrack: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("explore_screen"),
        contentPadding = PaddingValues(bottom = 140.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("Explore", style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Genres, moods, legal open-artist streams & local files",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // User-Provided Local Audio Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AudioFile,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Import Your Own Music", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Play MP3, M4A, FLAC, WAV or OGG files from your device",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onImportLocalAudio,
                        modifier = Modifier.testTag("explore_import_audio_btn")
                    ) {
                        Text("Add")
                    }
                }
            }
        }

        // Mood Categories
        item {
            SectionHeader(title = "Moods & Moments", subtitle = "Curated vibes for every hour")
        }
        items(moods.chunked(2), key = { row -> row.joinToString { it.id } }) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { mood ->
                    val baseColor = Color(mood.colorHex)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(86.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(baseColor.copy(alpha = 0.85f), baseColor.copy(alpha = 0.35f))
                                )
                            )
                            .clickable { onMoodClick(mood) }
                            .padding(14.dp)
                            .testTag("explore_mood_${mood.id}")
                    ) {
                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                            Text(
                                text = mood.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = mood.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Genre Browsing
        item {
            SectionHeader(title = "Browse Genres", subtitle = "Tap a genre to filter tracks")
        }
        items(genres.chunked(2), key = { row -> row.joinToString { it.id } }) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { genre ->
                    val accent = Color(genre.colorHex)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onGenreClick(genre) }
                            .testTag("explore_genre_${genre.id}"),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accent)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(genre.title, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Legal Open-Catalog Streaming Provider (Audius Discovery)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 20.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Open Artist Streams", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "Legal Creative Commons / Audius Open API",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onRefreshOnline,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_online_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh online catalog")
                }
            }
        }

        if (onlineTracks.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = onlineStatusMessage
                            ?: "Tap refresh to fetch legal open-licensed tracks when online.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(onlineTracks, key = { "online_${it.id}" }) { track ->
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
                        else onPlayTrack(track, onlineTracks)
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
