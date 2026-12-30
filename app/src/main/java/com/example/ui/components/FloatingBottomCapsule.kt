package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RemoteTab
import com.example.ui.theme.GlassCard
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Unified Floating Bottom Capsule strictly containing 2 tabs:
 * 1. Remote
 * 2. Touchpad
 * Features smooth spring sliding liquid-glass highlight animation.
 */
@Composable
fun FloatingBottomCapsule(
    selectedTab: RemoteTab,
    onSelectTab: (RemoteTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val neonPhase = rememberNeonPhase(6000)
    val palette = LocalNeonPalette.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 40.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        NeonGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 320.dp)
                .height(60.dp),
            cornerRadius = 30.dp,
            borderWidth = 1.6.dp,
            glowWidth = 6.dp,
            backgroundColor = GlassCard,
            phase = neonPhase
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
            ) {
                val tabWidth = maxWidth / 2
                val offsetX by animateDpAsState(
                    targetValue = if (selectedTab == RemoteTab.REMOTE) 0.dp else tabWidth,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "capsule_slide"
                )

                // Sliding active liquid-glass pill indicator with subtle flowing 4-color rim
                Box(
                    modifier = Modifier
                        .offset(x = offsetX)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .drawWithCache {
                            val r = 25.dp.toPx()
                            val strokeW = 1.25.dp.toPx()
                            val cachedShader = RotatingSweepShader(
                                colors = palette.cycleColors,
                                cx = size.width / 2f,
                                cy = size.height / 2f
                            )
                            onDrawBehind {
                                drawRoundRect(
                                    brush = cachedShader.brushAt((neonPhase + 180f) % 360f),
                                    topLeft = Offset(strokeW / 2f, strokeW / 2f),
                                    size = Size((size.width - strokeW).coerceAtLeast(0f), (size.height - strokeW).coerceAtLeast(0f)),
                                    cornerRadius = CornerRadius(r, r),
                                    alpha = 0.65f,
                                    style = Stroke(width = strokeW)
                                )
                            }
                        }
                        .clip(RoundedCornerShape(25.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    palette.c1.copy(alpha = 0.30f),
                                    palette.c4.copy(alpha = 0.22f)
                                )
                            )
                        )
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    CapsuleTabItem(
                        label = "Remote",
                        icon = Icons.Rounded.SettingsRemote,
                        selected = selectedTab == RemoteTab.REMOTE,
                        onClick = { onSelectTab(RemoteTab.REMOTE) },
                        testTag = "tab_remote",
                        modifier = Modifier.weight(1f)
                    )
                    CapsuleTabItem(
                        label = "Touchpad",
                        icon = Icons.Rounded.TouchApp,
                        selected = selectedTab == RemoteTab.TOUCHPAD,
                        onClick = { onSelectTab(RemoteTab.TOUCHPAD) },
                        testTag = "tab_touchpad",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CapsuleTabItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(25.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) TextPrimary else TextSecondary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.5.sp,
            color = if (selected) TextPrimary else TextSecondary,
            maxLines = 1
        )
    }
}
