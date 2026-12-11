package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Album
import com.example.model.MoodCategory
import com.example.model.Track
import com.example.ui.components.ArtworkImage
import com.example.ui.components.TrackRowItem
import com.example.ui.viewmodel.HomeFeedState

@Composable
fun HomeScreen(
    feed: HomeFeedState,
    listenerName: String,
    currentTrackId: String?,
    favoriteIds: Set<String>,
    downloadedIds: Set<String>,
    downloadingIds: Set<String>,
    isSelectionMode: Boolean,
    selectedTrackIds: List<String>,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayShuffled: (List<Track>) -> Unit,
    onMoodClick: (MoodCategory) -> Unit,
    onAlbumClick: (String) -> Unit,
    onArtistClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMoreTrackClick: (Track) -> Unit,
    onToggleTrackSelection: (String) -> Unit,
    onLongPressTrack: (String) -> Unit,
    onEnterSelectionMode: () -> Unit,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 140.dp)
    ) {
        // Header + Hero Banner
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "Welcome back, $listenerName",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Soundtrack Your Flow",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(188.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_discover_1797006857724),
                        contentDescription = "MusicFlow Discover Studio Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color(0xFF0D0F18).copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "HI-FI CURATED RADIO",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Midnight Frequencies",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    feed.trending.firstOrNull()?.let { onPlayTrack(it, feed.trending) }
                                },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("hero_play_mix_btn")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Play Mix")
                            }
                            FilledTonalButton(
                                onClick = {
                                    if (feed.recommended.isNotEmpty()) onPlayShuffled(feed.recommended)
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("hero_shuffle_btn")
                            ) {
                                Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Shuffle")
                            }
                        }
                    }
                }
            }
        }

        // Mood Quick Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(feed.moods, key = { it.id }) { mood ->
                    AssistChip(
                        onClick = { onMoodClick(mood) },
                        label = { Text(mood.title) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("mood_chip_${mood.id}")
                    )
                }
                item {
                    AssistChip(
                        onClick = onNavigateToExplore,
                        label = { Text("Explore All") },
                        leadingIcon = {
                            Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        shape = RoundedCornerShape(50)
                    )
                }
            }
        }

        // Recently Played (if non-empty)
        if (feed.recentlyPlayed.isNotEmpty()) {
            item {
                SectionHeader(title = "Recently Played", subtitle = "Pick up where you left off")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(feed.recentlyPlayed.take(10), key = { "recent_${it.id}" }) { track ->
                        CompactTrackCard(
                            track = track,
                            isPlayingNow = track.id == currentTrackId,
                            onClick = { onPlayTrack(track, feed.recentlyPlayed) }
                        )
                    }
                }
            }
        }

        // New Releases (Albums)
        item {
            SectionHeader(title = "New Releases", subtitle = "Fresh albums & studio sessions")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(feed.albums, key = { it.id }) { album ->
                    AlbumShelfCard(album = album, onClick = { onAlbumClick(album.id) })
                }
            }
        }

        // Trending Songs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "Trending Now",
                    subtitle = "Long-press songs to build a playlist"
                )
                TextButton(
                    onClick = onEnterSelectionMode,
                    modifier = Modifier
                        .padding(end = 10.dp, top = 12.dp)
                        .testTag("home_select_songs_btn")
                ) {
                    Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isSelectionMode) "Selecting" else "Select")
                }
            }
        }
        items(feed.trending.take(6), key = { "trend_${it.id}" }) { track ->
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
                    else onPlayTrack(track, feed.trending)
                },
                onLongClick = { onLongPressTrack(track.id) },
                onToggleFavorite = { onToggleFavorite(track.id) },
                onMoreClick = { onMoreTrackClick(track) },
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        // Featured Artists
        item {
            SectionHeader(title = "Featured Artists", subtitle = "Tap to explore discography & follow")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(feed.artists, key = { it.id }) { artist ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(108.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onArtistClick(artist.id) }
                            .padding(6.dp)
                            .testTag("home_artist_${artist.id}")
                    ) {
                        ArtworkImage(
                            artworkResId = artist.artworkResId,
                            artworkUrl = artist.artworkUrl,
                            accentHex = artist.accentHex,
                            contentDescription = artist.name,
                            modifier = Modifier.size(88.dp),
                            shape = CircleShape
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = artist.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = artist.genre,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Most Played
        if (feed.mostPlayed.isNotEmpty()) {
            item {
                SectionHeader(title = "Your Most Played", subtitle = "Top rotation tracks")
            }
            items(feed.mostPlayed.take(5), key = { "most_${it.first.id}" }) { (track, count) ->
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
                        else onPlayTrack(track, feed.mostPlayed.map { it.first })
                    },
                    onLongClick = { onLongPressTrack(track.id) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onMoreClick = { onMoreTrackClick(track) },
                    subtitleOverride = "${track.artistName} • $count plays",
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        // Recommended For You
        item {
            SectionHeader(title = "Recommended For You", subtitle = "Tailored sonic atmosphere")
        }
        items(feed.recommended.take(6), key = { "rec_${it.id}" }) { track ->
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
                    else onPlayTrack(track, feed.recommended)
                },
                onLongClick = { onLongPressTrack(track.id) },
                onToggleFavorite = { onToggleFavorite(track.id) },
                onMoreClick = { onMoreTrackClick(track) },
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompactTrackCard(
    track: Track,
    isPlayingNow: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(134.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        ArtworkImage(
            artworkResId = track.artworkResId,
            artworkUrl = track.artworkUrl,
            accentHex = track.accentHex,
            contentDescription = track.title,
            modifier = Modifier.size(126.dp),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = track.title,
            style = MaterialTheme.typography.titleSmall,
            color = if (isPlayingNow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = track.artistName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AlbumShelfCard(
    album: Album,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("album_card_${album.id}"),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            ArtworkImage(
                artworkResId = album.artworkResId,
                artworkUrl = album.artworkUrl,
                accentHex = album.accentHex,
                contentDescription = album.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = album.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${album.artistName} • ${album.year}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
