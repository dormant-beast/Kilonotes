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
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueTint,
    onPrimaryContainer = RoyalBlueDark,
    secondary = WarmGold,
    onSecondary = Color.White,
    secondaryContainer = WarmGoldTint,
    onSecondaryContainer = SlatePrimary,
    tertiary = CardPurple,
    background = AppBackground,
    onBackground = SlatePrimary,
    surface = SurfaceWhite,
    onSurface = SlatePrimary,
    surfaceVariant = EditorBackdrop,
    onSurfaceVariant = SlateSecondary,
    outline = SurfaceBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = SoftCoral,
    onError = Color.White,
    errorContainer = SoftCoralTint,
    onErrorContainer = SoftCoral
)

private val DarkColorScheme = darkColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = DarkBlueTint,
    onPrimaryContainer = Color(0xFF93C5FD),
    secondary = WarmGold,
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF3A2D12),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = CardPurple,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF353D4D),
    error = SoftCoral,
    onError = Color.White,
    errorContainer = Color(0xFF3D191E),
    onErrorContainer = Color(0xFFFCA5A5)
)

val KilonotesShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun KilonotesTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KilonotesTypography,
        shapes = KilonotesShapes,
        content = content
    )
}
