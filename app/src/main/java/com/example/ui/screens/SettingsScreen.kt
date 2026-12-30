package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SettingsInputAntenna
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserPreferences
import com.example.ui.components.LiquidGlassAmbientBackground
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonGlassPillButton
import com.example.ui.components.OfficialGeminiSparkleLogo
import com.example.ui.components.rememberNeonPhase
import com.example.ui.theme.GlassElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.parseHexColorSafe

private data class ThemePreset(
    val name: String,
    val c1: String,
    val c2: String,
    val c3: String,
    val c4: String
)

private val THEME_PRESETS = listOf(
    ThemePreset("Google Neon", "#4285F4", "#EA4335", "#FBBC05", "#34A853"),
    ThemePreset("Cyberpunk", "#00F5D4", "#FF006E", "#FFBE0B", "#8338EC"),
    ThemePreset("Ocean Aura", "#00B4D8", "#0077B6", "#90E0EF", "#48CAE4"),
    ThemePreset("Sunset Pulse", "#FF5400", "#FF0054", "#FFBD00", "#9E0059")
)

@Composable
fun SettingsScreen(
    userEmail: String?,
    preferences: UserPreferences,
    hasIrBlaster: Boolean,
    scannedRemotesCount: Int,
    onUpdatePreferences: ((UserPreferences) -> UserPreferences) -> Unit,
    onOpenColorOsAi: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val neonPhase = rememberNeonPhase(5000)
    val palette = LocalNeonPalette.current

    LiquidGlassAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Settings Hub",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TextPrimary
                )
            }

            // Account card
            NeonGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, phase = neonPhase) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Google Account", fontSize = 12.sp, color = TextTertiary)
                        Text(
                            text = userEmail ?: "Signed in",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Text("$scannedRemotesCount scanned remotes synced", fontSize = 11.5.sp, color = StatusConnectedGreen)
                    }
                    NeonGlassPillButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("settings_sign_out_button"),
                        cornerRadius = 24.dp,
                        borderWidth = 1.2.dp,
                        innerTint = StatusDisconnectedRed
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = StatusDisconnectedRed, modifier = Modifier.size(16.dp))
                            Text("Sign out", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StatusDisconnectedRed)
                        }
                    }
                }
            }

            // Theme & Neon Glow Controls
            NeonGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, phase = (neonPhase + 90f) % 360f) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Palette, null, tint = palette.c1, modifier = Modifier.size(19.dp))
                        Text("Neon Glow Theme (${preferences.themeName})", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
                    }

                    THEME_PRESETS.chunked(2).forEach { rowPresets ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            rowPresets.forEach { preset ->
                                val selected = preferences.themeName == preset.name
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) palette.c1.copy(alpha = 0.2f) else GlassElevated)
                                        .border(
                                            1.2.dp,
                                            if (selected) palette.c1 else Color.White.copy(alpha = 0.1f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            onUpdatePreferences {
                                                it.copy(
                                                    themeName = preset.name,
                                                    color1Hex = preset.c1,
                                                    color2Hex = preset.c2,
                                                    color3Hex = preset.c3,
                                                    color4Hex = preset.c4
                                                )
                                            }
                                        }
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(preset.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        listOf(preset.c1, preset.c2, preset.c3, preset.c4).forEach { hex ->
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(parseHexColorSafe(hex, Color.White))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text("Glow Intensity (${"%.1f".format(preferences.glowIntensity)}x)", fontSize = 12.sp, color = TextSecondary)
                    Slider(
                        value = preferences.glowIntensity.toFloat(),
                        onValueChange = { valF -> onUpdatePreferences { it.copy(glowIntensity = valF.toDouble()) } },
                        valueRange = 0.3f..1.9f,
                        colors = SliderDefaults.colors(thumbColor = palette.c1, activeTrackColor = palette.c1)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Ambient liquid-glass aura", fontSize = 13.sp, color = TextPrimary)
                        Switch(
                            checked = preferences.showExtraGlowAura,
                            onCheckedChange = { on -> onUpdatePreferences { it.copy(showExtraGlowAura = on) } },
                            colors = SwitchDefaults.colors(checkedTrackColor = palette.c1)
                        )
                    }

                    NeonGlassPillButton(
                        onClick = onOpenColorOsAi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        cornerRadius = 24.dp,
                        borderWidth = 1.2.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OfficialGeminiSparkleLogo(size = 18.dp)
                            Text("Customize further with ColorOS AI", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                    }
                }
            }

            // Hardware & Control Engine
            NeonGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, phase = (neonPhase + 210f) % 360f) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Vibration, null, tint = palette.c4, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Haptic Feedback", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = TextPrimary)
                            Text("Crisp tactile pulse on D-pad & clicks", fontSize = 11.sp, color = TextTertiary)
                        }
                        Switch(
                            checked = preferences.hapticsEnabled,
                            onCheckedChange = { on -> onUpdatePreferences { it.copy(hapticsEnabled = on) } },
                            colors = SwitchDefaults.colors(checkedTrackColor = palette.c4)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.SettingsInputAntenna, null, tint = if (hasIrBlaster) StatusConnectedGreen else palette.c2, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hardware IR Signal Engine", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = TextPrimary)
                            Text(
                                text = if (hasIrBlaster) "IR blaster detected on this device" else "Unsupported hardware • warning enforced",
                                fontSize = 11.sp,
                                color = if (hasIrBlaster) StatusConnectedGreen else TextTertiary
                            )
                        }
                        Switch(
                            checked = preferences.irEngineEnabled,
                            onCheckedChange = { on -> onUpdatePreferences { it.copy(irEngineEnabled = on) } },
                            colors = SwitchDefaults.colors(checkedTrackColor = palette.c2),
                            modifier = Modifier.testTag("settings_ir_toggle")
                        )
                    }

                    Text("3D Air Mouse Sensitivity (${"%.2f".format(preferences.airMouseSensitivity)}x)", fontSize = 12.sp, color = TextSecondary)
                    Slider(
                        value = preferences.airMouseSensitivity.toFloat(),
                        onValueChange = { valF -> onUpdatePreferences { it.copy(airMouseSensitivity = valF.toDouble()) } },
                        valueRange = 0.5f..2.6f,
                        colors = SliderDefaults.colors(thumbColor = palette.c3, activeTrackColor = palette.c3)
                    )
                }
            }

            // Footer Badge
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Powered by Dhakad UI & ColorOS AI",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                Text(
                    text = "Version ∞",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = TextTertiary
                )
            }
        }
    }
}
