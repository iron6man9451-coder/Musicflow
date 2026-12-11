package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.DownloadedTrackEntity
import com.example.data.local.FavoriteTrackEntity
import com.example.data.local.FollowedArtistEntity
import com.example.data.local.ImportedTrackEntity
import com.example.data.local.ListeningHistoryEntity
import com.example.data.local.MusicDao
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackCrossRef
import com.example.data.provider.AudiusLegalApiProvider
import com.example.data.provider.BundledCatalogMusicProvider
import com.example.data.provider.MusicProvider
import com.example.data.provider.ProviderCatalog
import com.example.model.Album
import com.example.model.Artist
import com.example.model.GenreCategory
import com.example.model.MoodCategory
import com.example.model.PlaylistWithTracks
import com.example.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

data class StorageStats(
    val downloadsBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val downloadCount: Int = 0
)

/**
 * Abstraction for cloud sync (Firestore / Firebase Storage) so remote sync
 * can be plugged in seamlessly once Firebase is configured in the Firebase Console.
 */
interface CloudSyncBackend {
    val backendName: String
    val isCloudConfigured: Boolean
    suspend fun syncFavorites(favoriteIds: Set<String>)
    suspend fun syncPlaylists(playlists: List<PlaylistWithTracks>)
}

class LocalOfflineSyncBackend : CloudSyncBackend {
    override val backendName: String = "Local Offline Storage (Room)"
    override val isCloudConfigured: Boolean = false
    override suspend fun syncFavorites(favoriteIds: Set<String>) = Unit
    override suspend fun syncPlaylists(playlists: List<PlaylistWithTracks>) = Unit
}

