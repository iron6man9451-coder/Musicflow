package com.example.data.provider

import com.example.R
import com.example.model.Album
import com.example.model.Artist
import com.example.model.GenreCategory
import com.example.model.LyricLine
import com.example.model.MoodCategory
import com.example.model.Track

data class ProviderCatalog(
    val tracks: List<Track> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val genres: List<GenreCategory> = emptyList(),
    val moods: List<MoodCategory> = emptyList()
)

interface MusicProvider {
    val providerId: String
    val displayName: String
    suspend fun fetchCatalog(): ProviderCatalog
    suspend fun searchTracks(query: String): List<Track>
}

class BundledCatalogMusicProvider : MusicProvider {
    override val providerId: String = "musicflow_curated"
    override val displayName: String = "MusicFlow Curated Studio"

    private val artists = listOf(
        Artist(
            id = "artist_kaelen",
            name = "Kaelen Vance",
            bio = "Nocturnal synthwave producer sculpting analog arpeggios, shimmering glass pads, and late-night city soundscapes.",
            genre = "Synthwave",
            monthlyListeners = "428K monthly listeners",
            artworkResId = R.drawable.img_album_neon_horizon_1797006857315,
            accentHex = 0xFFFF4D6D
        ),
        Artist(
            id = "artist_mira",
            name = "Mira Solis",
            bio = "Indie acoustic and warm tape-synth songwriter blending sunlit guitar harmonics with intimate analog warmth.",
            genre = "Acoustic Soul",
            monthlyListeners = "312K monthly listeners",
            artworkResId = R.drawable.img_album_velvet_echoes_1797006857304,
            accentHex = 0xFFFFB703
        ),
        Artist(
            id = "artist_vesper",
            name = "Vesper Drift",
            bio = "Ambient sound designer capturing glacial echoes, boreal textures, and tranquil deep-focus frequencies.",
            genre = "Ambient",
            monthlyListeners = "519K monthly listeners",
            artworkResId = R.drawable.img_album_solstice_drift_1797006857587,
            accentHex = 0xFF00E5FF
        ),
        Artist(
            id = "artist_lyra",
            name = "Lyra & The Tape Deck",
            bio = "Chillhop and lo-fi instrumental collective crafting dusty Rhodes chords and rain-soaked nocturnal beats.",
            genre = "Lo-Fi",
            monthlyListeners = "276K monthly listeners",
            artworkResId = R.drawable.img_hero_discover_1797006857724,
            accentHex = 0xFFA78BFA
        )
    )

