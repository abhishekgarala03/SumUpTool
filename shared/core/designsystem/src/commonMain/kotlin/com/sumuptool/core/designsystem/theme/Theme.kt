package com.sumuptool.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle

/**
 * Top-level theme composable. Supports:
 *  - dynamic colors on Android 12+
 *  - explicit light/dark/system
 *  - font size scaling
 *
 * On iOS dynamic colors are unavailable, so we fall back to the brand palette.
 */
@Composable
public fun SumUpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDynamicColors: Boolean = true,
    fontScale: SumUpFontScale = SumUpFontScale.Default,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColors && isAndroid12OrLater() -> if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> sumUpDarkColors()
        else -> sumUpLightColors()
    }
    val typography = sumUpTypography().applyScaling(fontScale)
    CompositionLocalProvider(LocalSumUpTypography provides typography) {
        MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
    }
}

public val LocalSumUpTypography = staticCompositionLocalOf { sumUpTypography() }

private fun isAndroid12OrLater(): Boolean {
    return try {
        val version = android.os.Build.VERSION.SDK_INT
        version >= android.os.Build.VERSION_CODES.S
    } catch (_: Throwable) {
        false
    }
}

private fun androidx.compose.material3.Typography.applyScaling(scale: SumUpFontScale): androidx.compose.material3.Typography {
    if (scale == SumUpFontScale.Default) return this
    val f = scale.multiplier
    fun TextStyle.scale(): TextStyle = copy(
        fontSize = fontSize * f,
        lineHeight = lineHeight * f
    )
    return copy(
        displayLarge = displayLarge.scale(),
        displayMedium = displayMedium.scale(),
        displaySmall = displaySmall.scale(),
        headlineLarge = headlineLarge.scale(),
        headlineMedium = headlineMedium.scale(),
        headlineSmall = headlineSmall.scale(),
        titleLarge = titleLarge.scale(),
        titleMedium = titleMedium.scale(),
        titleSmall = titleSmall.scale(),
        bodyLarge = bodyLarge.scale(),
        bodyMedium = bodyMedium.scale(),
        bodySmall = bodySmall.scale(),
        labelLarge = labelLarge.scale(),
        labelMedium = labelMedium.scale(),
        labelSmall = labelSmall.scale(),
    )
}