package com.pocketkit.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFBE4D8),
    onPrimaryContainer = Color(0xFF8C2F12),
    secondary = Teal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEDEA),
    onSecondaryContainer = Color(0xFF11433F),
    tertiary = Navy,
    background = Paper,
    onBackground = Ink,
    surface = SurfaceLight,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEDE9E0),
    onSurfaceVariant = Muted,
    outline = Line,
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = BrandDark,
    onPrimary = Color(0xFF2A1208),
    primaryContainer = Color(0xFF5C2A18),
    onPrimaryContainer = Color(0xFFFFDCCB),
    secondary = Color(0xFF6BC2B8),
    onSecondary = Color(0xFF0B2E2B),
    secondaryContainer = Color(0xFF1D4A46),
    onSecondaryContainer = Color(0xFFC6E8E3),
    tertiary = Color(0xFF9DBBD0),
    background = NightBackground,
    onBackground = Color(0xFFE6EBF0),
    surface = NightSurface,
    onSurface = Color(0xFFE6EBF0),
    surfaceVariant = Color(0xFF232C35),
    onSurfaceVariant = Color(0xFF9AA7B4),
    outline = NightLine,
    error = Color(0xFFFFB4AB)
)

@Composable
fun PocketKitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