    private val tracks = listOf(
        Track(
            id = "mf_neon_horizon",
            title = "Neon Horizon",
            artistId = "artist_kaelen",
            artistName = "Kaelen Vance",
            albumId = "album_neon_horizon",
            albumTitle = "Glass Skyline",
            genre = "Synthwave",
            mood = "Midnight Drive",
            durationMs = 32_000L,
            rawResId = R.raw.track_neon_horizon,
            artworkResId = R.drawable.img_album_neon_horizon_1797006857315,
            accentHex = 0xFFFF4D6D,
            isTrending = true,
            isNewRelease = true,
            isRecommended = true,
            lyrics = listOf(
                LyricLine(0L, "Raindrops trace the mirrored avenue"),
                LyricLine(5500L, "Coral neon breaking through the blue"),
                LyricLine(11000L, "Headlights humming in the midnight lane"),
                LyricLine(16500L, "Static fading in the silver rain"),
                LyricLine(22000L, "Follow the pulse beyond the skyline glow"),
                LyricLine(27500L, "Where the quiet frequencies flow")
            )
        ),
        Track(
            id = "mf_midnight_pulse",
            title = "Midnight Pulse",
            artistId = "artist_kaelen",
            artistName = "Kaelen Vance",
            albumId = "album_neon_horizon",
            albumTitle = "Glass Skyline",
            genre = "Electronic",
            mood = "Energize",
            durationMs = 32_000L,
            rawResId = R.raw.track_midnight_pulse,
            artworkResId = R.drawable.img_album_neon_horizon_1797006857315,
            accentHex = 0xFF00E5FF,
            isTrending = true,
            isRecommended = true,
            lyrics = listOf(
                LyricLine(0L, "Sub-bass breathing under iron skies"),
                LyricLine(6000L, "Every tower flickers as we rise"),
                LyricLine(12500L, "Clockwork rhythm in the neon haze"),
                LyricLine(19000L, "Lost inside the luminous maze"),
                LyricLine(25500L, "Hold the tempo till the dawn arrives")
            )
        ),
        Track(
            id = "mf_city_lights",
            title = "City Lights Echo",
            artistId = "artist_kaelen",
            artistName = "Kaelen Vance",
            albumId = "album_neon_horizon",
            albumTitle = "Glass Skyline",
            genre = "Synthwave",
            mood = "Midnight Drive",
            durationMs = 32_000L,
            rawResId = R.raw.track_city_lights,
            artworkResId = R.drawable.img_hero_discover_1797006857724,
            accentHex = 0xFFFF4D6D,
            isNewRelease = true,
            lyrics = listOf(
                LyricLine(0L, "Reflections shimmer on the wet concrete"),
                LyricLine(7000L, "A thousand voices in a steady beat"),
                LyricLine(14500L, "Chrome horizons stretching out of sight"),
                LyricLine(22000L, "Drifting weightless through the electric night")
            )
        ),
        Track(
            id = "mf_velvet_echoes",
            title = "Velvet Echoes",
            artistId = "artist_mira",
            artistName = "Mira Solis",
            albumId = "album_velvet_echoes",
            albumTitle = "Amber Analog",
            genre = "Acoustic Soul",
            mood = "Chill",
            durationMs = 32_000L,
            rawResId = R.raw.track_velvet_echoes,
            artworkResId = R.drawable.img_album_velvet_echoes_1797006857304,
            accentHex = 0xFFFFB703,
            isTrending = true,
            isNewRelease = true,
            isRecommended = true,
            lyrics = listOf(
                LyricLine(0L, "Golden dust upon the cedar keys"),
                LyricLine(6000L, "Morning shadows swaying in the breeze"),
                LyricLine(12000L, "Warm tape spinning slowly on the reel"),
                LyricLine(18500L, "Every chord remembers how we feel"),
                LyricLine(25000L, "Amber light through stained-glass windowpanes")
            )
        ),
        Track(
            id = "mf_amber_rain",
            title = "Amber Rain",
            artistId = "artist_mira",
            artistName = "Mira Solis",
            albumId = "album_velvet_echoes",
            albumTitle = "Amber Analog",
            genre = "Indie",
            mood = "Chill",
            durationMs = 32_000L,
            rawResId = R.raw.track_amber_rain,
            artworkResId = R.drawable.img_album_velvet_echoes_1797006857304,
            accentHex = 0xFFE11D48,
            isRecommended = true,
            lyrics = listOf(
                LyricLine(0L, "Soft percussion on the wooden eaves"),
                LyricLine(7500L, "Strings of honey through the autumn leaves"),
                LyricLine(15500L, "Stay a little longer in the glow"),
                LyricLine(23500L, "Let the quiet acoustic river flow")
            )
        ),
        Track(
            id = "mf_solstice_drift",
            title = "Solstice Drift",
            artistId = "artist_vesper",
            artistName = "Vesper Drift",
            albumId = "album_solstice_drift",
            albumTitle = "Boreal Silence",
            genre = "Ambient",
            mood = "Focus",
            durationMs = 32_000L,
            rawResId = R.raw.track_solstice_drift,
            artworkResId = R.drawable.img_album_solstice_drift_1797006857587,
            accentHex = 0xFF00E5FF,
            isTrending = true,
            isRecommended = true,
            lyrics = listOf(
                LyricLine(0L, "(Instrumental — Boreal Aurora Suite)"),
                LyricLine(10000L, "Breathe in the mist above the mountain lake"),
                LyricLine(20000L, "Emerald ribbons shimmer as the stars awake")
            )
        ),
        Track(
            id = "mf_aurora_waves",
            title = "Aurora Waves",
            artistId = "artist_vesper",
            artistName = "Vesper Drift",
            albumId = "album_solstice_drift",
            albumTitle = "Boreal Silence",
            genre = "Ambient",
            mood = "Late Night",
            durationMs = 32_000L,
            rawResId = R.raw.track_aurora_waves,
            artworkResId = R.drawable.img_album_solstice_drift_1797006857587,
            accentHex = 0xFF38BDF8,
            isNewRelease = true,
            lyrics = listOf(
                LyricLine(0L, "(Instrumental — Deep Focus Harmonics)"),
                LyricLine(12000L, "Drifting slowly across quiet northern waters"),
                LyricLine(24000L, "Stillness echoing beneath the polar sky")
            )
        ),
        Track(
            id = "mf_starlight_lofi",
            title = "Starlight Lo-Fi",
            artistId = "artist_lyra",
            artistName = "Lyra & The Tape Deck",
            albumId = "album_tape_sessions",
            albumTitle = "Tape Deck Sessions",
            genre = "Lo-Fi",
            mood = "Focus",
            durationMs = 32_000L,
            rawResId = R.raw.track_starlight_lofi,
            artworkResId = R.drawable.img_hero_discover_1797006857724,
            accentHex = 0xFFA78BFA,
            isTrending = true,
            isNewRelease = true,
            isRecommended = true,
            lyrics = listOf(
                LyricLine(0L, "Warm vinyl crackle in the study room"),
                LyricLine(7000L, "Midnight coffee and the jasmine bloom"),
                LyricLine(14500L, "Soft electric piano notes unfold"),
                LyricLine(22500L, "Turning quiet hours into gold")
            )
        )
    )

