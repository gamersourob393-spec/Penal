package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = VoltEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F7E2),
    onPrimaryContainer = Color(0xFF003915),
    secondary = VoltNavy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEAF5),
    onSecondaryContainer = VoltNavy,
    tertiary = BadgeHotOrange,
    onTertiary = Color.White,
    background = VoltBackground,
    onBackground = VoltTextPrimary,
    surface = VoltSurface,
    onSurface = VoltTextPrimary,
    surfaceVariant = VoltSurfaceAlt,
    onSurfaceVariant = VoltTextSecondary,
    outline = VoltBorderSoft,
    outlineVariant = Color(0xFFE4ECF2),
    error = AlertRed,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = VoltEmeraldBright,
    onPrimary = Color(0xFF003915),
    primaryContainer = VoltEmeraldDark,
    onPrimaryContainer = Color(0xFFD6F7E2),
    secondary = Color(0xFF56CCF2),
    onSecondary = VoltNavy,
    secondaryContainer = VoltNavySoft,
    onSecondaryContainer = Color.White,
    tertiary = BadgeHotOrange,
    onTertiary = Color.White,
    background = VoltSurfaceDark,
    onBackground = Color(0xFFEBF4FA),
    surface = VoltSurfaceDarkCard,
    onSurface = Color(0xFFEBF4FA),
    surfaceVariant = VoltNavyMid,
    onSurfaceVariant = Color(0xFFB5C7D8),
    outline = Color(0xFF284664),
    error = Color(0xFFFF6B7A),
    onError = Color(0xFF4B0010),
)

val VoltHubShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VoltHubTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = VoltHubShapes,
        content = content,
    )
}
