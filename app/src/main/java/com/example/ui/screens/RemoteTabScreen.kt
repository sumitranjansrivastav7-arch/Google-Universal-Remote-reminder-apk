package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Input
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomButton
import com.example.data.TvCommand
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonGlassCircleButton
import com.example.ui.components.NeonGlassPillButton
import com.example.ui.components.StreamingBrandLogo
import com.example.ui.components.rememberNeonPhase
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassElevated
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.parseHexColorSafe

@Composable
fun RemoteTabScreen(
    buttons: List<CustomButton>,
    hapticsEnabled: Boolean,
    onSendCommand: (TvCommand) -> Unit,
    onAppShortcutClick: (CustomButton) -> Unit,
    onVoiceClick: () -> Unit,
    onKeypadClick: () -> Unit,
    onAddButtonClick: () -> Unit,
    onEditButtonClick: (CustomButton) -> Unit,
    onDeleteButtonClick: (String) -> Unit,
    onMoveButtonOrder: (CustomButton, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val neonPhase = rememberNeonPhase(6000)
    val palette = LocalNeonPalette.current
    var isDrawerOpen by remember { mutableStateOf(false) }

    fun haptic() {
        if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    val primarySix = remember(buttons) {
        val pinned = buttons.filter { it.pinnedPrimary }
        if (pinned.size >= 6) pinned.take(6) else (pinned + buttons.filterNot { it.pinnedPrimary }).take(6)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 6.dp, bottom = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Power / Input / Mute Utility Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeonGlassCircleButton(
                    onClick = { haptic(); onSendCommand(TvCommand.POWER) },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("remote_power_button"),
                    phase = neonPhase
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Power",
                        tint = StatusDisconnectedRed,
                        modifier = Modifier.size(24.dp)
                    )
                }

                NeonGlassPillButton(
                    onClick = { haptic(); onSendCommand(TvCommand.SOURCE) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("remote_input_button"),
                    cornerRadius = 24.dp,
                    phase = (neonPhase + 90f) % 360f
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Input, null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                        Text("Input", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }
                }

                NeonGlassCircleButton(
                    onClick = { haptic(); onSendCommand(TvCommand.MUTE) },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("remote_mute_button"),
                    phase = (neonPhase + 180f) % 360f
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = "Mute",
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // 2. Sculpted Circular Liquid-Glass D-Pad (Up / Down / Left / Right / OK)
            NeonGlassCard(
                modifier = Modifier.size(214.dp),
                cornerRadius = 107.dp,
                borderWidth = 2.dp,
                glowWidth = 8.dp,
                backgroundColor = Color(0xD80F1420),
                phase = neonPhase
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    DPadArrowButton(
                        icon = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Up",
                        testTag = "dpad_up",
                        onClick = { haptic(); onSendCommand(TvCommand.UP) },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 6.dp)
                    )
                    DPadArrowButton(
                        icon = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Down",
                        testTag = "dpad_down",
                        onClick = { haptic(); onSendCommand(TvCommand.DOWN) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 6.dp)
                    )
                    DPadArrowButton(
                        icon = Icons.Rounded.KeyboardArrowLeft,
                        contentDescription = "Left",
                        testTag = "dpad_left",
                        onClick = { haptic(); onSendCommand(TvCommand.LEFT) },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 6.dp)
                    )
                    DPadArrowButton(
                        icon = Icons.Rounded.KeyboardArrowRight,
                        contentDescription = "Right",
                        testTag = "dpad_right",
                        onClick = { haptic(); onSendCommand(TvCommand.RIGHT) },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 6.dp)
                    )

                    // Center glowing OK button
                    NeonGlassCircleButton(
                        onClick = {
                            if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            onSendCommand(TvCommand.OK)
                        },
                        modifier = Modifier
                            .size(84.dp)
                            .align(Alignment.Center)
                            .testTag("dpad_ok"),
                        borderWidth = 2.dp,
                        backgroundColor = Color(0xFF171E2E),
                        phase = (neonPhase + 180f) % 360f
                    ) {
                        Text(
                            text = "OK",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                    }
                }
            }

            // 3. Volume Rocker | Back & Home | Channel Rocker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerticalRockerPill(
                    topIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                    label = "VOL",
                    bottomIcon = Icons.AutoMirrored.Rounded.VolumeDown,
                    onTopClick = { haptic(); onSendCommand(TvCommand.VOL_UP) },
                    onBottomClick = { haptic(); onSendCommand(TvCommand.VOL_DOWN) },
                    topTag = "remote_vol_up",
                    bottomTag = "remote_vol_down",
                    phase = neonPhase,
                    modifier = Modifier.weight(1f)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1.1f)
                ) {
                    NeonGlassPillButton(
                        onClick = { haptic(); onSendCommand(TvCommand.BACK) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("remote_back_button"),
                        cornerRadius = 25.dp,
                        phase = (neonPhase + 60f) % 360f
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Text("Back", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                    }

                    NeonGlassPillButton(
                        onClick = { haptic(); onSendCommand(TvCommand.HOME) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("remote_home_button"),
                        cornerRadius = 25.dp,
                        phase = (neonPhase + 140f) % 360f
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Home, "Home", tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Text("Home", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                    }
                }

                VerticalRockerPill(
                    topIcon = Icons.Rounded.KeyboardArrowUp,
                    label = "CH",
                    bottomIcon = Icons.Rounded.KeyboardArrowDown,
                    onTopClick = { haptic(); onSendCommand(TvCommand.CH_UP) },
                    onBottomClick = { haptic(); onSendCommand(TvCommand.CH_DOWN) },
                    topTag = "remote_ch_up",
                    bottomTag = "remote_ch_down",
                    phase = (neonPhase + 220f) % 360f,
                    modifier = Modifier.weight(1f)
                )
            }

            // 4. Dedicated Glowing Action Bar: Microphone & Keypad (both with Google 4-color neon glow!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeonGlassPillButton(
                    onClick = { haptic(); onVoiceClick() },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("remote_mic_button"),
                    cornerRadius = 26.dp,
                    borderWidth = 1.7.dp,
                    phase = neonPhase
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Mic, "Voice Assistant", tint = palette.c1, modifier = Modifier.size(20.dp))
                        Text("Voice Mic", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = TextPrimary)
                    }
                }

                NeonGlassPillButton(
                    onClick = { haptic(); onKeypadClick() },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("remote_keypad_button"),
                    cornerRadius = 26.dp,
                    borderWidth = 1.7.dp,
                    phase = (neonPhase + 180f) % 360f
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Keyboard, "TV Keypad", tint = palette.c4, modifier = Modifier.size(20.dp))
                        Text("Keypad", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = TextPrimary)
                    }
                }
            }

            // 5. Primary 6-App Official Streaming Grid (3 x 2)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                primarySix.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { btn ->
                            StreamingAppTile(
                                button = btn,
                                onClick = { haptic(); onAppShortcutClick(btn) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 6. Phone-Style Swipe-Up Handle for Editable App/Button Drawer
            NeonGlassPillButton(
                onClick = { isDrawerOpen = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount < -14f) isDrawerOpen = true
                        }
                    }
                    .testTag("app_drawer_handle"),
                cornerRadius = 24.dp,
                borderWidth = 1.2.dp,
                phase = (neonPhase + 110f) % 360f
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.45f))
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Swipe up for App Drawer • Add & Edit Buttons",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Slide-Up Editable App/Button Drawer
        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spring(stiffness = Spring.StiffnessMedium)
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable { isDrawerOpen = false }
            ) {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                        .align(Alignment.BottomCenter)
                        .clickable(enabled = false) {}
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount > 24f) isDrawerOpen = false
                            }
                        },
                    cornerRadius = 30.dp,
                    borderWidth = 1.8.dp,
                    glowWidth = 8.dp,
                    backgroundColor = Color(0xF50E131E),
                    phase = neonPhase
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .padding(bottom = 78.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.35f))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "App & Button Drawer",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Launch, add, rename, reorder, or remove shortcuts",
                                    fontSize = 11.5.sp,
                                    color = TextTertiary
                                )
                            }
                            IconButton(onClick = { isDrawerOpen = false }) {
                                Icon(Icons.Rounded.Close, "Close drawer", tint = TextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // + Add Button / App action
                        NeonGlassPillButton(
                            onClick = { onAddButtonClick() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("drawer_add_button"),
                            cornerRadius = 24.dp,
                            borderWidth = 1.4.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = palette.c4, modifier = Modifier.size(19.dp))
                                Text(
                                    text = "+ Add Button / App",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(buttons, key = { _, b -> b.id }) { index, btn ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(GlassElevated)
                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                                        .clickable {
                                            haptic()
                                            onAppShortcutClick(btn)
                                            isDrawerOpen = false
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StreamingBrandLogo(
                                        brandKey = btn.brandKey,
                                        accentHex = btn.accentColorHex,
                                        size = 34.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(
                                                text = btn.label,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.5.sp,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (btn.pinnedPrimary) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PushPin,
                                                    contentDescription = "Pinned to primary grid",
                                                    tint = palette.c3,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = btn.actionPayload.ifBlank { btn.brandKey },
                                            fontSize = 11.sp,
                                            color = TextTertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (index > 0) {
                                        IconButton(onClick = { onMoveButtonOrder(btn, -1) }) {
                                            Icon(Icons.Rounded.ArrowUpward, "Move up", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (index < buttons.lastIndex) {
                                        IconButton(onClick = { onMoveButtonOrder(btn, 1) }) {
                                            Icon(Icons.Rounded.ArrowDownward, "Move down", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    IconButton(onClick = { onEditButtonClick(btn) }) {
                                        Icon(Icons.Rounded.Edit, "Edit button", tint = palette.c1, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteButtonClick(btn.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Delete button", tint = StatusDisconnectedRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DPadArrowButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = TextPrimary,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
private fun VerticalRockerPill(
    topIcon: ImageVector,
    label: String,
    bottomIcon: ImageVector,
    onTopClick: () -> Unit,
    onBottomClick: () -> Unit,
    topTag: String,
    bottomTag: String,
    phase: Float,
    modifier: Modifier = Modifier
) {
    NeonGlassCard(
        modifier = modifier.height(112.dp),
        cornerRadius = 26.dp,
        borderWidth = 1.5.dp,
        glowWidth = 5.dp,
        backgroundColor = GlassCard,
        phase = phase
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clickable(onClick = onTopClick)
                    .testTag(topTag),
                contentAlignment = Alignment.Center
            ) {
                Icon(topIcon, "$label up", tint = TextPrimary, modifier = Modifier.size(22.dp))
            }
            Text(
                text = label,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = TextTertiary,
                letterSpacing = 1.sp
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clickable(onClick = onBottomClick)
                    .testTag(bottomTag),
                contentAlignment = Alignment.Center
            ) {
                Icon(bottomIcon, "$label down", tint = TextPrimary, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun StreamingAppTile(
    button: CustomButton,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = remember(button.accentColorHex) {
        parseHexColorSafe(button.accentColorHex, Color(0xFF4285F4))
    }
    Box(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(accent.copy(alpha = 0.22f), Color(0xDD111622))
                )
            )
            .border(1.2.dp, accent.copy(alpha = 0.52f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag("app_tile_${button.brandKey}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StreamingBrandLogo(
                brandKey = button.brandKey,
                accentHex = button.accentColorHex,
                size = 34.dp
            )
            Text(
                text = button.label,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
