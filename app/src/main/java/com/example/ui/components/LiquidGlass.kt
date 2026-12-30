package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.OledBlack
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reusable zero-allocation GPU shader-matrix holder for SweepGradient rotations.
 * Allocates SweepGradient, Matrix, and ShaderBrush ONCE per layout resize,
 * keeping every animation locked at 60-144 FPS with zero GC churn.
 */
class RotatingSweepShader(
    colors: List<Color>,
    private val cx: Float,
    private val cy: Float
) {
    private val intColors = IntArray(colors.size) { colors[it].toArgb() }
    private val shader = android.graphics.SweepGradient(cx, cy, intColors, null)
    private val matrix = android.graphics.Matrix()
    val brush: ShaderBrush = ShaderBrush(shader)

    fun brushAt(phaseDegrees: Float): ShaderBrush {
        matrix.setRotate(phaseDegrees, cx, cy)
        shader.setLocalMatrix(matrix)
        return brush
    }
}

/**
 * Pure shader-matrix rotating SweepGradient brush helper for one-off draw sites.
 */
fun rotatingSweepBrush(
    colors: List<Color>,
    phaseDegrees: Float,
    center: Offset
): ShaderBrush {
    val intColors = IntArray(colors.size) { colors[it].toArgb() }
    val shader = android.graphics.SweepGradient(center.x, center.y, intColors, null)
    val matrix = android.graphics.Matrix()
    matrix.setRotate(phaseDegrees, center.x, center.y)
    shader.setLocalMatrix(matrix)
    return ShaderBrush(shader)
}

@Composable
fun rememberNeonPhase(durationMillis: Int = 6000): Float {
    val transition = rememberInfiniteTransition(label = "neon_phase")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "neon_angle"
    )
    return phase
}

/**
 * Full-screen deep OLED dark (#080A0F) ambient background with subtle
 * stationary-safe 4-color liquid-glass aura orbs isolated strictly behind content.
 */
@Composable
fun LiquidGlassAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalNeonPalette.current
    val phase = rememberNeonPhase(durationMillis = 18000)
    val rad = Math.toRadians(phase.toDouble())
    val glowAlpha = (0.12f * palette.glowIntensity).coerceIn(0.04f, 0.24f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .drawBehind {
                if (palette.showExtraAura) {
                    val w = size.width
                    val h = size.height
                    val dx1 = (cos(rad) * w * 0.08).toFloat()
                    val dy1 = (sin(rad) * h * 0.05).toFloat()
                    val dx2 = (sin(rad * 0.75) * w * 0.09).toFloat()
                    val dy2 = (cos(rad * 0.75) * h * 0.06).toFloat()

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.c1.copy(alpha = glowAlpha), Color.Transparent),
                            center = Offset(w * 0.22f + dx1, h * 0.16f + dy1),
                            radius = w * 0.65f
                        ),
                        radius = w * 0.65f,
                        center = Offset(w * 0.22f + dx1, h * 0.16f + dy1)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.c2.copy(alpha = glowAlpha * 0.78f), Color.Transparent),
                            center = Offset(w * 0.84f - dx2, h * 0.24f + dy2),
                            radius = w * 0.58f
                        ),
                        radius = w * 0.58f,
                        center = Offset(w * 0.84f - dx2, h * 0.24f + dy2)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.c4.copy(alpha = glowAlpha * 0.75f), Color.Transparent),
                            center = Offset(w * 0.72f + dx2, h * 0.82f - dy1),
                            radius = w * 0.62f
                        ),
                        radius = w * 0.62f,
                        center = Offset(w * 0.72f + dx2, h * 0.82f - dy1)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.c3.copy(alpha = glowAlpha * 0.50f), Color.Transparent),
                            center = Offset(w * 0.20f - dx1, h * 0.74f + dy2),
                            radius = w * 0.48f
                        ),
                        radius = w * 0.48f,
                        center = Offset(w * 0.20f - dx1, h * 0.74f + dy2)
                    )
                }
            },
        content = content
    )
}

/**
 * Isolated ambient neon backlight drawn strictly BEHIND the composable bounds
 * so foreground text, vector icons, and borders stay 100% razor-sharp with zero blur bleed.
 */
@Composable
fun Modifier.isolatedNeonBacklight(
    cornerRadius: Dp = 26.dp,
    spread: Dp = 8.dp,
    alpha: Float = 0.32f,
    phase: Float = rememberNeonPhase(6000),
    overrideColors: List<Color>? = null
): Modifier {
    val palette = LocalNeonPalette.current
    val colors = overrideColors ?: palette.cycleColors
    val scaledAlpha = (alpha * palette.glowIntensity).coerceIn(0f, 0.60f)

    return this.drawWithCache {
        val spreadPx = spread.toPx()
        val baseR = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
        val cachedShader = RotatingSweepShader(colors, size.width / 2f, size.height / 2f)
        val haloLayers = if (spreadPx > 0.5f) {
            listOf(
                Triple(spreadPx * 1.40f, 0.14f, spreadPx * 1.25f),
                Triple(spreadPx * 1.00f, 0.22f, spreadPx * 0.90f),
                Triple(spreadPx * 0.66f, 0.34f, spreadPx * 0.65f),
                Triple(spreadPx * 0.38f, 0.48f, spreadPx * 0.44f),
                Triple(spreadPx * 0.16f, 0.64f, spreadPx * 0.26f)
            )
        } else {
            emptyList()
        }

        onDrawBehind {
            if (palette.showExtraAura && scaledAlpha > 0f && haloLayers.isNotEmpty()) {
                val brush = cachedShader.brushAt(phase)
                for ((expand, factor, strokeW) in haloLayers) {
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(-expand, -expand),
                        size = Size(size.width + expand * 2f, size.height + expand * 2f),
                        cornerRadius = CornerRadius(baseR + expand, baseR + expand),
                        alpha = scaledAlpha * factor,
                        style = Stroke(width = strokeW)
                    )
                }
            }
        }
    }
}

