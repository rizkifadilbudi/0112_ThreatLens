package com.example.threatlens.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ThreatLensColorScheme = darkColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    primaryContainer = CyberNavyContainer,
    onPrimaryContainer = Color.White,
    secondary = CyberBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = TextPrimary,
    tertiary = CyberBlueAccent,
    onTertiary = Color.White,
    background = SurfaceCanvas,
    onBackground = TextPrimary,
    surface = SurfacePaper,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSlate,
    outlineVariant = HairlineBorder,
    error = StatusRejected,
    onError = Color.White,
    errorContainer = StatusRejectedBg,
    onErrorContainer = StatusCritical
)

private val ThreatLensShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(12.dp)
)

@Composable
fun ThreatLensTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ThreatLensColorScheme,
        typography = Typography,
        shapes = ThreatLensShapes,
        content = content
    )
}
