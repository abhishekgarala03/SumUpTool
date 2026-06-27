package com.sumuptool.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Premium palette inspired by ChatGPT + Notion + Material You.
 * Tuned to read well on AMOLED (Android) and True Black (iOS).
 */
internal object PaletteTokens {
    val Primary = Color(0xFF5B8CFF)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFFD7E2FF)
    val OnPrimaryContainer = Color(0xFF001A41)

    val Secondary = Color(0xFF7E5BFF)
    val OnSecondary = Color(0xFFFFFFFF)
    val SecondaryContainer = Color(0xFFE6DEFF)
    val OnSecondaryContainer = Color(0xFF1A0066)

    val Tertiary = Color(0xFF00C2A8)
    val OnTertiary = Color(0xFF003733)
    val TertiaryContainer = Color(0xFFB3F1E6)
    val OnTertiaryContainer = Color(0xFF002A23)

    val Surface = Color(0xFFF7F8FB)
    val OnSurface = Color(0xFF101114)
    val SurfaceVariant = Color(0xFFE7E9F0)
    val OnSurfaceVariant = Color(0xFF45474F)

    val Background = Color(0xFFFBFBFD)
    val OnBackground = Color(0xFF101114)

    val Error = Color(0xFFD93025)
    val OnError = Color(0xFFFFFFFF)

    val Outline = Color(0xFFC2C5CF)
}

internal object DarkPaletteTokens {
    val Primary = Color(0xFFADC6FF)
    val OnPrimary = Color(0xFF002E69)
    val PrimaryContainer = Color(0xFF274777)
    val OnPrimaryContainer = Color(0xFFD7E2FF)

    val Secondary = Color(0xFFC8BFFF)
    val OnSecondary = Color(0xFF2D1C8B)
    val SecondaryContainer = Color(0xFF4A3FAE)
    val OnSecondaryContainer = Color(0xFFE6DEFF)

    val Tertiary = Color(0xFF7BD8C9)
    val OnTertiary = Color(0xFF003733)
    val TertiaryContainer = Color(0xFF005048)
    val OnTertiaryContainer = Color(0xFFB3F1E6)

    val Surface = Color(0xFF131316)
    val OnSurface = Color(0xFFE6E6EA)
    val SurfaceVariant = Color(0xFF222329)
    val OnSurfaceVariant = Color(0xFFC5C6D0)

    val Background = Color(0xFF0B0B0D)
    val OnBackground = Color(0xFFE6E6EA)

    val Error = Color(0xFFFFB4AB)
    val OnError = Color(0xFF690005)

    val Outline = Color(0xFF3A3B41)
}

public fun sumUpLightColors() = lightColorScheme(
    primary = PaletteTokens.Primary,
    onPrimary = PaletteTokens.OnPrimary,
    primaryContainer = PaletteTokens.PrimaryContainer,
    onPrimaryContainer = PaletteTokens.OnPrimaryContainer,
    secondary = PaletteTokens.Secondary,
    onSecondary = PaletteTokens.OnSecondary,
    secondaryContainer = PaletteTokens.SecondaryContainer,
    onSecondaryContainer = PaletteTokens.OnSecondaryContainer,
    tertiary = PaletteTokens.Tertiary,
    onTertiary = PaletteTokens.OnTertiary,
    tertiaryContainer = PaletteTokens.TertiaryContainer,
    onTertiaryContainer = PaletteTokens.OnTertiaryContainer,
    background = PaletteTokens.Background,
    onBackground = PaletteTokens.OnBackground,
    surface = PaletteTokens.Surface,
    onSurface = PaletteTokens.OnSurface,
    surfaceVariant = PaletteTokens.SurfaceVariant,
    onSurfaceVariant = PaletteTokens.OnSurfaceVariant,
    error = PaletteTokens.Error,
    onError = PaletteTokens.OnError,
    outline = PaletteTokens.Outline,
)

public fun sumUpDarkColors() = darkColorScheme(
    primary = DarkPaletteTokens.Primary,
    onPrimary = DarkPaletteTokens.OnPrimary,
    primaryContainer = DarkPaletteTokens.PrimaryContainer,
    onPrimaryContainer = DarkPaletteTokens.OnPrimaryContainer,
    secondary = DarkPaletteTokens.Secondary,
    onSecondary = DarkPaletteTokens.OnSecondary,
    secondaryContainer = DarkPaletteTokens.SecondaryContainer,
    onSecondaryContainer = DarkPaletteTokens.OnSecondaryContainer,
    tertiary = DarkPaletteTokens.Tertiary,
    onTertiary = DarkPaletteTokens.OnTertiary,
    tertiaryContainer = DarkPaletteTokens.TertiaryContainer,
    onTertiaryContainer = DarkPaletteTokens.OnTertiaryContainer,
    background = DarkPaletteTokens.Background,
    onBackground = DarkPaletteTokens.OnBackground,
    surface = DarkPaletteTokens.Surface,
    onSurface = DarkPaletteTokens.OnSurface,
    surfaceVariant = DarkPaletteTokens.SurfaceVariant,
    onSurfaceVariant = DarkPaletteTokens.OnSurfaceVariant,
    error = DarkPaletteTokens.Error,
    onError = DarkPaletteTokens.OnError,
    outline = DarkPaletteTokens.Outline,
)