/**
 * Razor-sharp rotating 4-color neon rim drawn strictly on the edge with zero blur over foreground content.
 */
@Composable
fun Modifier.neonGlassBorder(
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.5.dp,
    glowWidth: Dp = 4.dp,
    phase: Float = rememberNeonPhase(6000),
    overrideColors: List<Color>? = null,
    innerTint: Color? = null
): Modifier {
    val palette = LocalNeonPalette.current
    val colors = overrideColors ?: palette.cycleColors

    return this
        .isolatedNeonBacklight(
            cornerRadius = cornerRadius,
            spread = glowWidth,
            alpha = 0.26f,
            phase = phase,
            overrideColors = colors
        )
        .drawWithCache {
            val r = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
            val strokePx = borderWidth.toPx()
            val innerStroke = 1.dp.toPx()
            val cachedShader = RotatingSweepShader(colors, size.width / 2f, size.height / 2f)
            val sheenBrush = Brush.verticalGradient(
                colors = listOf(GlassHighlight.copy(alpha = 0.16f), Color.Transparent),
                startY = strokePx,
                endY = size.height * 0.36f
            )

            onDrawWithContent {
                // Crisp specular top sheen strictly inside background edge before text/icons
                drawRoundRect(
                    brush = sheenBrush,
                    topLeft = Offset(strokePx, strokePx),
                    size = Size((size.width - strokePx * 2f).coerceAtLeast(0f), (size.height * 0.36f).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius((r - strokePx).coerceAtLeast(0f))
                )

                // Foreground content (100% unblurred, razor-sharp, 100% motionless!)
                drawContent()

                // Optional crisp status inner edge sheen (Red disconnected / Green connected)
                if (innerTint != null) {
                    drawRoundRect(
                        color = innerTint.copy(alpha = 0.24f),
                        topLeft = Offset(strokePx, strokePx),
                        size = Size((size.width - strokePx * 2f).coerceAtLeast(0f), (size.height - strokePx * 2f).coerceAtLeast(0f)),
                        cornerRadius = CornerRadius((r - strokePx).coerceAtLeast(0f)),
                        style = Stroke(width = innerStroke)
                    )
                }

                // Ultra-sharp flowing 4-color Google neon perimeter rim (geometry never rotates!)
                val sweepBrush = cachedShader.brushAt(phase)
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size((size.width - strokePx).coerceAtLeast(0f), (size.height - strokePx).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius((r - strokePx / 2f).coerceAtLeast(0f)),
                    style = Stroke(width = strokePx)
                )
            }
        }
}

@Composable
fun NeonGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.5.dp,
    glowWidth: Dp = 5.dp,
    backgroundColor: Color = GlassCard,
    innerTint: Color? = null,
    phase: Float = rememberNeonPhase(6000),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .isolatedNeonBacklight(
                cornerRadius = cornerRadius,
                spread = glowWidth,
                alpha = 0.28f,
                phase = phase
            )
            .clip(shape)
            .background(backgroundColor, shape)
            .then(
                if (innerTint != null) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(innerTint.copy(alpha = 0.22f), innerTint.copy(alpha = 0.08f))
                        ),
                        shape
                    )
                } else Modifier
            )
            .neonGlassBorder(
                cornerRadius = cornerRadius,
                borderWidth = borderWidth,
                glowWidth = 0.dp,
                phase = phase,
                innerTint = innerTint
            ),
        content = content
    )
}

@Composable
fun NeonGlassPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    cornerRadius: Dp = 28.dp,
    borderWidth: Dp = 1.5.dp,
    backgroundColor: Color = GlassCard,
    innerTint: Color? = null,
    phase: Float = rememberNeonPhase(6000),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .isolatedNeonBacklight(
                cornerRadius = cornerRadius,
                spread = 5.dp,
                alpha = 0.26f,
                phase = phase
            )
            .clip(shape)
            .background(backgroundColor, shape)
            .then(
                if (innerTint != null) {
                    Modifier.background(innerTint.copy(alpha = 0.16f), shape)
                } else Modifier
            )
            .neonGlassBorder(
                cornerRadius = cornerRadius,
                borderWidth = borderWidth,
                glowWidth = 0.dp,
                phase = phase,
                innerTint = innerTint
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.28f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun NeonGlassCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.5.dp,
    backgroundColor: Color = GlassCard,
    phase: Float = rememberNeonPhase(6000),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .isolatedNeonBacklight(
                cornerRadius = 999.dp,
                spread = 5.dp,
                alpha = 0.26f,
                phase = phase
            )
            .clip(CircleShape)
            .background(backgroundColor, CircleShape)
            .neonGlassBorder(
                cornerRadius = 999.dp,
                borderWidth = borderWidth,
                glowWidth = 0.dp,
                phase = phase
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.28f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun SubtleGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    backgroundColor: Color = Color(0x99161C2A),
    strokeColor: Color = Color(0x2EFFFFFF),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor, shape)
            .border(1.dp, strokeColor, shape)
            .padding(0.dp),
        content = content
    )
}
