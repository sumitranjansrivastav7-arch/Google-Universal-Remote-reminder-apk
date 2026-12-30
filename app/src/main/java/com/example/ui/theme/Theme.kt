package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class NeonPalette(
    val themeName: String = "Google Neon",
    val c1: Color = GoogleBlue,
    val c2: Color = GoogleRed,
    val c3: Color = GoogleYellow,
    val c4: Color = GoogleGreen,
    val glowIntensity: Float = 1f,
    val showExtraAura: Boolean = true
) {
    val cycleColors: List<Color> get() = listOf(c1, c2, c3, c4, c1)
}

val LocalNeonPalette = staticCompositionLocalOf { NeonPalette() }

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun GoogleUniversalRemoteTheme(
    neonPalette: NeonPalette = NeonPalette(),
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = neonPalette.c1,
        onPrimary = Color.White,
        primaryContainer = GlassElevated,
        onPrimaryContainer = TextPrimary,
        secondary = neonPalette.c4,
        onSecondary = Color.White,
        secondaryContainer = GlassSurface,
        onSecondaryContainer = TextPrimary,
        tertiary = neonPalette.c3,
        onTertiary = OledBlack,
        background = OledBlack,
        onBackground = TextPrimary,
        surface = GlassDeep,
        onSurface = TextPrimary,
        surfaceVariant = GlassCard,
        onSurfaceVariant = TextSecondary,
        outline = GlassStrokeSubtle,
        error = StatusDisconnectedRed,
        onError = Color.White
    )

    CompositionLocalProvider(LocalNeonPalette provides neonPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
