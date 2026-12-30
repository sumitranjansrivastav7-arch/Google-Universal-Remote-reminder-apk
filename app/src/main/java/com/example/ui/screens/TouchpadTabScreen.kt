package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DiscoveredTv
import com.example.data.TvCommand
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonGlassCircleButton
import com.example.ui.components.NeonGlassPillButton
import com.example.ui.components.rememberNeonPhase
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.delay

private data class TrailPoint(val pos: Offset, val createdAt: Long)

@Composable
fun TouchpadTabScreen(
    connectedDevice: DiscoveredTv?,
    isAirMouseActive: Boolean,
    cursorNormalized: Pair<Float, Float>,
    isUsingGyroscope: Boolean,
    hapticsEnabled: Boolean,
    onTouchMove: (dx: Float, dy: Float) -> Unit,
    onToggleAirMouse: () -> Unit,
    onOkClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onKeypadClick: () -> Unit,
    onRightClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val neonPhase = rememberNeonPhase(6000)
    val palette = LocalNeonPalette.current

    val trailPoints = remember { mutableStateListOf<TrailPoint>() }

    // Smooth 60-144 FPS trail fade cleanup loop
    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            if (trailPoints.isNotEmpty()) {
                val cutoff = System.currentTimeMillis() - 620L
                while (trailPoints.isNotEmpty() && trailPoints.first().createdAt < cutoff) {
                    trailPoints.removeAt(0)
                }
            }
        }
    }

    fun haptic() {
        if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    val modeLabel = if (connectedDevice != null) {
        "Universal Mouse • ${connectedDevice.mode.displayName}"
    } else {
        "Universal Mouse • Ready (Wi-Fi / P2P / BT HID)"
    }

    val airTint by animateColorAsState(
        targetValue = if (isAirMouseActive) StatusConnectedGreen else palette.c1,
        label = "air_tint"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active Universal Mouse routing badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Icon(Icons.Rounded.Mouse, null, tint = airTint, modifier = Modifier.size(16.dp))
                Text(
                    text = modeLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
            if (isAirMouseActive) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(StatusConnectedGreen.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isUsingGyroscope) "GYRO" else "ACCEL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusConnectedGreen
                    )
                }
            }
        }

        // Full-Area Gesture Touchpad with Authentic Google 4-Color Neon Swipe Trail
        NeonGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("touchpad_surface"),
            cornerRadius = 30.dp,
            borderWidth = if (isAirMouseActive) 2.2.dp else 1.7.dp,
            glowWidth = if (isAirMouseActive) 9.dp else 6.dp,
            backgroundColor = Color(0xDC0C101A),
            innerTint = if (isAirMouseActive) StatusConnectedGreen.copy(alpha = 0.18f) else null,
            phase = neonPhase
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { pos ->
                                haptic()
                                trailPoints.add(TrailPoint(pos, System.currentTimeMillis()))
                                onOkClick()
                            },
                            onDoubleTap = {
                                haptic()
                                onRightClick()
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { start ->
                                trailPoints.add(TrailPoint(start, System.currentTimeMillis()))
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                trailPoints.add(TrailPoint(change.position, System.currentTimeMillis()))
                                onTouchMove(dragAmount.x, dragAmount.y)
                            }
                        )
                    }
            ) {
                // Subtle architectural grid dots + flowing Google 4-color trail + live Air Mouse reticle
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val step = 44.dp.toPx()
                    var x = step
                    while (x < w) {
                        var y = step
                        while (y < h) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.045f),
                                radius = 1.5.dp.toPx(),
                                center = Offset(x, y)
                            )
                            y += step
                        }
                        x += step
                    }

                    // Google 4-color neon swipe trail
                    if (trailPoints.size >= 2) {
                        val now = System.currentTimeMillis()
                        val brush = Brush.linearGradient(
                            colors = listOf(palette.c1, palette.c2, palette.c3, palette.c4),
                            start = trailPoints.first().pos,
                            end = trailPoints.last().pos
                        )
                        val path = Path().apply {
                            moveTo(trailPoints.first().pos.x, trailPoints.first().pos.y)
                            for (i in 1 until trailPoints.size) {
                                val prev = trailPoints[i - 1].pos
                                val cur = trailPoints[i].pos
                                val midX = (prev.x + cur.x) / 2f
                                val midY = (prev.y + cur.y) / 2f
                                quadraticTo(prev.x, prev.y, midX, midY)
                            }
                        }
                        val newestAge = (now - trailPoints.last().createdAt).coerceAtLeast(0L)
                        val alpha = (1f - newestAge / 620f).coerceIn(0f, 1f)

                        // Soft outer neon halo stroke
                        drawPath(
                            path = path,
                            brush = brush,
                            alpha = alpha * 0.42f,
                            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        // Bright inner core ribbon
                        drawPath(
                            path = path,
                            brush = brush,
                            alpha = alpha * 0.95f,
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    // Live floating cursor reticle driven by Touchpad OR 3D Air Mouse
                    val cx = cursorNormalized.first * w
                    val cy = cursorNormalized.second * h
                    val reticleColor = if (isAirMouseActive) StatusConnectedGreen else palette.c1
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(reticleColor.copy(alpha = 0.45f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = 28.dp.toPx()
                        ),
                        radius = 28.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = reticleColor.copy(alpha = 0.9f),
                        radius = 8.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.5.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }

                // Helpful hint anchored cleanly at center when idle
                if (trailPoints.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isAirMouseActive) "Tilt phone like a Magic Wand" else "Swipe to move cursor",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = TextPrimary.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isAirMouseActive) {
                                "Kalman-smoothed 3D pointer active across all TV modes"
                            } else {
                                "Tap to click • Double-tap for right click"
                            },
                            fontSize = 12.sp,
                            color = TextTertiary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Dedicated Control Dock Below Touchpad (ALL 4 controls visible & functional)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Working "3D Air Mouse" Magic-Stick Toggle Button
            NeonGlassPillButton(
                onClick = { haptic(); onToggleAirMouse() },
                modifier = Modifier
                    .weight(1.3f)
                    .height(56.dp)
                    .testTag("air_mouse_toggle_button"),
                cornerRadius = 28.dp,
                borderWidth = if (isAirMouseActive) 2.dp else 1.5.dp,
                innerTint = if (isAirMouseActive) StatusConnectedGreen else null,
                phase = neonPhase
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = "3D Air Mouse",
                        tint = if (isAirMouseActive) StatusConnectedGreen else palette.c1,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = if (isAirMouseActive) "Air Mouse ON" else "3D Air Mouse",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isAirMouseActive) StatusConnectedGreen else TextPrimary,
                        maxLines = 1
                    )
                }
            }

            // 2. Dedicated center "OK" (Mouse Click / Select) button
            NeonGlassCircleButton(
                onClick = {
                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    onOkClick()
                },
                modifier = Modifier
                    .size(62.dp)
                    .testTag("touchpad_ok_button"),
                borderWidth = 2.dp,
                phase = (neonPhase + 90f) % 360f
            ) {
                Text(
                    text = "OK",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
            }

            // 3. Dedicated "Microphone" voice assistant button
            NeonGlassCircleButton(
                onClick = { haptic(); onVoiceClick() },
                modifier = Modifier
                    .size(54.dp)
                    .testTag("touchpad_mic_button"),
                borderWidth = 1.6.dp,
                phase = (neonPhase + 180f) % 360f
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice Assistant",
                    tint = palette.c2,
                    modifier = Modifier.size(21.dp)
                )
            }

            // 4. Dedicated "Keypad" toggle button
            NeonGlassCircleButton(
                onClick = { haptic(); onKeypadClick() },
                modifier = Modifier
                    .size(54.dp)
                    .testTag("touchpad_keypad_button"),
                borderWidth = 1.6.dp,
                phase = (neonPhase + 270f) % 360f
            ) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = "Keypad",
                    tint = palette.c4,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}
