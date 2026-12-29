package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VmuLightColorScheme = lightColorScheme(
    primary = VmuNavy,
    onPrimary = Color.White,
    primaryContainer = VmuNavyContainer,
    onPrimaryContainer = VmuNavyOnContainer,
    secondary = StatusGreen,
    onSecondary = Color.White,
    secondaryContainer = StatusGreenContainer,
    onSecondaryContainer = StatusGreenOnContainer,
    tertiary = TechBlue,
    onTertiary = Color.White,
    tertiaryContainer = TechBlueContainer,
    onTertiaryContainer = TechBlueOnContainer,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertRedOnContainer,
    background = AppBackground,
    onBackground = AppOnSurface,
    surface = AppSurface,
    onSurface = AppOnSurface,
    surfaceVariant = AppSurfaceVariant,
    onSurfaceVariant = AppOnSurfaceVariant,
    outline = AppOutline,
    outlineVariant = AppOutlineVariant
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun MarineQrTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VmuLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
