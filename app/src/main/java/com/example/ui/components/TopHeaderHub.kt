package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectionMode
import com.example.data.DiscoveredTv
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassElevated
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

/**
 * Strictly Single-Line Top Header Bar aligning ALL 5 elements on the exact same Y-axis:
 * [Scan] [How to Use] [Dynamic Island Status Pill] [ColorOS AI (Gemini)] [Settings]
 */
@Composable
fun SingleLineTopHeader(
    connectedDevice: DiscoveredTv?,
    isHubExpanded: Boolean,
    onScanClick: () -> Unit,
    onHowToUseClick: () -> Unit,
    onStatusPillClick: () -> Unit,
    onColorOsAiClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neonPhase = rememberNeonPhase(6000)
    val isConnected = connectedDevice != null
    val statusColor by animateColorAsState(
        targetValue = if (isConnected) StatusConnectedGreen else StatusDisconnectedRed,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "status_color"
    )
    val statusText = if (isConnected) {
        val shortName = connectedDevice.name.take(12)
        "Connected"
    } else {
        "No TV found"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // 1. Top-Left 1: Scan
        HeaderNeonIconButton(
            onClick = onScanClick,
            contentDescription = "Scan physical remote",
            phase = neonPhase,
            testTag = "header_scan_button"
        ) {
            Icon(
                imageVector = Icons.Rounded.QrCodeScanner,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }

        // 2. Top-Left 2: How to Use
        HeaderNeonIconButton(
            onClick = onHowToUseClick,
            contentDescription = "How to use",
            phase = (neonPhase + 72f) % 360f,
            testTag = "header_help_button"
        ) {
            Icon(
                imageVector = Icons.Rounded.HelpOutline,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }

        // 3. Top-Center: Dynamic Island Status Pill (exact same Y-axis!)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            NeonGlassPillButton(
                onClick = onStatusPillClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("header_status_pill"),
                cornerRadius = 22.dp,
                borderWidth = if (isHubExpanded) 2.dp else 1.5.dp,
                backgroundColor = GlassCard,
                innerTint = statusColor,
                phase = (neonPhase + 144f) % 360f
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Glowing Red (#FF3B30) or Green (#34C759) indicator dot
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.36f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = if (isConnected) Color(0xFFD8FFE2) else Color(0xFFFFD8D6),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 4. Top-Right 1: ColorOS AI (Official 4-color Gemini sparkle)
        HeaderNeonIconButton(
            onClick = onColorOsAiClick,
            contentDescription = "Open ColorOS AI",
            phase = (neonPhase + 216f) % 360f,
            testTag = "header_ai_button"
        ) {
            OfficialGeminiSparkleLogo(size = 22.dp)
        }

        // 5. Top-Right 2: Settings
        HeaderNeonIconButton(
            onClick = onSettingsClick,
            contentDescription = "Settings",
            phase = (neonPhase + 288f) % 360f,
            testTag = "header_settings_button"
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun HeaderNeonIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    phase: Float,
    testTag: String,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = true, color = Color.White.copy(alpha = 0.25f)),
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        // Visual 40dp glowing liquid-glass circle inside guaranteed 48dp touch target
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(GlassCard, CircleShape)
                .neonGlassBorder(
                    cornerRadius = 20.dp,
                    borderWidth = 1.4.dp,
                    glowWidth = 4.dp,
                    phase = phase
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

/**
 * Dynamic Island / ColorOS Live Alert Spring-Motion Expandable Connectivity Hub.
 */
@Composable
fun ExpandedConnectivityHubOverlay(
    visible: Boolean,
    connectedDevice: DiscoveredTv?,
    selectedMode: ConnectionMode,
    isScanning: Boolean,
    devices: List<DiscoveredTv>,
    connectionError: String?,
    onSelectMode: (ConnectionMode) -> Unit,
    onConnect: (DiscoveredTv) -> Unit,
    onDisconnect: () -> Unit,
    onConnectManualIp: (name: String, host: String, port: String) -> Unit,
    onDeleteSaved: (String) -> Unit,
    onRescan: () -> Unit,
    onDismiss: () -> Unit
) {
    val isConnected = connectedDevice != null
    val statusColor = if (isConnected) StatusConnectedGreen else StatusDisconnectedRed
    val neonPhase = rememberNeonPhase(4600)
    val palette = LocalNeonPalette.current

    var manualName by remember { mutableStateOf("") }
    var manualHost by remember { mutableStateOf("") }
    var manualPort by remember { mutableStateOf("6466") }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + expandVertically(
            expandFrom = Alignment.Top,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f)
        ),
        exit = fadeOut(tween(160)) + shrinkVertically(
            shrinkTowards = Alignment.Top,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            NeonGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 64.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount < -18f) onDismiss()
                        }
                    },
                cornerRadius = 28.dp,
                borderWidth = 1.9.dp,
                glowWidth = 8.dp,
                backgroundColor = Color(0xF00E121B),
                innerTint = statusColor.copy(alpha = 0.35f),
                phase = neonPhase
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // 1. Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Column {
                                Text(
                                    text = if (isConnected) "Connected" else "No TV found",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = TextPrimary
                                )
                                if (connectedDevice != null) {
                                    Text(
                                        text = "${connectedDevice.name} • ${connectedDevice.mode.displayName}",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        color = StatusConnectedGreen
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isConnected) {
                                IconButton(
                                    onClick = onDisconnect,
                                    modifier = Modifier.testTag("hub_disconnect_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LinkOff,
                                        contentDescription = "Disconnect TV",
                                        tint = StatusDisconnectedRed
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("hub_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close connectivity hub",
                                    tint = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. 5-Mode Connectivity Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ConnectionMode.entries.forEach { mode ->
                            val selected = mode == selectedMode
                            val icon: ImageVector = when (mode) {
                                ConnectionMode.WIFI -> Icons.Rounded.Wifi
                                ConnectionMode.WIFI_DIRECT -> Icons.Rounded.WifiTethering
                                ConnectionMode.HOTSPOT -> Icons.Rounded.Radar
                                ConnectionMode.MANUAL_IP -> Icons.Rounded.Lan
                                ConnectionMode.BLUETOOTH_HID -> Icons.Rounded.Bluetooth
                            }
                            val chipColor = if (selected) palette.c1 else Color.White.copy(alpha = 0.08f)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(chipColor.copy(alpha = if (selected) 0.25f else 0.08f))
                                    .border(
                                        width = if (selected) 1.4.dp else 1.dp,
                                        color = if (selected) palette.c1 else Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable { onSelectMode(mode) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                                    .testTag("mode_chip_${mode.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(icon, contentDescription = null, tint = if (selected) TextPrimary else TextSecondary, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = mode.shortLabel,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = if (selected) TextPrimary else TextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Manual IP Form when MANUAL_IP mode is selected
                    if (selectedMode == ConnectionMode.MANUAL_IP) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(GlassElevated)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = manualName,
                                onValueChange = { manualName = it },
                                label = { Text("TV Name (optional)", fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = palette.c1,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = manualHost,
                                    onValueChange = { manualHost = it },
                                    label = { Text("IP Address", fontSize = 12.sp) },
                                    placeholder = { Text("192.168.1.50", fontSize = 12.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = palette.c1,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1.7f)
                                        .testTag("manual_ip_input")
                                )
                                OutlinedTextField(
                                    value = manualPort,
                                    onValueChange = { manualPort = it },
                                    label = { Text("Port", fontSize = 12.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = palette.c1,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .testTag("manual_port_input")
                                )
                            }
                            // Auto-port presets
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Presets:", fontSize = 11.sp, color = TextTertiary)
                                listOf("6466" to "Google TV", "5555" to "ADB", "8009" to "Cast").forEach { (port, label) ->
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .clickable { manualPort = port }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("$label ($port)", fontSize = 10.5.sp, color = TextSecondary)
                                    }
                                }
                            }
                            NeonGlassPillButton(
                                onClick = { onConnectManualIp(manualName, manualHost, manualPort) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("manual_connect_button"),
                                cornerRadius = 24.dp,
                                borderWidth = 1.4.dp
                            ) {
                                Text(
                                    text = "Save & Connect",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = TextPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (!connectionError.isNullOrBlank()) {
                        Text(
                            text = connectionError,
                            fontSize = 11.5.sp,
                            color = StatusDisconnectedRed,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // 3. Discovered / Saved TV List
                    Text(
                        text = "Discovered & Saved TVs",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (devices.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.04f))
                                .padding(vertical = 20.dp, horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isScanning) {
                                    "Searching ${selectedMode.displayName} for TVs..."
                                } else {
                                    "No TVs discovered yet on ${selectedMode.displayName}. Tap Rescan or add via Manual IP."
                                },
                                fontSize = 12.5.sp,
                                color = TextTertiary
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(devices, key = { it.id }) { tv ->
                                val isThisConnected = connectedDevice?.id == tv.id ||
                                    (connectedDevice != null && connectedDevice.host == tv.host && connectedDevice.port == tv.port)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .border(
                                            1.dp,
                                            if (isThisConnected) StatusConnectedGreen.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (tv.mode == ConnectionMode.BLUETOOTH_HID) Icons.Rounded.Bluetooth else Icons.Rounded.Tv,
                                        contentDescription = null,
                                        tint = if (isThisConnected) StatusConnectedGreen else GoogleBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tv.name,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (tv.port > 0) "${tv.host}:${tv.port} • ${tv.mode.shortLabel}" else "${tv.mode.displayName}",
                                            fontSize = 11.sp,
                                            color = TextTertiary,
                                            maxLines = 1
                                        )
                                    }
                                    if (tv.isSaved && !isThisConnected) {
                                        IconButton(onClick = { onDeleteSaved(tv.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete saved TV",
                                                tint = TextTertiary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    NeonGlassPillButton(
                                        onClick = { onConnect(tv) },
                                        modifier = Modifier.height(48.dp),
                                        cornerRadius = 18.dp,
                                        borderWidth = 1.2.dp,
                                        innerTint = if (isThisConnected) StatusConnectedGreen else null
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (isThisConnected) {
                                                Icon(Icons.Rounded.CheckCircle, null, tint = StatusConnectedGreen, modifier = Modifier.size(14.dp))
                                            }
                                            Text(
                                                text = if (isThisConnected) "Connected" else "Connect",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isThisConnected) StatusConnectedGreen else TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Prominent Glowing Rescan Button (stationary alpha pulse, zero scale jitter)
                    val pulseTransition = rememberInfiniteTransition(label = "radar_pulse")
                    val pulseAlpha by pulseTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = if (isScanning) 0.45f else 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(700, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulse_alpha"
                    )

                    NeonGlassPillButton(
                        onClick = onRescan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("hub_rescan_button"),
                        cornerRadius = 25.dp,
                        borderWidth = 1.6.dp,
                        phase = (neonPhase + 180f) % 360f
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isScanning) Icons.Rounded.Radar else Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = palette.c1.copy(alpha = pulseAlpha),
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = if (isScanning) "Scanning..." else "Rescan",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
