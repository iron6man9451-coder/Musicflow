package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object ExploreRoute

@Serializable
data object SearchRoute

@Serializable
data object LibraryRoute

@Serializable
data object SettingsRoute

@Serializable
data class ArtistRoute(val artistId: String)

@Serializable
data class AlbumRoute(val albumId: String)

@Serializable
data class PlaylistRoute(val playlistId: Long)

@Serializable
data object NowPlayingRoute

@Serializable
data object EqualizerRoute
