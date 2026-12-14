package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueLight,
    onPrimaryContainer = NavyPrimary,
    secondary = RoyalBlue,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = DarkCharcoal,
    tertiary = MutedGold,
    onTertiary = NavyDeep,
    tertiaryContainer = MutedGoldSoft,
    onTertiaryContainer = MutedGoldDark,
    background = OffWhiteBg,
    onBackground = DarkCharcoal,
    surface = SurfaceWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = MutedSlate,
    outline = OutlineMist,
    outlineVariant = OutlineSubtle,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorCrimsonBg,
    onErrorContainer = ErrorCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = NavyDeep,
    primaryContainer = RoyalBlue,
    onPrimaryContainer = Color.White,
    secondary = DarkSecondary,
    onSecondary = NavyDeep,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkGold,
    onTertiary = NavyDeep,
    tertiaryContainer = Color(0xFF3E3014),
    onTertiaryContainer = DarkGold,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF2E3F5B),
    outlineVariant = Color(0xFF23324A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA)
)

val PrimeShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun PrimeInstituteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PrimeTypography,
        shapes = PrimeShapes,
        content = content
    )
}