class MusicRepository(
    private val context: Context,
    private val dao: MusicDao,
    private val bundledProvider: MusicProvider = BundledCatalogMusicProvider(),
    private val onlineProvider: MusicProvider = AudiusLegalApiProvider(),
    val syncBackend: CloudSyncBackend = LocalOfflineSyncBackend()
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val downloadsDir = File(context.filesDir, "downloads").apply { mkdirs() }

    private val _bundledCatalog = MutableStateFlow(ProviderCatalog())
    private val _onlineTracks = MutableStateFlow<List<Track>>(emptyList())
    private val _onlineStatusMessage = MutableStateFlow<String?>(null)
    val onlineStatusMessage: StateFlow<String?> = _onlineStatusMessage.asStateFlow()

    val importedTracksFlow: Flow<List<Track>> = dao.observeImportedTracks().map { list ->
        list.map { entity ->
            Track(
                id = entity.trackId,
                title = entity.title,
                artistId = "local_artist",
                artistName = entity.artistName,
                albumId = "local_album",
                albumTitle = entity.albumTitle,
                genre = entity.genre,
                mood = "Chill",
                durationMs = entity.durationMs,
                localUri = entity.uriString,
                accentHex = 0xFF10B981,
                providerName = "Device Audio File",
                licenseNote = "User-Provided Local Audio"
            )
        }
    }

    val allTracksFlow: Flow<List<Track>> = combine(
        _bundledCatalog,
        _onlineTracks,
        importedTracksFlow
    ) { bundled, online, imported ->
        (bundled.tracks + imported + online).distinctBy { it.id }
    }

    val albumsFlow: Flow<List<Album>> = _bundledCatalog.map { it.albums }
    val artistsFlow: Flow<List<Artist>> = _bundledCatalog.map { it.artists }
    val genresFlow: Flow<List<GenreCategory>> = _bundledCatalog.map { it.genres }
    val moodsFlow: Flow<List<MoodCategory>> = _bundledCatalog.map { it.moods }
    val onlineTracksFlow: Flow<List<Track>> = _onlineTracks.asStateFlow()

    val favoriteTrackIdsFlow: Flow<Set<String>> = dao.observeFavoriteIds().map { it.toSet() }
    val followedArtistIdsFlow: Flow<Set<String>> = dao.observeFollowedArtistIds().map { it.toSet() }
    val downloadedTracksFlow: Flow<List<DownloadedTrackEntity>> = dao.observeDownloadedTracks()
    val downloadedTrackIdsFlow: Flow<Set<String>> = downloadedTracksFlow.map { list -> list.map { it.trackId }.toSet() }

    val playlistsFlow: Flow<List<PlaylistWithTracks>> = combine(
        dao.observePlaylists(),
        dao.observeAllPlaylistTracks(),
        allTracksFlow
    ) { playlists, refs, allTracks ->
        val trackMap = allTracks.associateBy { it.id }
        playlists.map { pl ->
            val plTracks = refs
                .filter { it.playlistId == pl.id }
                .sortedBy { it.position }
                .mapNotNull { trackMap[it.trackId] }
            PlaylistWithTracks(
                id = pl.id,
                name = pl.name,
                description = pl.description,
                createdAt = pl.createdAt,
                tracks = plTracks
            )
        }
    }

    val recentlyPlayedFlow: Flow<List<Track>> = combine(
        dao.observeRecentlyPlayed(),
        allTracksFlow
    ) { history, tracks ->
        val map = tracks.associateBy { it.id }
        history.mapNotNull { map[it.trackId] }
    }

    val mostPlayedFlow: Flow<List<Pair<Track, Int>>> = combine(
        dao.observeMostPlayed(),
        allTracksFlow
    ) { history, tracks ->
        val map = tracks.associateBy { it.id }
        history.mapNotNull { entry -> map[entry.trackId]?.let { it to entry.playCount } }
    }

    suspend fun initializeCatalog(allowNetwork: Boolean) {
        val bundled = bundledProvider.fetchCatalog()
        _bundledCatalog.value = bundled
        if (allowNetwork) {
            refreshOnlineCatalog()
        }
    }

    suspend fun refreshOnlineCatalog() {
        val online = withContext(Dispatchers.IO) { onlineProvider.fetchCatalog() }
        if (online.tracks.isNotEmpty()) {
            _onlineTracks.value = online.tracks
            _onlineStatusMessage.value = null
        } else if (_onlineTracks.value.isEmpty()) {
            _onlineStatusMessage.value = "Offline mode: playing bundled & imported tracks"
        }
    }

    suspend fun searchOnlineTracks(query: String): List<Track> {
        val results = withContext(Dispatchers.IO) { onlineProvider.searchTracks(query) }
        if (results.isNotEmpty()) {
            _onlineTracks.value = (_onlineTracks.value + results).distinctBy { it.id }
        }
        return results
    }

    suspend fun toggleFavorite(trackId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.removeFavorite(trackId)
        } else {
            dao.addFavorite(FavoriteTrackEntity(trackId = trackId))
        }
    }

    suspend fun createPlaylist(name: String, description: String = ""): Long {
        val cleanName = name.trim().ifEmpty { "Untitled Mix" }
        return dao.insertPlaylist(
            PlaylistEntity(name = cleanName, description = description.trim())
        )
    }

    suspend fun createPlaylistWithTracks(
        name: String,
        description: String = "",
        trackIds: List<String>
    ): Long {
        val cleanName = name.trim().ifEmpty { "Curated Mix" }
        return dao.createPlaylistWithTracks(
            name = cleanName,
            description = description.trim(),
            trackIds = trackIds
        )
    }

    suspend fun updatePlaylist(playlistId: Long, name: String, description: String) {
        val cleanName = name.trim().ifEmpty { "Untitled Mix" }
        dao.updatePlaylist(
            PlaylistEntity(id = playlistId, name = cleanName, description = description.trim())
        )
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: String) {
        val nextPos = dao.nextPlaylistPosition(playlistId)
        dao.addTrackToPlaylist(
            PlaylistTrackCrossRef(playlistId = playlistId, trackId = trackId, position = nextPos)
        )
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun recordPlay(track: Track) {
        val existing = dao.getHistoryForTrack(track.id)
        dao.upsertHistory(
            ListeningHistoryEntity(
                trackId = track.id,
                playCount = (existing?.playCount ?: 0) + 1,
                lastPlayedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }

    suspend fun toggleFollowArtist(artistId: String, currentlyFollowing: Boolean) {
        if (currentlyFollowing) {
            dao.unfollowArtist(artistId)
        } else {
            dao.followArtist(FollowedArtistEntity(artistId = artistId))
        }
    }

    suspend fun resolveOfflineUri(trackId: String): String? {
        val entity = dao.getDownloadedTrack(trackId) ?: return null
        val file = File(entity.localFilePath)
        return if (file.exists() && file.length() > 0L) Uri.fromFile(file).toString() else null
    }

    suspend fun downloadTrack(track: Track): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val destFile = File(downloadsDir, "${track.id}.audio")
            when {
                track.rawResId != null -> {
                    context.resources.openRawResource(track.rawResId).use { input ->
                        FileOutputStream(destFile).use { output -> input.copyTo(output) }
                    }
                }
                !track.localUri.isNullOrBlank() -> {
                    context.contentResolver.openInputStream(Uri.parse(track.localUri))?.use { input ->
                        FileOutputStream(destFile).use { output -> input.copyTo(output) }
                    } ?: error("Cannot read local audio file")
                }
                !track.streamUrl.isNullOrBlank() -> {
                    val req = Request.Builder().url(track.streamUrl).build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) error("HTTP ${resp.code} downloading track")
                        val body = resp.body ?: error("Empty download response")
                        body.byteStream().use { input ->
                            FileOutputStream(destFile).use { output -> input.copyTo(output) }
                        }
                    }
                }
                else -> error("No downloadable source")
            }

            dao.insertDownloadedTrack(
                DownloadedTrackEntity(
                    trackId = track.id,
                    title = track.title,
                    artistName = track.artistName,
                    albumTitle = track.albumTitle,
                    durationMs = track.durationMs,
                    localFilePath = destFile.absolutePath,
                    fileSizeBytes = destFile.length()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeDownload(trackId: String) = withContext(Dispatchers.IO) {
        dao.getDownloadedTrack(trackId)?.let { entity ->
            File(entity.localFilePath).delete()
        }
        dao.deleteDownloadedTrack(trackId)
    }

    suspend fun clearAllDownloads() = withContext(Dispatchers.IO) {
        downloadsDir.listFiles()?.forEach { it.delete() }
        dao.clearAllDownloads()
    }

    suspend fun clearImageAndHttpCache() = withContext(Dispatchers.IO) {
        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
    }

    suspend fun getStorageStats(downloadCount: Int): StorageStats = withContext(Dispatchers.IO) {
        val dlBytes = downloadsDir.listFiles()?.sumOf { it.length() } ?: 0L
        val cacheBytes = calculateDirSize(context.cacheDir)
        StorageStats(downloadsBytes = dlBytes, cacheBytes = cacheBytes, downloadCount = downloadCount)
    }

    private fun calculateDirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        return dir.listFiles()?.sumOf { calculateDirSize(it) } ?: 0L
    }

    suspend fun importLocalAudio(uri: Uri): Result<Track> = withContext(Dispatchers.IO) {
        try {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Non-persistable URI from some document providers; still readable during session
            }

            val retriever = MediaMetadataRetriever()
            var title = queryDisplayName(uri) ?: "Imported Audio"
            var artist = "Local Artist"
            var album = "Device Library"
            var genre = "Local"
            var durationMs = 0L

            try {
                retriever.setDataSource(context, uri)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?.takeIf { it.isNotBlank() }?.let { title = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.takeIf { it.isNotBlank() }?.let { artist = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                    ?.takeIf { it.isNotBlank() }?.let { album = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
                    ?.takeIf { it.isNotBlank() }?.let { genre = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.let { durationMs = it }
            } finally {
                retriever.release()
            }

            val trackId = "local_${UUID.randomUUID().toString().take(8)}"
            val entity = ImportedTrackEntity(
                trackId = trackId,
                title = title,
                artistName = artist,
                albumTitle = album,
                genre = genre,
                durationMs = durationMs.coerceAtLeast(1000L),
                uriString = uri.toString()
            )
            dao.insertImportedTrack(entity)

            val track = Track(
                id = trackId,
                title = title,
                artistId = "local_artist",
                artistName = artist,
                albumId = "local_album",
                albumTitle = album,
                genre = genre,
                mood = "Chill",
                durationMs = entity.durationMs,
                localUri = uri.toString(),
                accentHex = 0xFF10B981,
                providerName = "Device Audio File",
                licenseNote = "User-Provided Local Audio"
            )
            Result.success(track)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx)?.substringBeforeLast(".") else null
                } else null
            }
    }
}
