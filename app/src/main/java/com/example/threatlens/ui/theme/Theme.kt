package com.example.threatlens.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ThreatLensColorScheme = lightColorScheme(
    primary = CyberNavyPrimary,
    onPrimary = Color.White,
    primaryContainer = CyberNavyContainer,
    onPrimaryContainer = CyberNavyDark,
    secondary = CyberNavyDark,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantLight,
    onSecondaryContainer = CyberNavyDark,
    tertiary = CyberBlueAccent,
    onTertiary = Color.White,
    background = SurfaceLight,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSlate,
    error = StatusRejected,
    onError = Color.White,
    errorContainer = StatusRejectedBg,
    onErrorContainer = StatusCritical
)

@Composable
fun ThreatLensTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ThreatLensColorScheme,
        typography = Typography,
        content = content
    )
}
