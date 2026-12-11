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
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.GenreCategory
import com.example.model.MoodCategory
import com.example.model.Track
import com.example.ui.components.ArtworkImage
import com.example.ui.components.TrackRowItem
import com.example.ui.viewmodel.SearchResultsState

@Composable
fun SearchScreen(
    state: SearchResultsState,
    genres: List<GenreCategory>,
    moods: List<MoodCategory>,
    currentTrackId: String?,
    favoriteIds: Set<String>,
    downloadedIds: Set<String>,
    downloadingIds: Set<String>,
    isSelectionMode: Boolean,
    selectedTrackIds: List<String>,
    onQueryChange: (String) -> Unit,
    onSelectMood: (String?) -> Unit,
    onSelectGenre: (String?) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMoreTrackClick: (Track) -> Unit,
    onToggleTrackSelection: (String) -> Unit,
    onLongPressTrack: (String) -> Unit,
    onSelectAllMatching: (List<Track>) -> Unit,
    onArtistClick: (String) -> Unit,
    onAlbumClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("search_screen"),
        contentPadding = PaddingValues(bottom = 140.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("Search", style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Songs, artists, albums, moods...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("search_clear_btn")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }
        }

        if (state.isSearchingOnline) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
        }

        // Mood & Genre Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(moods, key = { "sm_${it.id}" }) { mood ->
                    val selected = state.selectedMoodFilter.equals(mood.title, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectMood(mood.title) },
                        label = { Text(mood.title) }
                    )
                }
                items(genres, key = { "sg_${it.id}" }) { genre ->
                    val selected = state.selectedGenreFilter.equals(genre.title, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectGenre(genre.title) },
                        label = { Text(genre.title) }
                    )
                }
            }
        }

        // Matching Artists
        if (state.artists.isNotEmpty()) {
            item {
                SectionHeader(title = "Artists")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.artists, key = { "sa_${it.id}" }) { artist ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onArtistClick(artist.id) },
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ArtworkImage(
                                    artworkResId = artist.artworkResId,
                                    artworkUrl = artist.artworkUrl,
                                    accentHex = artist.accentHex,
                                    contentDescription = artist.name,
                                    modifier = Modifier.size(32.dp),
                                    shape = CircleShape
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(artist.name, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
        }

        // Matching Albums
        if (state.albums.isNotEmpty()) {
            item {
                SectionHeader(title = "Albums")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.albums, key = { "salb_${it.id}" }) { album ->
                        Surface(
                            modifier = Modifier
                                .width(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onAlbumClick(album.id) },
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ArtworkImage(
                                    artworkResId = album.artworkResId,
                                    artworkUrl = album.artworkUrl,
                                    accentHex = album.accentHex,
                                    contentDescription = album.title,
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        album.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        album.artistName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Matching Songs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "Songs",
                    subtitle = "${state.tracks.size} matching tracks"
                )
                if (state.tracks.isNotEmpty()) {
                    TextButton(
                        onClick = { onSelectAllMatching(state.tracks) },
                        modifier = Modifier
                            .padding(end = 10.dp, top = 12.dp)
                            .testTag("search_select_all_btn")
                    ) {
                        Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Select All")
                    }
                }
            }
        }
        if (state.tracks.isEmpty()) {
            item {
                Text(
                    text = "No matching tracks found. Try clearing filters or importing local audio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                )
            }
        } else {
            items(state.tracks, key = { "st_${it.id}" }) { track ->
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
                        else onPlayTrack(track, state.tracks)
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
