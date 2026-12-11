package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Noir Velvet"),
    LIGHT("Warm Ivory")
}

val MusicFlowShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MusicFlowTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPalette: AccentPalette = AccentPalette.CHAMPAGNE_GOLD,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> darkColorScheme(
            primary = accentPalette.darkPrimary,
            onPrimary = Color(0xFF14110A),
            primaryContainer = accentPalette.darkPrimary.copy(alpha = 0.18f),
            onPrimaryContainer = accentPalette.darkPrimary,
            secondary = accentPalette.darkSecondary,
            onSecondary = Color(0xFF1A0D12),
            secondaryContainer = accentPalette.darkSecondary.copy(alpha = 0.16f),
            onSecondaryContainer = accentPalette.darkSecondary,
            tertiary = AmethystSilkDark,
            onTertiary = Color(0xFF140D24),
            background = NoirBackground,
            onBackground = NoirTextPrimary,
            surface = NoirSurface,
            onSurface = NoirTextPrimary,
            surfaceVariant = NoirSurfaceVariant,
            onSurfaceVariant = NoirTextSecondary,
            surfaceContainerHigh = NoirSurfaceElevated,
            outline = NoirOutline,
            error = ErrorRose,
            onError = Color(0xFF2B090F)
        )
        else -> lightColorScheme(
            primary = accentPalette.lightPrimary,
            onPrimary = Color.White,
            primaryContainer = accentPalette.lightPrimary.copy(alpha = 0.13f),
            onPrimaryContainer = accentPalette.lightPrimary,
            secondary = accentPalette.lightSecondary,
            onSecondary = Color.White,
            secondaryContainer = accentPalette.lightSecondary.copy(alpha = 0.13f),
            onSecondaryContainer = accentPalette.lightSecondary,
            tertiary = AmethystSilkLight,
            onTertiary = Color.White,
            background = IvoryBackground,
            onBackground = IvoryTextPrimary,
            surface = IvorySurface,
            onSurface = IvoryTextPrimary,
            surfaceVariant = IvorySurfaceVariant,
            onSurfaceVariant = IvoryTextSecondary,
            surfaceContainerHigh = IvorySurfaceElevated,
            outline = IvoryOutline,
            error = ErrorRose,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MusicFlowTypography,
        shapes = MusicFlowShapes,
        content = content
    )
}
