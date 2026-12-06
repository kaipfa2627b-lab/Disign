package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShankzzDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = VoidObsidian,
    primaryContainer = ColorTokens.PrimaryContainer,
    onPrimaryContainer = SoftWhite,
    secondary = NeonMagenta,
    onSecondary = SoftWhite,
    secondaryContainer = ColorTokens.SecondaryContainer,
    onSecondaryContainer = SoftWhite,
    tertiary = NeonViolet,
    onTertiary = SoftWhite,
    background = VoidObsidian,
    onBackground = SoftWhite,
    surface = CarbonGlass,
    onSurface = SoftWhite,
    surfaceVariant = CarbonElevated,
    onSurfaceVariant = MutedSilver,
    outline = SurfaceStroke,
    error = DangerCoral,
    onError = VoidObsidian
)

private object ColorTokens {
    val PrimaryContainer = androidx.compose.ui.graphics.Color(0xFF143546)
    val SecondaryContainer = androidx.compose.ui.graphics.Color(0xFF3E1832)
}

private val ShankzzShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ShankzzTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShankzzDarkColorScheme,
        typography = ShankzzTypography,
        shapes = ShankzzShapes,
        content = content
    )
}
