package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.example.ui.theme.BrandHotstar
import com.example.ui.theme.BrandJioCinema
import com.example.ui.theme.BrandNetflix
import com.example.ui.theme.BrandPrime
import com.example.ui.theme.BrandSonyLiv
import com.example.ui.theme.BrandSpotify
import com.example.ui.theme.BrandYouTube
import com.example.ui.theme.BrandZee5
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.parseHexColorSafe

/**
 * Official 4-color Google 'G' mark rendered precisely with vector arcs.
 */
@Composable
fun OfficialGoogleGLogo(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val stroke = w * 0.21f
        val inset = stroke / 2f + w * 0.04f
        val arcSize = Size(w - inset * 2f, w - inset * 2f)
        val topLeft = Offset(inset, inset)

        // Blue right-bottom quadrant + crossbar
        drawArc(
            color = GoogleBlue,
            startAngle = -14f,
            sweepAngle = 58f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = GoogleGreen,
            startAngle = 44f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = GoogleYellow,
            startAngle = 136f,
            sweepAngle = 86f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Red top arc
        drawArc(
            color = GoogleRed,
            startAngle = 222f,
            sweepAngle = 98f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Blue horizontal crossbar
        drawLine(
            color = GoogleBlue,
            start = Offset(w * 0.50f, w * 0.50f),
            end = Offset(w - inset + stroke * 0.16f, w * 0.50f),
            strokeWidth = stroke * 0.90f,
            cap = StrokeCap.Butt
        )
    }
}

/**
 * Exact clean minimalist app icon:
 * - Outer squircle (#0E1117) handled by caller NeonGlassCard with 4-color Google neon rim
 * - Crisp white rounded vertical rectangle outline representing a minimalist remote body
 * - Centered official, undistorted 4-color Google 'G' emblem
 */
@Composable
fun MinimalistGRemoteIcon(
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val rectW = w * 0.54f
            val rectH = h * 0.72f
            val left = (w - rectW) / 2f
            val top = (h - rectH) / 2f
            val corner = rectW * 0.24f
            val strokeW = (w * 0.036f).coerceAtLeast(2.2f)

            drawRoundRect(
                color = Color.White,
                topLeft = Offset(left, top),
                size = Size(rectW, rectH),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = strokeW)
            )
        }
        OfficialGoogleGLogo(size = size * 0.34f)
    }
}

/**
 * Exact 100% STATIC, ZERO-ANIMATION minimalist app icon matching the user's reference image:
 * - Pure vector Canvas (never blurs, never shifts, never rotates, never pulses)
 * - Outer squircle (#0E1117) with static smooth 4-corner Google neon border
 *   (Blue TL -> Red TR -> Yellow BR -> Green BL) and soft isolated static halo strictly behind
 * - Sleek crisp white vertical rounded rectangle outline (remote body)
 * - Official undistorted 4-color Google 'G' vector logo centered inside
 */
