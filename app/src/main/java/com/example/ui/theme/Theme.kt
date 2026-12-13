package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SoftDarkColorScheme = darkColorScheme(
    primary = MarineBlueSoft,
    onPrimary = Color(0xFF0D2137),
    primaryContainer = MarineBlueContainerDark,
    onPrimaryContainer = MarineBlueOnContainerDark,
    secondary = IndustrialGreenSoft,
    onSecondary = Color(0xFF0B2416),
    secondaryContainer = IndustrialGreenContainerDark,
    onSecondaryContainer = IndustrialGreenOnContainerDark,
    tertiary = SafetyAmberSoft,
    onTertiary = Color(0xFF2B1B05),
    tertiaryContainer = SafetyAmberContainerDark,
    onTertiaryContainer = SafetyAmberOnContainerDark,
    error = ValveRedSoft,
    onError = Color(0xFF330F11),
    errorContainer = ValveRedContainerDark,
    onErrorContainer = ValveRedOnContainerDark,
    background = SoftDarkBackground,
    onBackground = SoftDarkOnSurface,
    surface = SoftDarkSurface,
    onSurface = SoftDarkOnSurface,
    surfaceVariant = SoftDarkSurfaceVariant,
    onSurfaceVariant = SoftDarkOnSurfaceVariant,
    outline = SoftDarkOutline,
    outlineVariant = SoftDarkOutlineVariant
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
        colorScheme = SoftDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
