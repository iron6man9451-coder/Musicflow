package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Noir Velvet Dark Palette (Luxury Editorial Midnight)
val NoirBackground = Color(0xFF0A0B10)
val NoirSurface = Color(0xFF12141D)
val NoirSurfaceVariant = Color(0xFF1B1E2B)
val NoirSurfaceElevated = Color(0xFF232637)
val NoirOutline = Color(0xFF33303E)
val NoirTextPrimary = Color(0xFFF6F1E7)
val NoirTextSecondary = Color(0xFFA9A298)

// Warm Ivory Light Palette (Editorial Pearl & Espresso)
val IvoryBackground = Color(0xFFFAF7F2)
val IvorySurface = Color(0xFFFFFFFF)
val IvorySurfaceVariant = Color(0xFFF0EAE0)
val IvorySurfaceElevated = Color(0xFFE7DFD2)
val IvoryOutline = Color(0xFFD6CEC0)
val IvoryTextPrimary = Color(0xFF1B1816)
val IvoryTextSecondary = Color(0xFF686058)

// Signature Elegant Accents
val ChampagneGoldDark = Color(0xFFE5C17B)
val ChampagneGoldLight = Color(0xFF966A29)
val RoseQuartzDark = Color(0xFFE295A4)
val RoseQuartzLight = Color(0xFF9B485A)
val AmethystSilkDark = Color(0xFFB8A3E8)
val AmethystSilkLight = Color(0xFF6B4FA8)
val EmeraldVelvetDark = Color(0xFF6FD4B2)
val EmeraldVelvetLight = Color(0xFF1D7A5E)
val SapphireMistDark = Color(0xFF81C7E8)
val SapphireMistLight = Color(0xFF236B8E)
val ErrorRose = Color(0xFFE57382)

enum class AccentPalette(
    val displayName: String,
    val darkPrimary: Color,
    val lightPrimary: Color,
    val darkSecondary: Color,
    val lightSecondary: Color
) {
    CHAMPAGNE_GOLD(
        displayName = "Champagne Gold",
        darkPrimary = ChampagneGoldDark,
        lightPrimary = ChampagneGoldLight,
        darkSecondary = RoseQuartzDark,
        lightSecondary = RoseQuartzLight
    ),
    ROSE_QUARTZ(
        displayName = "Rose Quartz",
        darkPrimary = RoseQuartzDark,
        lightPrimary = RoseQuartzLight,
        darkSecondary = ChampagneGoldDark,
        lightSecondary = ChampagneGoldLight
    ),
    AMETHYST_SILK(
        displayName = "Amethyst Silk",
        darkPrimary = AmethystSilkDark,
        lightPrimary = AmethystSilkLight,
        darkSecondary = ChampagneGoldDark,
        lightSecondary = ChampagneGoldLight
    ),
    EMERALD_VELVET(
        displayName = "Emerald Velvet",
        darkPrimary = EmeraldVelvetDark,
        lightPrimary = EmeraldVelvetLight,
        darkSecondary = SapphireMistDark,
        lightSecondary = SapphireMistLight
    )
}