@Composable
fun StaticGRemoteSquircleIcon(
    size: Dp = 96.dp,
    glowPhase: Float? = null,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val u = w / 108f

                // Exact 108x108 adaptive squircle proportions: x=19..89, y=19..89, rx=17
                val sqLeft = 14f * u
                val sqTop = 14f * u
                val sqW = 80f * u
                val sqH = 80f * u
                val sqCorner = 19f * u
                val rimStroke = (3.0f * u).coerceAtLeast(2.0f)

                // Balanced bold remote silhouette: matches x=39..69, y=31..77, rx=5.5, strokeWidth=2.8
                val bodyLeft = 37.5f * u
                val bodyTop = 28.5f * u
                val bodyW = 33f * u
                val bodyH = 51f * u
                val bodyCorner = 6.2f * u
                val bodyStroke = (3.0f * u).coerceAtLeast(2.2f)

                val cachedShader = RotatingSweepShader(
                    colors = listOf(
                        Color(0xFF4285F4), // Blue TL
                        Color(0xFFEA4335), // Red TR
                        Color(0xFFFBBC05), // Yellow BR
                        Color(0xFF34A853), // Green BL
                        Color(0xFF4285F4)
                    ),
                    cx = w / 2f,
                    cy = h / 2f
                )

                val glossBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    start = Offset(sqLeft, sqTop),
                    end = Offset(sqLeft + sqW * 0.72f, sqTop + sqH * 0.64f)
                )

                val innerGlassBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.13f),
                        Color.White.copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    start = Offset(bodyLeft, bodyTop),
                    end = Offset(bodyLeft + bodyW, bodyTop + bodyH)
                )

                // Outer neon halo steps strictly behind the squircle
                val glowSteps = listOf(
                    Triple(9.5f * u, 0.10f, 8.0f * u),
                    Triple(6.5f * u, 0.18f, 5.5f * u),
                    Triple(3.8f * u, 0.28f, 3.6f * u),
                    Triple(1.8f * u, 0.42f, 2.2f * u)
                )

                // Subtle inward neon bloom hugging the inner edge of the squircle
                val inwardBloomSteps = listOf(
                    Triple(2.0f * u, 0.24f, 4.0f * u),
                    Triple(4.8f * u, 0.12f, 6.5f * u)
                )

                // Official undistorted 4-color Google 'G' (scaled identically to 17dp inside 108dp)
                val gSize = 19.0f * u
                val gScale = gSize / 24f
                val ox = (w - gSize) / 2f
                val oy = (h - gSize) / 2f

                val bluePath = Path().apply {
                    moveTo(ox + 22.56f * gScale, oy + 12.25f * gScale)
                    cubicTo(
                        ox + 22.56f * gScale, oy + 11.47f * gScale,
                        ox + 22.49f * gScale, oy + 10.72f * gScale,
                        ox + 22.36f * gScale, oy + 10.00f * gScale
                    )
                    lineTo(ox + 12.00f * gScale, oy + 10.00f * gScale)
                    lineTo(ox + 12.00f * gScale, oy + 14.26f * gScale)
                    lineTo(ox + 17.92f * gScale, oy + 14.26f * gScale)
                    cubicTo(
                        ox + 17.66f * gScale, oy + 15.63f * gScale,
                        ox + 16.88f * gScale, oy + 16.79f * gScale,
                        ox + 15.71f * gScale, oy + 17.57f * gScale
                    )
                    lineTo(ox + 15.71f * gScale, oy + 20.34f * gScale)
                    lineTo(ox + 19.28f * gScale, oy + 20.34f * gScale)
                    cubicTo(
                        ox + 21.36f * gScale, oy + 18.42f * gScale,
                        ox + 22.56f * gScale, oy + 15.60f * gScale,
                        ox + 22.56f * gScale, oy + 12.25f * gScale
                    )
                    close()
                }
                val greenPath = Path().apply {
                    moveTo(ox + 12.00f * gScale, oy + 23.00f * gScale)
                    cubicTo(
                        ox + 14.97f * gScale, oy + 23.00f * gScale,
                        ox + 17.46f * gScale, oy + 22.02f * gScale,
                        ox + 19.28f * gScale, oy + 20.34f * gScale
                    )
                    lineTo(ox + 15.71f * gScale, oy + 17.57f * gScale)
                    cubicTo(
                        ox + 14.73f * gScale, oy + 18.23f * gScale,
                        ox + 13.48f * gScale, oy + 18.63f * gScale,
                        ox + 12.00f * gScale, oy + 18.63f * gScale
                    )
                    cubicTo(
                        ox + 9.14f * gScale, oy + 18.63f * gScale,
                        ox + 6.71f * gScale, oy + 16.70f * gScale,
                        ox + 5.84f * gScale, oy + 14.10f * gScale
                    )
                    lineTo(ox + 2.18f * gScale, oy + 14.10f * gScale)
                    lineTo(ox + 2.18f * gScale, oy + 16.94f * gScale)
                    cubicTo(
                        ox + 3.99f * gScale, oy + 20.53f * gScale,
                        ox + 7.70f * gScale, oy + 23.00f * gScale,
                        ox + 12.00f * gScale, oy + 23.00f * gScale
                    )
                    close()
                }
                val yellowPath = Path().apply {
                    moveTo(ox + 5.84f * gScale, oy + 14.09f * gScale)
                    cubicTo(
                        ox + 5.62f * gScale, oy + 13.43f * gScale,
                        ox + 5.49f * gScale, oy + 12.73f * gScale,
                        ox + 5.49f * gScale, oy + 12.00f * gScale
                    )
                    cubicTo(
                        ox + 5.49f * gScale, oy + 11.27f * gScale,
                        ox + 5.62f * gScale, oy + 10.57f * gScale,
                        ox + 5.84f * gScale, oy + 9.91f * gScale
                    )
                    lineTo(ox + 5.84f * gScale, oy + 7.07f * gScale)
                    lineTo(ox + 2.18f * gScale, oy + 7.07f * gScale)
                    cubicTo(
                        ox + 1.43f * gScale, oy + 8.55f * gScale,
                        ox + 1.00f * gScale, oy + 10.22f * gScale,
                        ox + 1.00f * gScale, oy + 12.00f * gScale
                    )
                    cubicTo(
                        ox + 1.00f * gScale, oy + 13.78f * gScale,
                        ox + 1.43f * gScale, oy + 15.45f * gScale,
                        ox + 2.18f * gScale, oy + 16.93f * gScale
                    )
                    lineTo(ox + 5.03f * gScale, oy + 14.71f * gScale)
                    lineTo(ox + 5.84f * gScale, oy + 14.09f * gScale)
                    close()
                }
                val redPath = Path().apply {
                    moveTo(ox + 12.00f * gScale, oy + 5.38f * gScale)
                    cubicTo(
                        ox + 13.62f * gScale, oy + 5.38f * gScale,
                        ox + 15.06f * gScale, oy + 5.94f * gScale,
                        ox + 16.21f * gScale, oy + 7.02f * gScale
                    )
                    lineTo(ox + 19.36f * gScale, oy + 3.87f * gScale)
                    cubicTo(
                        ox + 17.45f * gScale, oy + 2.09f * gScale,
                        ox + 14.97f * gScale, oy + 1.00f * gScale,
                        ox + 12.00f * gScale, oy + 1.00f * gScale
                    )
                    cubicTo(
                        ox + 7.70f * gScale, oy + 1.00f * gScale,
                        ox + 3.99f * gScale, oy + 3.47f * gScale,
                        ox + 2.18f * gScale, oy + 7.07f * gScale
                    )
                    lineTo(ox + 5.84f * gScale, oy + 9.91f * gScale)
                    cubicTo(
                        ox + 6.71f * gScale, oy + 7.31f * gScale,
                        ox + 9.14f * gScale, oy + 5.38f * gScale,
                        ox + 12.00f * gScale, oy + 5.38f * gScale
                    )
                    close()
                }

                onDrawBehind {
                    val rimBrush = cachedShader.brushAt((glowPhase ?: 0f) + 225f)

                    // 1. Soft outer 4-color neon glow strictly BEHIND squircle
                    for ((expand, alpha, strokeW) in glowSteps) {
                        drawRoundRect(
                            brush = rimBrush,
                            topLeft = Offset(sqLeft - expand * 0.36f, sqTop - expand * 0.36f),
                            size = Size(sqW + expand * 0.72f, sqH + expand * 0.72f),
                            cornerRadius = CornerRadius(sqCorner + expand * 0.36f, sqCorner + expand * 0.36f),
                            alpha = alpha,
                            style = Stroke(width = strokeW)
                        )
                    }

                    // 2. Deep pitch-black obsidian #090C12 squircle fill
                    drawRoundRect(
                        color = Color(0xFF090C12),
                        topLeft = Offset(sqLeft, sqTop),
                        size = Size(sqW, sqH),
                        cornerRadius = CornerRadius(sqCorner, sqCorner)
                    )

                    // 3. Soft inward 4-color neon bloom hugging the squircle edge
                    for ((inset, alpha, strokeW) in inwardBloomSteps) {
                        drawRoundRect(
                            brush = rimBrush,
                            topLeft = Offset(sqLeft + inset, sqTop + inset),
                            size = Size((sqW - inset * 2f).coerceAtLeast(0f), (sqH - inset * 2f).coerceAtLeast(0f)),
                            cornerRadius = CornerRadius((sqCorner - inset).coerceAtLeast(0f)),
                            alpha = alpha,
                            style = Stroke(width = strokeW)
                        )
                    }

                    // 4. Glossy ColorOS top-left diagonal liquid-glass sheen
                    drawRoundRect(
                        brush = glossBrush,
                        topLeft = Offset(sqLeft, sqTop),
                        size = Size(sqW, sqH),
                        cornerRadius = CornerRadius(sqCorner, sqCorner)
                    )

                    // 5. Vibrant razor-sharp 4-color Google neon perimeter rim
                    drawRoundRect(
                        brush = rimBrush,
                        topLeft = Offset(sqLeft, sqTop),
                        size = Size(sqW, sqH),
                        cornerRadius = CornerRadius(sqCorner, sqCorner),
                        style = Stroke(width = rimStroke)
                    )

                    // 6. Subtle glossy liquid-glass fill inside remote outline
                    drawRoundRect(
                        brush = innerGlassBrush,
                        topLeft = Offset(bodyLeft, bodyTop),
                        size = Size(bodyW, bodyH),
                        cornerRadius = CornerRadius(bodyCorner, bodyCorner)
                    )

                    // 7. Razor-sharp motionless bold white remote outline (ZERO blur)
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(bodyLeft, bodyTop),
                        size = Size(bodyW, bodyH),
                        cornerRadius = CornerRadius(bodyCorner, bodyCorner),
                        style = Stroke(width = bodyStroke)
                    )

                    // 8. Crisp official 4-color Google 'G' vector emblem (ZERO blur)
                    drawPath(path = bluePath, color = GoogleBlue)
                    drawPath(path = greenPath, color = GoogleGreen)
                    drawPath(path = yellowPath, color = GoogleYellow)
                    drawPath(path = redPath, color = GoogleRed)
                }
            }
    )
}

