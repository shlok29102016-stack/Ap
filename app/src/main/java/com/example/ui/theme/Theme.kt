package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = OlympiadGold,
    onPrimary = Color(0xFF1C1300),
    primaryContainer = OlympiadGoldContainer,
    onPrimaryContainer = OlympiadGoldLight,
    secondary = ScienceCyan,
    onSecondary = Color(0xFF00263A),
    secondaryContainer = ScienceCyanContainer,
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = MathEmerald,
    onTertiary = Color(0xFF00291B),
    tertiaryContainer = MathEmeraldContainer,
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = MidnightNavy,
    onBackground = Color(0xFFF1F5F9),
    surface = DeepSlateBlue,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = ElevatedNavyCard,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimaryIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = LightSecondaryGold,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = LightTertiaryTeal,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0C4A6E),
    background = LightBackground,
    onBackground = Color(0xFF0F172A),
    surface = LightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
