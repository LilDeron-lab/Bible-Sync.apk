package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SacredGoldLight,
    onPrimary = Color(0xFF1D1607),
    primaryContainer = Color(0xFF473612),
    onPrimaryContainer = Color(0xFFFFE5B4),
    secondary = OliveAccentLight,
    onSecondary = Color(0xFF0E2314),
    secondaryContainer = Color(0xFF233B2A),
    onSecondaryContainer = Color(0xFFCDE9D4),
    tertiary = PrayerBlue,
    background = DeepSanctuary,
    onBackground = LightTextPrimary,
    surface = SanctuarySurface,
    onSurface = LightTextPrimary,
    surfaceVariant = SanctuaryCard,
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFF475569)
)

private val LightColorScheme = lightColorScheme(
    primary = SacredNavy,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFE8EEFA),
    onPrimaryContainer = SacredNavy,
    secondary = OliveAccent,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFE6F3EF),
    onSecondaryContainer = OliveAccent,
    tertiary = SacredGold,
    background = PureWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftWhiteSurface,
    onSurfaceVariant = InkSecondary,
    outline = CrispBorder
)

@Composable
fun NenoBibleTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