/**
 * Exact high-resolution vector futuristic liquid-glass remote app icon:
 * - Outer rounded squircle (#0A0D14) with glowing 4-color Google neon border
 * - Centered vertical translucent glass TV remote body
 * - Top: Glowing 4-color Google 'G' emblem
 * - Middle: 4-segment neon D-pad ring (Red Up, Yellow Right, Green Down, Blue Left) + glowing blue OK
 * - Bottom: Two crisp rows (Power, Back, Home / Vol-, Vol+)
 */
@Composable
fun LiquidGlassRemoteAppIcon(
    size: Dp = 128.dp,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f

            // Translucent vertical glass TV remote body centered inside squircle
            val bodyW = w * 0.50f
            val bodyH = h * 0.80f
            val bodyLeft = (w - bodyW) / 2f
            val bodyTop = (h - bodyH) / 2f
            val bodyCorner = CornerRadius(bodyW * 0.24f, bodyW * 0.24f)

            // Remote body glass fill
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A2233), Color(0xFF0E131D), Color(0xFF0B0E16)),
                    startY = bodyTop,
                    endY = bodyTop + bodyH
                ),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = bodyCorner
            )
            // Subtle diagonal specular glass sheen inside remote body
            val sheenPath = Path().apply {
                moveTo(bodyLeft + bodyW * 0.58f, bodyTop)
                lineTo(bodyLeft + bodyW * 0.90f, bodyTop)
                lineTo(bodyLeft + bodyW * 0.28f, bodyTop + bodyH)
                lineTo(bodyLeft + bodyW * 0.04f, bodyTop + bodyH)
                close()
            }
            drawPath(
                path = sheenPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.09f), Color.Transparent),
                    start = Offset(bodyLeft, bodyTop),
                    end = Offset(bodyLeft + bodyW, bodyTop + bodyH)
                )
            )
            // Crisp remote body rim
            drawRoundRect(
                color = Color.White.copy(alpha = 0.24f),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = bodyCorner,
                style = Stroke(width = w * 0.012f)
            )

            // 1. TOP: 4-Color Google 'G' emblem
            val gSize = bodyW * 0.34f
            val gCy = bodyTop + bodyH * 0.16f
            val gStroke = gSize * 0.24f
            val gTopLeft = Offset(cx - gSize / 2f, gCy - gSize / 2f)
            val gArcSize = Size(gSize, gSize)
            // Isolated subtle glow behind G
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(GoogleBlue.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, gCy),
                    radius = gSize * 0.95f
                ),
                radius = gSize * 0.95f,
                center = Offset(cx, gCy)
            )
            drawArc(GoogleBlue, -14f, 58f, false, gTopLeft, gArcSize, style = Stroke(gStroke, cap = StrokeCap.Butt))
            drawArc(GoogleGreen, 44f, 92f, false, gTopLeft, gArcSize, style = Stroke(gStroke, cap = StrokeCap.Butt))
            drawArc(GoogleYellow, 136f, 86f, false, gTopLeft, gArcSize, style = Stroke(gStroke, cap = StrokeCap.Butt))
            drawArc(GoogleRed, 222f, 98f, false, gTopLeft, gArcSize, style = Stroke(gStroke, cap = StrokeCap.Butt))
            drawLine(
                color = GoogleBlue,
                start = Offset(cx, gCy),
                end = Offset(cx + gSize * 0.54f, gCy),
                strokeWidth = gStroke * 0.92f,
                cap = StrokeCap.Butt
            )

            // 2. MIDDLE: Circular 4-segment neon D-pad ring + glowing blue OK circle
            val dpadCy = bodyTop + bodyH * 0.46f
            val dpadOuterR = bodyW * 0.36f
            val dpadStroke = bodyW * 0.032f
            val dpadTopLeft = Offset(cx - dpadOuterR, dpadCy - dpadOuterR)
            val dpadBox = Size(dpadOuterR * 2f, dpadOuterR * 2f)

            // Subtle isolated halo under D-pad
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(GoogleBlue.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(cx, dpadCy),
                    radius = dpadOuterR * 1.25f
                ),
                radius = dpadOuterR * 1.25f,
                center = Offset(cx, dpadCy)
            )

            // 4 crisp neon arc segments (Red Up, Yellow Right, Green Down, Blue Left)
            drawArc(GoogleRed, 232f, 76f, false, dpadTopLeft, dpadBox, style = Stroke(dpadStroke, cap = StrokeCap.Round))
            drawArc(GoogleYellow, 322f, 76f, false, dpadTopLeft, dpadBox, style = Stroke(dpadStroke, cap = StrokeCap.Round))
            drawArc(GoogleGreen, 52f, 76f, false, dpadTopLeft, dpadBox, style = Stroke(dpadStroke, cap = StrokeCap.Round))
            drawArc(GoogleBlue, 142f, 76f, false, dpadTopLeft, dpadBox, style = Stroke(dpadStroke, cap = StrokeCap.Round))

            // 4 crisp directional chevrons matching each segment color
            val arrowDist = dpadOuterR * 0.72f
            val arrowLen = dpadOuterR * 0.16f
            val arrowW = bodyW * 0.022f
            // Red Up chevron
            val upP = Path().apply {
                moveTo(cx - arrowLen, dpadCy - arrowDist + arrowLen * 0.45f)
                lineTo(cx, dpadCy - arrowDist - arrowLen * 0.45f)
                lineTo(cx + arrowLen, dpadCy - arrowDist + arrowLen * 0.45f)
            }
            drawPath(upP, GoogleRed, style = Stroke(arrowW, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // Yellow Right chevron
            val rtP = Path().apply {
                moveTo(cx + arrowDist - arrowLen * 0.45f, dpadCy - arrowLen)
                lineTo(cx + arrowDist + arrowLen * 0.45f, dpadCy)
                lineTo(cx + arrowDist - arrowLen * 0.45f, dpadCy + arrowLen)
            }
            drawPath(rtP, GoogleYellow, style = Stroke(arrowW, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // Green Down chevron
            val dnP = Path().apply {
                moveTo(cx - arrowLen, dpadCy + arrowDist - arrowLen * 0.45f)
                lineTo(cx, dpadCy + arrowDist + arrowLen * 0.45f)
                lineTo(cx + arrowLen, dpadCy + arrowDist - arrowLen * 0.45f)
            }
            drawPath(dnP, GoogleGreen, style = Stroke(arrowW, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // Blue Left chevron
            val ltP = Path().apply {
                moveTo(cx - arrowDist + arrowLen * 0.45f, dpadCy - arrowLen)
                lineTo(cx - arrowDist - arrowLen * 0.45f, dpadCy)
                lineTo(cx - arrowDist + arrowLen * 0.45f, dpadCy + arrowLen)
            }
            drawPath(ltP, GoogleBlue, style = Stroke(arrowW, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Glowing blue center OK circle
            val okR = dpadOuterR * 0.45f
            drawCircle(color = Color(0xFF102446), radius = okR, center = Offset(cx, dpadCy))
            drawCircle(
                color = GoogleBlue,
                radius = okR,
                center = Offset(cx, dpadCy),
                style = Stroke(width = bodyW * 0.026f)
            )

            // 3. BOTTOM: Two neat rows of crisp circular glass buttons
            val btnR = bodyW * 0.11f
            val row1Y = bodyTop + bodyH * 0.74f
            val row2Y = bodyTop + bodyH * 0.88f
            val row1Xs = listOf(cx - bodyW * 0.28f, cx, cx + bodyW * 0.28f)
            val row2Xs = listOf(cx - bodyW * 0.16f, cx + bodyW * 0.16f)
            val glyphStroke = bodyW * 0.016f

            // Row 1 backgrounds: Power, Back, Home
            row1Xs.forEachIndexed { i, bx ->
                drawCircle(color = Color(0xFF141B29), radius = btnR, center = Offset(bx, row1Y))
                drawCircle(
                    color = if (i == 0) GoogleRed.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.28f),
                    radius = btnR,
                    center = Offset(bx, row1Y),
                    style = Stroke(width = bodyW * 0.012f)
                )
            }
            // Power glyph
            val px = row1Xs[0]
            val pArc = btnR * 0.46f
            drawArc(
                color = Color(0xFFFFA8A3),
                startAngle = -55f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(px - pArc, row1Y - pArc),
                size = Size(pArc * 2f, pArc * 2f),
                style = Stroke(glyphStroke, cap = StrokeCap.Round)
            )
            drawLine(
                color = Color(0xFFFFA8A3),
                start = Offset(px, row1Y - btnR * 0.56f),
                end = Offset(px, row1Y - btnR * 0.08f),
                strokeWidth = glyphStroke,
                cap = StrokeCap.Round
            )
            // Back arrow glyph
            val bx = row1Xs[1]
            val backL = btnR * 0.36f
            drawLine(Color.White, Offset(bx + backL, row1Y), Offset(bx - backL, row1Y), glyphStroke, StrokeCap.Round)
            drawPath(
                Path().apply {
                    moveTo(bx - backL * 0.15f, row1Y - backL * 0.72f)
                    lineTo(bx - backL, row1Y)
                    lineTo(bx - backL * 0.15f, row1Y + backL * 0.72f)
                },
                Color.White,
                style = Stroke(glyphStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Home house glyph
            val hx = row1Xs[2]
            val hs = btnR * 0.40f
            drawPath(
                Path().apply {
                    moveTo(hx - hs, row1Y - hs * 0.05f)
                    lineTo(hx, row1Y - hs * 0.95f)
                    lineTo(hx + hs, row1Y - hs * 0.05f)
                    lineTo(hx + hs * 0.70f, row1Y - hs * 0.05f)
                    lineTo(hx + hs * 0.70f, row1Y + hs * 0.85f)
                    lineTo(hx - hs * 0.70f, row1Y + hs * 0.85f)
                    lineTo(hx - hs * 0.70f, row1Y - hs * 0.05f)
                    close()
                },
                Color.White,
                style = Stroke(glyphStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Row 2 backgrounds: Volume Down, Volume Up
            row2Xs.forEach { vx ->
                drawCircle(color = Color(0xFF141B29), radius = btnR, center = Offset(vx, row2Y))
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = btnR,
                    center = Offset(vx, row2Y),
                    style = Stroke(width = bodyW * 0.012f)
                )
            }
            // Vol - glyph (minus)
            val vdx = row2Xs[0]
            drawLine(Color.White, Offset(vdx - btnR * 0.36f, row2Y), Offset(vdx + btnR * 0.36f, row2Y), glyphStroke, StrokeCap.Round)
            // Vol + glyph (plus)
            val vux = row2Xs[1]
            drawLine(Color.White, Offset(vux - btnR * 0.36f, row2Y), Offset(vux + btnR * 0.36f, row2Y), glyphStroke, StrokeCap.Round)
            drawLine(Color.White, Offset(vux, row2Y - btnR * 0.36f), Offset(vux, row2Y + btnR * 0.36f), glyphStroke, StrokeCap.Round)
        }

        // Razor-sharp centered "OK" text inside the glowing blue center circle
        Text(
            text = "OK",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.095f).sp,
            color = Color(0xFFEAF4FF),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = size * (-0.032f))
        )
    }
}

/**
 * Official 4-pointed sparkling Gemini star rendered in official Google 4 colors
 * (Blue, Red, Yellow, Green) with glowing neon aura.
 */
@Composable
fun OfficialGeminiSparkleLogo(
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.46f

        // Subtle glowing aura behind star
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GoogleBlue.copy(alpha = 0.55f),
                    GoogleRed.copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(cx, cy)
        )

        val starPath = Path().apply {
            moveTo(cx, cy - r)
            cubicTo(cx, cy - r * 0.28f, cx + r * 0.28f, cy, cx + r, cy)
            cubicTo(cx + r * 0.28f, cy, cx, cy + r * 0.28f, cx, cy + r)
            cubicTo(cx, cy + r * 0.28f, cx - r * 0.28f, cy, cx - r, cy)
            cubicTo(cx - r * 0.28f, cy, cx, cy - r * 0.28f, cx, cy - r)
            close()
        }

        val brush = Brush.linearGradient(
            colors = listOf(GoogleBlue, GoogleRed, GoogleYellow, GoogleGreen),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
        drawPath(path = starPath, brush = brush)

        // Bright center specular glint
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = w * 0.08f,
            center = Offset(cx, cy)
        )
    }
}

/**
 * Renders authentic streaming app brand emblems for the 6-app grid and slide-up drawer.
 */
@Composable
fun StreamingBrandLogo(
    brandKey: String,
    accentHex: String = "#4285F4",
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    val key = brandKey.lowercase().trim()
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        when (key) {
            "netflix" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    // Background subtle glow
                    drawCircle(
                        brush = Brush.radialGradient(listOf(BrandNetflix.copy(alpha = 0.28f), Color.Transparent)),
                        radius = w * 0.6f
                    )
                    val leftX = w * 0.26f
                    val rightX = w * 0.74f
                    val barW = w * 0.16f
                    val topY = h * 0.14f
                    val botY = h * 0.86f
                    // Left stem
                    drawRect(color = Color(0xFFB20710), topLeft = Offset(leftX, topY), size = Size(barW, botY - topY))
                    // Right stem
                    drawRect(color = Color(0xFFB20710), topLeft = Offset(rightX - barW, topY), size = Size(barW, botY - topY))
                    // Diagonal ribbon
                    val ribbon = Path().apply {
                        moveTo(leftX, topY)
                        lineTo(leftX + barW, topY)
                        lineTo(rightX, botY)
                        lineTo(rightX - barW, botY)
                        close()
                    }
                    drawPath(ribbon, color = BrandNetflix)
                }
            }
            "youtube" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val pillW = w * 0.90f
                    val pillH = h * 0.64f
                    val left = (w - pillW) / 2f
                    val top = (h - pillH) / 2f
                    drawRoundRect(
                        color = BrandYouTube,
                        topLeft = Offset(left, top),
                        size = Size(pillW, pillH),
                        cornerRadius = CornerRadius(pillH * 0.28f, pillH * 0.28f)
                    )
                    val tri = Path().apply {
                        moveTo(w * 0.42f, h * 0.36f)
                        lineTo(w * 0.64f, h * 0.50f)
                        lineTo(w * 0.42f, h * 0.64f)
                        close()
                    }
                    drawPath(tri, color = Color.White)
                }
            }
            "jiocinema", "jiotv" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFF0080), BrandJioCinema, Color(0xFF7B1FA2))
                        ),
                        radius = w * 0.44f
                    )
                    val tri = Path().apply {
                        moveTo(w * 0.42f, w * 0.32f)
                        lineTo(w * 0.67f, w * 0.50f)
                        lineTo(w * 0.42f, w * 0.68f)
                        close()
                    }
                    drawPath(tri, color = Color.White)
                }
            }
            "prime", "primevideo" -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        drawCircle(
                            brush = Brush.radialGradient(listOf(BrandPrime.copy(alpha = 0.26f), Color.Transparent)),
                            radius = w * 0.6f
                        )
                        // Iconic curved smile arrow
                        val smile = Path().apply {
                            moveTo(w * 0.16f, h * 0.64f)
                            quadraticTo(w * 0.50f, h * 0.86f, w * 0.84f, h * 0.64f)
                        }
                        drawPath(
                            smile,
                            color = BrandPrime,
                            style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                        )
                        // Arrowhead
                        val arrow = Path().apply {
                            moveTo(w * 0.72f, h * 0.60f)
                            lineTo(w * 0.86f, h * 0.63f)
                            lineTo(w * 0.78f, h * 0.75f)
                        }
                        drawPath(
                            arrow,
                            color = BrandPrime,
                            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    Text(
                        text = "prime",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.25f).sp,
                        color = Color.White
                    )
                }
            }
            "hotstar", "disney" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF001A5C), BrandHotstar, Color(0xFF00D4FF))
                        ),
                        radius = w * 0.44f
                    )
                    // 6-point luminous starburst
                    val cx = w / 2f
                    val cy = h / 2f
                    val star = Path().apply {
                        val outer = w * 0.26f
                        val inner = w * 0.08f
                        moveTo(cx, cy - outer)
                        lineTo(cx + inner, cy - inner)
                        lineTo(cx + outer, cy)
                        lineTo(cx + inner, cy + inner)
                        lineTo(cx, cy + outer)
                        lineTo(cx - inner, cy + inner)
                        lineTo(cx - outer, cy)
                        lineTo(cx - inner, cy - inner)
                        close()
                    }
                    drawPath(star, color = Color.White)
                }
            }
            "sonyliv" -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = this.size.width
                        val h = this.size.height
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF00B4DB), Color(0xFF7B2CBF), BrandSonyLiv)
                            ),
                            topLeft = Offset(w * 0.08f, h * 0.14f),
                            size = Size(w * 0.84f, h * 0.72f),
                            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
                        )
                    }
                    Text(
                        text = "LIV",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.30f).sp,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                }
            }
            "zee5" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val inset = w * 0.14f
                    val s = w - inset * 2f
                    drawArc(
                        color = BrandZee5,
                        startAngle = -60f,
                        sweepAngle = 290f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(s, s),
                        style = Stroke(width = w * 0.14f, cap = StrokeCap.Round)
                    )
                    drawCircle(color = Color.White, radius = w * 0.12f, center = Offset(w * 0.50f, w * 0.50f))
                }
            }
            "spotify" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    drawCircle(color = BrandSpotify, radius = w * 0.44f)
                    val stroke = w * 0.075f
                    val black = Color(0xFF0A0F0C)
                    // 3 iconic curved sound waves
                    drawArc(
                        color = black, startAngle = 205f, sweepAngle = 128f, useCenter = false,
                        topLeft = Offset(w * 0.18f, w * 0.28f), size = Size(w * 0.64f, w * 0.44f),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = black, startAngle = 208f, sweepAngle = 122f, useCenter = false,
                        topLeft = Offset(w * 0.24f, w * 0.42f), size = Size(w * 0.52f, w * 0.36f),
                        style = Stroke(stroke * 0.88f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = black, startAngle = 212f, sweepAngle = 114f, useCenter = false,
                        topLeft = Offset(w * 0.29f, w * 0.55f), size = Size(w * 0.42f, w * 0.28f),
                        style = Stroke(stroke * 0.78f, cap = StrokeCap.Round)
                    )
                }
            }
            "music" -> Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = parseHexColorSafe(accentHex, GoogleGreen), modifier = Modifier.size(size * 0.68f))
            "tv" -> Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = parseHexColorSafe(accentHex, GoogleBlue), modifier = Modifier.size(size * 0.68f))
            "play" -> Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = parseHexColorSafe(accentHex, GoogleRed), modifier = Modifier.size(size * 0.74f))
            "ai" -> OfficialGeminiSparkleLogo(size = size * 0.78f)
            else -> Icon(Icons.Rounded.Star, contentDescription = null, tint = parseHexColorSafe(accentHex, GoogleYellow), modifier = Modifier.size(size * 0.68f))
        }
    }
}