    private val albums = listOf(
        Album(
            id = "album_neon_horizon",
            title = "Glass Skyline",
            artistId = "artist_kaelen",
            artistName = "Kaelen Vance",
            year = 2026,
            genre = "Synthwave",
            artworkResId = R.drawable.img_album_neon_horizon_1797006857315,
            accentHex = 0xFFFF4D6D,
            trackIds = listOf("mf_neon_horizon", "mf_midnight_pulse", "mf_city_lights")
        ),
        Album(
            id = "album_velvet_echoes",
            title = "Amber Analog",
            artistId = "artist_mira",
            artistName = "Mira Solis",
            year = 2026,
            genre = "Acoustic Soul",
            artworkResId = R.drawable.img_album_velvet_echoes_1797006857304,
            accentHex = 0xFFFFB703,
            trackIds = listOf("mf_velvet_echoes", "mf_amber_rain")
        ),
        Album(
            id = "album_solstice_drift",
            title = "Boreal Silence",
            artistId = "artist_vesper",
            artistName = "Vesper Drift",
            year = 2025,
            genre = "Ambient",
            artworkResId = R.drawable.img_album_solstice_drift_1797006857587,
            accentHex = 0xFF00E5FF,
            trackIds = listOf("mf_solstice_drift", "mf_aurora_waves")
        ),
        Album(
            id = "album_tape_sessions",
            title = "Tape Deck Sessions",
            artistId = "artist_lyra",
            artistName = "Lyra & The Tape Deck",
            year = 2026,
            genre = "Lo-Fi",
            artworkResId = R.drawable.img_hero_discover_1797006857724,
            accentHex = 0xFFA78BFA,
            trackIds = listOf("mf_starlight_lofi")
        )
    )

    private val genres = listOf(
        GenreCategory("genre_synthwave", "Synthwave", 0xFFFF4D6D),
        GenreCategory("genre_acoustic", "Acoustic Soul", 0xFFFFB703),
        GenreCategory("genre_ambient", "Ambient", 0xFF00E5FF),
        GenreCategory("genre_lofi", "Lo-Fi", 0xFFA78BFA),
        GenreCategory("genre_electronic", "Electronic", 0xFF10B981),
        GenreCategory("genre_indie", "Indie", 0xFFF97316)
    )

    private val moods = listOf(
        MoodCategory("mood_focus", "Focus", "Deep work & flow state", 0xFF00E5FF),
        MoodCategory("mood_midnight", "Midnight Drive", "Neon highways & synths", 0xFFFF4D6D),
        MoodCategory("mood_chill", "Chill", "Unwind & warm acoustics", 0xFFFFB703),
        MoodCategory("mood_energize", "Energize", "Upbeat pulse & momentum", 0xFF10B981),
        MoodCategory("mood_latenight", "Late Night", "Atmospheric & calm", 0xFFA78BFA)
    )

    override suspend fun fetchCatalog(): ProviderCatalog {
        return ProviderCatalog(
            tracks = tracks,
            albums = albums,
            artists = artists,
            genres = genres,
            moods = moods
        )
    }

    override suspend fun searchTracks(query: String): List<Track> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return tracks
        return tracks.filter {
            it.title.lowercase().contains(q) ||
                it.artistName.lowercase().contains(q) ||
                it.albumTitle.lowercase().contains(q) ||
                it.genre.lowercase().contains(q) ||
                it.mood.lowercase().contains(q)
        }
    }
}
