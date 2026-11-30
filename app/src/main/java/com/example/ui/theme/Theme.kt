package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val EditorialLightScheme = lightColorScheme(
    primary = EditorialPrimary,
    onPrimary = Color.White,
    primaryContainer = EditorialGainTint,
    onPrimaryContainer = EditorialGain,
    secondary = EditorialGain,
    onSecondary = Color.White,
    secondaryContainer = EditorialSurfaceSecondary,
    onSecondaryContainer = EditorialTextPrimary,
    tertiary = EditorialHighlight,
    onTertiary = Color.White,
    tertiaryContainer = EditorialHighlightTint,
    onTertiaryContainer = EditorialTextPrimary,
    error = EditorialError,
    onError = Color.White,
    errorContainer = EditorialErrorTint,
    onErrorContainer = EditorialError,
    background = EditorialBg,
    onBackground = EditorialTextPrimary,
    surface = EditorialSurface,
    onSurface = EditorialTextPrimary,
    surfaceVariant = EditorialSurfaceSecondary,
    onSurfaceVariant = EditorialTextSecondary,
    surfaceContainerLowest = EditorialSurface,
    surfaceContainerLow = EditorialBg,
    surfaceContainer = EditorialSurface,
    surfaceContainerHigh = EditorialSurfaceSecondary,
    surfaceContainerHighest = EditorialSurfaceSecondary,
    outline = EditorialBorder,
    outlineVariant = EditorialBorder
)

val BursIqShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

@Composable
fun BursIQTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = EditorialLightScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BursIqShapes,
        content = content
    )
}
