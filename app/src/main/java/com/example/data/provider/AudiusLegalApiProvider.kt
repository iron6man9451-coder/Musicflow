package com.example.data.provider

import android.util.Log
import com.example.model.Track
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AudiusTrackListResponse(
    val data: List<AudiusTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AudiusTrackDto(
    val id: String = "",
    val title: String = "",
    val genre: String? = null,
    val mood: String? = null,
    val duration: Int = 0,
    val user: AudiusUserDto? = null,
    val artwork: AudiusArtworkDto? = null,
    @Json(name = "is_streamable") val isStreamable: Boolean? = true
)

@JsonClass(generateAdapter = true)
data class AudiusUserDto(
    val id: String = "",
    val name: String = "",
    val handle: String = ""
)

@JsonClass(generateAdapter = true)
data class AudiusArtworkDto(
    @Json(name = "150x150") val small: String? = null,
    @Json(name = "480x480") val medium: String? = null,
    @Json(name = "1000x1000") val large: String? = null
)

interface AudiusApiService {
    @GET("v1/tracks/trending")
    suspend fun getTrendingTracks(
        @Query("app_name") appName: String = "MusicFlow",
        @Query("limit") limit: Int = 12
    ): AudiusTrackListResponse

    @GET("v1/tracks/search")
    suspend fun searchTracks(
        @Query("query") query: String,
        @Query("app_name") appName: String = "MusicFlow",
        @Query("limit") limit: Int = 12
    ): AudiusTrackListResponse
}

/**
 * Legal open-streaming provider using the public Audius Discovery API
 * (artist-uploaded Creative Commons / open-licensed tracks).
 */
class AudiusLegalApiProvider : MusicProvider {
    override val providerId: String = "audius_open"
    override val displayName: String = "Audius Open Catalog"

    private val api: AudiusApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        Retrofit.Builder()
            .baseUrl("https://discoveryprovider.audius.co/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AudiusApiService::class.java)
    }

    override suspend fun fetchCatalog(): ProviderCatalog {
        return try {
            val response = api.getTrendingTracks()
            val mapped = response.data
                .filter { it.id.isNotBlank() && it.title.isNotBlank() && (it.isStreamable != false) }
                .map { it.toDomainTrack(isTrending = true) }
            ProviderCatalog(tracks = mapped)
        } catch (e: Exception) {
            Log.w("AudiusProvider", "Unable to reach Audius discovery API: ${e.message}")
            ProviderCatalog()
        }
    }

    override suspend fun searchTracks(query: String): List<Track> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()
        return try {
            val response = api.searchTracks(query = trimmed)
            response.data
                .filter { it.id.isNotBlank() && it.title.isNotBlank() && (it.isStreamable != false) }
                .map { it.toDomainTrack(isTrending = false) }
        } catch (e: Exception) {
            Log.w("AudiusProvider", "Audius search unavailable: ${e.message}")
            emptyList()
        }
    }

    private fun AudiusTrackDto.toDomainTrack(isTrending: Boolean): Track {
        val artistName = user?.name?.takeIf { it.isNotBlank() } ?: "Independent Artist"
        val artistId = "audius_artist_${user?.id?.ifBlank { "unknown" } ?: "unknown"}"
        val artworkUrl = artwork?.large ?: artwork?.medium ?: artwork?.small
        return Track(
            id = "audius_$id",
            title = title,
            artistId = artistId,
            artistName = artistName,
            albumId = "audius_single_$id",
            albumTitle = "${genre ?: "Open"} Single",
            genre = genre?.takeIf { it.isNotBlank() } ?: "Electronic",
            mood = mood?.takeIf { it.isNotBlank() } ?: "Energize",
            durationMs = (duration.coerceAtLeast(30) * 1000L),
            streamUrl = "https://discoveryprovider.audius.co/v1/tracks/$id/stream?app_name=MusicFlow",
            artworkUrl = artworkUrl,
            accentHex = 0xFF00E5FF,
            isTrending = isTrending,
            isNewRelease = true,
            providerName = displayName,
            licenseNote = "Audius Open Artist Stream"
        )
    }
}
