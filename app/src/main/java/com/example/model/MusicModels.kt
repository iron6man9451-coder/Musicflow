package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode

enum class AudioQuality(val label: String, val bitrateDesc: String, val kbps: Int) {
    DATA_SAVER("Data Saver", "96 kbps AAC", 96),
    BALANCED("Balanced", "160 kbps AAC", 160),
    HIGH("High Quality", "320 kbps AAC", 320),
    LOSSLESS("Studio Master", "FLAC / Lossless", 1411)
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class EqualizerPreset(val label: String, val bandLevelsMb: List<Int>) {
    FLAT("Flat", listOf(0, 0, 0, 0, 0)),
    BASS_BOOST("Bass Boost", listOf(500, 350, 0, -100, 100)),
    VOCAL_CLARITY("Vocal Clarity", listOf(-200, 0, 400, 350, 150)),
    STUDIO_WARM("Studio Warm", listOf(250, 200, 50, -50, 200)),
    ELECTRONIC("Electronic", listOf(450, 200, -150, 250, 450)),
    LATE_NIGHT("Late Night", listOf(300, 150, 0, 150, -100))
}

enum class SleepTimerOption(val label: String, val minutes: Int) {
    OFF("Off", 0),
    MIN_5("5 min", 5),
    MIN_15("15 min", 15),
    MIN_30("30 min", 30),
    MIN_45("45 min", 45),
    MIN_60("60 min", 60),
    END_OF_TRACK("End of track", -1)
}

data class LyricLine(
    val timeMs: Long,
    val text: String
)

data class Track(
    val id: String,
    val title: String,
    val artistId: String,
    val artistName: String,
    val albumId: String,
    val albumTitle: String,
    val genre: String,
    val mood: String,
    val durationMs: Long,
    val streamUrl: String? = null,
    @RawRes val rawResId: Int? = null,
    val localUri: String? = null,
    @DrawableRes val artworkResId: Int? = null,
    val artworkUrl: String? = null,
    val accentHex: Long = 0xFFFF4D6D,
    val isTrending: Boolean = false,
    val isNewRelease: Boolean = false,
    val isRecommended: Boolean = false,
    val providerName: String = "MusicFlow Curated",
    val licenseNote: String = "Original / CC-Authorized Audio",
    val lyrics: List<LyricLine> = emptyList()
)

data class Album(
    val id: String,
    val title: String,
    val artistId: String,
    val artistName: String,
    val year: Int,
    val genre: String,
    @DrawableRes val artworkResId: Int? = null,
    val artworkUrl: String? = null,
    val accentHex: Long = 0xFFFF4D6D,
    val trackIds: List<String> = emptyList()
)

data class Artist(
    val id: String,
    val name: String,
    val bio: String,
    val genre: String,
    val monthlyListeners: String,
    @DrawableRes val artworkResId: Int? = null,
    val artworkUrl: String? = null,
    val accentHex: Long = 0xFF00E5FF
)

data class PlaylistWithTracks(
    val id: Long,
    val name: String,
    val description: String,
    val createdAt: Long,
    val tracks: List<Track>
)

data class MoodCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val colorHex: Long
)

data class GenreCategory(
    val id: String,
    val title: String,
    val colorHex: Long
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPalette: AccentPalette = AccentPalette.CHAMPAGNE_GOLD,
    val useDynamicColor: Boolean = false,
    val audioQuality: AudioQuality = AudioQuality.HIGH,
    val dataSaverMode: Boolean = false,
    val equalizerEnabled: Boolean = false,
    val equalizerPreset: EqualizerPreset = EqualizerPreset.FLAT,
    val customBandLevelsMb: List<Int> = listOf(0, 0, 0, 0, 0),
    val listenerName: String = "MusicFlow Listener"
)

data class PlayerUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerRemainingMs: Long = 0L,
    val sleepTimerEndOfTrack: Boolean = false,
    val equalizerAvailable: Boolean = false,
    val equalizerBandsHz: List<Int> = listOf(60, 230, 910, 3600, 14000),
    val equalizerBandLevelsMb: List<Int> = listOf(0, 0, 0, 0, 0),
    val equalizerMinMb: Int = -1500,
    val equalizerMaxMb: Int = 1500,
    val errorMessage: String? = null
)
