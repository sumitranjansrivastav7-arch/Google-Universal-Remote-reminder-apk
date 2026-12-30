package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.data.CustomButton
import com.example.data.TvCommand
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonGlassCircleButton
import com.example.ui.components.NeonGlassPillButton
import com.example.ui.components.OfficialGeminiSparkleLogo
import com.example.ui.components.StreamingBrandLogo
import com.example.ui.components.rememberNeonPhase
import com.example.ui.theme.GlassElevated
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.parseHexColorSafe

@Composable
fun KeypadOverlayDialog(
    onSendText: (String) -> Unit,
    onSendKey: (TvCommand) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var text by remember { mutableStateOf("") }
    val palette = LocalNeonPalette.current

    Dialog(onDismissRequest = onDismiss) {
        NeonGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
            backgroundColor = Color(0xF50E131E),
            phase = rememberNeonPhase(4400)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("TV Keypad", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, "Close keypad", tint = TextSecondary)
                    }
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Type text for TV search / login", fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.c1,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("keypad_text_input")
                )

                // Quick Number Pad (1-9, 0)
                listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("⌫", "0", "OK")
                ).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassElevated)
                                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                    .clickable {
                                        when (key) {
                                            "⌫" -> if (text.isNotEmpty()) text = text.dropLast(1) else onSendKey(TvCommand.BACK)
                                            "OK" -> {
                                                if (text.isNotBlank()) {
                                                    onSendText(text)
                                                    text = ""
                                                } else onSendKey(TvCommand.OK)
                                            }
                                            else -> text += key
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "⌫") {
                                    Icon(Icons.AutoMirrored.Rounded.Backspace, "Backspace", tint = TextPrimary, modifier = Modifier.size(19.dp))
                                } else {
                                    Text(key, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
                                }
                            }
                        }
                    }
                }

                NeonGlassPillButton(
                    onClick = {
                        if (text.isNotBlank()) {
                            onSendText(text)
                            text = ""
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("keypad_send_button"),
                    cornerRadius = 24.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.Send, null, tint = palette.c4, modifier = Modifier.size(17.dp))
                        Text("Send to TV", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceAssistantDialog(
    onSpokenCommand: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    val palette = LocalNeonPalette.current
    var transcript by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose { recognizer?.destroy() }
    }

    fun startListening() {
        val sr = recognizer ?: return
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false }
            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    transcript = spoken
                    onSpokenCommand(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) transcript = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        try {
            sr.startListening(intent)
        } catch (_: Exception) {
            isListening = false
        }
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPermission = granted
        if (granted) startListening()
    }

    Dialog(onDismissRequest = onDismiss) {
        NeonGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
            backgroundColor = Color(0xF50E131E),
            phase = rememberNeonPhase(3600)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Voice Remote", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Close", tint = TextSecondary) }
                }

                NeonGlassCircleButton(
                    onClick = {
                        if (hasMicPermission) startListening()
                        else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier
                        .size(84.dp)
                        .testTag("voice_mic_trigger"),
                    borderWidth = 2.dp
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Start voice recognition",
                        tint = if (isListening) StatusDisconnectedRed else palette.c1,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = when {
                        isListening -> "Listening..."
                        transcript.isNotBlank() -> "\"$transcript\""
                        recognizer == null -> "Type a voice command below"
                        else -> "Tap mic and say \"Mute TV\" or \"Cyberpunk theme\""
                    },
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = transcript,
                    onValueChange = { transcript = it },
                    placeholder = { Text("Or type command...", fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.c1,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                NeonGlassPillButton(
                    onClick = {
                        if (transcript.isNotBlank()) {
                            onSpokenCommand(transcript)
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Run with ColorOS AI", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun HowToUseDialog(onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    val palette = LocalNeonPalette.current

    Dialog(onDismissRequest = onDismiss) {
        NeonGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
            backgroundColor = Color(0xF50E131E),
            phase = rememberNeonPhase(4800)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("How to Use", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = TextPrimary)
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Close", tint = TextSecondary) }
                }

                GuideItem(Icons.Rounded.Wifi, palette.c1, "Dynamic Island Hub", "Tap the top status pill to switch between Wi-Fi, Wi-Fi Direct, Hotspot, Manual IP, or Bluetooth HID.")
                GuideItem(Icons.Rounded.TouchApp, palette.c4, "Touchpad & Swipe Trails", "Switch to the Touchpad tab for smooth Google 4-color neon pointer control across any TV mode.")
                GuideItem(Icons.Rounded.AutoFixHigh, palette.c3, "3D Air Mouse", "Tap 3D Air Mouse to tilt your phone like a magic wand using Kalman-smoothed gyroscope tracking.")
                GuideItem(Icons.Rounded.QrCodeScanner, palette.c2, "Physical Remote Scanner", "Tap Scan (top-left) to capture any TV, AC, or Set-Top Box remote into a live digital layout.")

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OfficialGeminiSparkleLogo(size = 24.dp)
                    Column {
                        Text("ColorOS AI Control Engine", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                        Text("Ask ColorOS AI to customize colors, add buttons, toggle features, or send TV commands.", fontSize = 11.5.sp, color = TextSecondary)
                    }
                }

                NeonGlassPillButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Got it", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun GuideItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    desc: String
) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp).padding(top = 2.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
            Text(desc, fontSize = 11.5.sp, lineHeight = 16.sp, color = TextSecondary)
        }
    }
}

@Composable
fun AddEditButtonDialog(
    existing: CustomButton?,
    onSave: (id: String, label: String, brandKey: String, payload: String, accentHex: String, pinned: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val palette = LocalNeonPalette.current
    var label by remember(existing) { mutableStateOf(existing?.label ?: "") }
    var payload by remember(existing) { mutableStateOf(existing?.actionPayload ?: "") }
    var brandKey by remember(existing) { mutableStateOf(existing?.brandKey ?: "custom_star") }
    var accentHex by remember(existing) { mutableStateOf(existing?.accentColorHex ?: "#4285F4") }
    var pinned by remember(existing) { mutableStateOf(existing?.pinnedPrimary ?: false) }

    val icons = listOf("netflix", "youtube", "jiocinema", "prime", "hotstar", "sonyliv", "zee5", "spotify", "tv", "music", "play", "ai", "custom_star")
    val colors = listOf("#4285F4", "#EA4335", "#FBBC05", "#34A853", "#E50914", "#D9008D", "#00A8E1", "#8B5CF6", "#1DB954")

    Dialog(onDismissRequest = onDismiss) {
        NeonGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
            backgroundColor = Color(0xF50E131E),
            phase = rememberNeonPhase(4600)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (existing == null) "Add Button / App" else "Edit Button",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Button Label", fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.c1,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = payload,
                    onValueChange = { payload = it },
                    label = { Text("App Package or Action", fontSize = 12.sp) },
                    placeholder = { Text("com.spotify.tv.android", fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.c1,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Logo / Icon", fontSize = 11.5.sp, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    icons.forEach { key ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (brandKey == key) palette.c1.copy(alpha = 0.24f) else GlassElevated)
                                .border(1.dp, if (brandKey == key) palette.c1 else Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                                .clickable { brandKey = key },
                            contentAlignment = Alignment.Center
                        ) {
                            StreamingBrandLogo(brandKey = key, accentHex = accentHex, size = 28.dp)
                        }
                    }
                }

                Text("Accent Glow", fontSize = 11.5.sp, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colors.forEach { hex ->
                        val c = parseHexColorSafe(hex, palette.c1)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(if (accentHex == hex) 2.5.dp else 0.dp, Color.White, CircleShape)
                                .clickable { accentHex = hex }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pin to Primary 6-App Grid", fontSize = 12.5.sp, color = TextPrimary)
                    Switch(checked = pinned, onCheckedChange = { pinned = it })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    NeonGlassPillButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        borderWidth = 1.dp
                    ) {
                        Text("Cancel", fontSize = 13.sp, color = TextSecondary)
                    }
                    NeonGlassPillButton(
                        onClick = {
                            if (label.isNotBlank()) {
                                onSave(existing?.id ?: "", label, brandKey, payload, accentHex, pinned)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Save", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun IrHardwareWarningDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF141926),
        icon = {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = "Hardware Warning",
                tint = StatusDisconnectedRed,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "IR Blaster Not Detected",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = "This phone does not include a physical infrared (IR) emitter. Hardware IR transmission has been blocked automatically. Use Wi-Fi, Wi-Fi Direct, Hotspot, Manual IP, or Bluetooth HID to control your TV.",
                fontSize = 13.sp,
                color = TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("ir_warning_ok_button")) {
                Text("OK", fontWeight = FontWeight.SemiBold, color = LocalNeonPalette.current.c1)
            }
        }
    )
}
