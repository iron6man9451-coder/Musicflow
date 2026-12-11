# MusicFlow

**MusicFlow** is a native Android music streaming and offline audio player built with Kotlin, Jetpack Compose, Material Design 3, Jetpack Media3 (ExoPlayer + MediaSessionService), and Room Database.

## Key Features

- **Background Playback & System Controls**: Powered by `MusicPlaybackService` (`MediaSessionService` + `ExoPlayer`) with lock-screen artwork, notification transport controls (Play, Pause, Next, Previous), and audio-becoming-noisy handling.
- **Immersive Player & Mini Player**:
  - Floating bottom `MiniPlayer` with horizontal swipe to skip tracks and vertical swipe-up to expand.
  - Full-screen `NowPlayingScreen` with swipeable artwork, synchronized/tappable **Lyrics** view, scrubber, shuffle, repeat (Off / All / One), playback speed (`0.5x`–`2.0x`), **Sleep Timer**, and live **Queue Management** (reorder, jump, remove, clear).
- **Audio Equalizer**: Real-time 5-band hardware DSP `Equalizer` attached to ExoPlayer's `audioSessionId`, with custom response curve visualization and presets (`Flat`, `Bass Boost`, `Vocal Clarity`, `Studio Warm`, `Electronic`, `Late Night`).
- **Offline Support (Room + DataStore)**:
  - Playlists (Create, Edit, Delete, Add/Remove tracks)
  - Favorites, Recently Played, Most Played, Followed Artists
  - Offline track & album downloads stored in app-internal storage with storage & cache management
- **Legal Modular Music Providers**:
  - `BundledCatalogMusicProvider`: Original bundled audio compositions with metadata, albums, artists, moods, genres, and synced lyrics.
  - `AudiusLegalApiProvider`: Legal open-artist streaming catalog via the public Audius Discovery API (`Retrofit` + `Moshi`).
  - **Local Audio Import**: Zero-permission Android Storage Access Framework (`OpenDocument` for `audio/*`) with `MediaMetadataRetriever` metadata extraction.
- **Material 3 Customization**: Midnight Dark, Daylight Light, System theme modes, 4 accent color palettes, Material You Dynamic Color (Android 12+), Data Saver mode, and Audio Quality selector.

## Architecture

- `com.example.model`: Immutable domain models (`Track`, `Album`, `Artist`, `PlaylistWithTracks`, `PlayerUiState`, `UserPreferences`).
- `com.example.data.local`: Room entities, `MusicDao`, `MusicFlowDatabase`, and `PreferencesManager` (DataStore).
- `com.example.data.provider`: Modular `MusicProvider` interface with `BundledCatalogMusicProvider` and `AudiusLegalApiProvider`.
- `com.example.data.repository`: `MusicRepository` and `CloudSyncBackend` abstraction.
- `com.example.player`: `MusicPlaybackService`, `PlayerController`, and `EqualizerBridge`.
- `com.example.ui`: Compose screens, adaptive `NavigationBar` / `NavigationRail`, `MusicFlowViewModel`, and Material 3 theming.

## Building an APK / AAB

```bash
./gradlew :app:assembleDebug
./gradlew :app:bundleRelease
```
