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
    primary = EcoForestGreen,
    onPrimary = Color.White,
    primaryContainer = EcoMintContainer,
    onPrimaryContainer = EcoOnMintContainer,
    secondary = EcoNavy,
    onSecondary = Color.White,
    secondaryContainer = EcoNavyContainer,
    onSecondaryContainer = EcoOnNavyContainer,
    tertiary = EcoEmerald,
    onTertiary = Color.White,
    tertiaryContainer = EcoNormalContainer,
    onTertiaryContainer = EcoOnNormalContainer,
    error = EcoCritical,
    onError = Color.White,
    errorContainer = EcoCriticalContainer,
    onErrorContainer = EcoOnCriticalContainer,
    background = EcoCanvasLight,
    onBackground = EcoTextPrimaryLight,
    surface = EcoSurfaceLight,
    onSurface = EcoTextPrimaryLight,
    surfaceVariant = EcoSurfaceVariantLight,
    onSurfaceVariant = EcoTextSecondaryLight,
    outline = EcoOutlineLight,
    outlineVariant = EcoOutlineSubtle,
)

private val DarkColorScheme = darkColorScheme(
    primary = EcoMint,
    onPrimary = Color(0xFF042617),
    primaryContainer = EcoForestGreenDark,
    onPrimaryContainer = EcoMintContainer,
    secondary = Color(0xFF8FB8D9),
    onSecondary = Color(0xFF082032),
    secondaryContainer = EcoNavyLight,
    onSecondaryContainer = EcoNavyContainer,
    tertiary = EcoEmerald,
    onTertiary = Color(0xFF042617),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF5C0C0C),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = EcoCanvasDark,
    onBackground = EcoTextPrimaryDark,
    surface = EcoSurfaceDark,
    onSurface = EcoTextPrimaryDark,
    surfaceVariant = EcoSurfaceVariantDark,
    onSurfaceVariant = EcoTextSecondaryDark,
    outline = EcoOutlineDark,
    outlineVariant = Color(0xFF21352D),
)

val EcoTrackShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EcoTrackTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Keep EcoTrack's signature white/light-grey SaaS environmental tech palette by default
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EcoTrackTypography,
        shapes = EcoTrackShapes,
        content = content
    )
}
