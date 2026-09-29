package com.pixelplanner.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PixelPinkDark,
    onPrimary = Color(0xFFFFFFFF),
    secondary = PixelLavender,
    tertiary = PixelMint,
    background = PixelCream,
    onBackground = PixelInk,
    surface = Color(0xFFFFFFFF),
    onSurface = PixelInk,
    surfaceVariant = PixelPink,
    onSurfaceVariant = PixelInk,
)

private val DarkColors = darkColorScheme(
    primary = PixelPink,
    onPrimary = PixelInk,
    secondary = PixelLavender,
    tertiary = PixelMint,
    background = PixelNightBg,
    onBackground = PixelNightInk,
    surface = PixelNightSurface,
    onSurface = PixelNightInk,
    surfaceVariant = PixelNightSurface,
    onSurfaceVariant = PixelNightInk,
)

/** App theme mode chosen by the user in Settings. */
enum class ThemeMode { LIGHT, DARK, AUTO }

@Composable
fun PixelPlannerTheme(
    themeMode: ThemeMode = ThemeMode.AUTO,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = PixelTypography,
        content = content,
    )
}
