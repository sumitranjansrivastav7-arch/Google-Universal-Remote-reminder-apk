package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiChatMessage
import com.example.ui.components.LiquidGlassAmbientBackground
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonGlassCircleButton
import com.example.ui.components.OfficialGeminiSparkleLogo
import com.example.ui.components.rememberNeonPhase
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassElevated
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun ColorOsAiScreen(
    messages: List<AiChatMessage>,
    isLoading: Boolean,
    onSendPrompt: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val neonPhase = rememberNeonPhase(3800)
    val palette = LocalNeonPalette.current
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickChips = remember {
        listOf(
            "Cyberpunk neon theme",
            "Restore Google 4 colors",
            "Add Spotify shortcut",
            "Turn on 3D Air Mouse",
            "Mute TV",
            "Open Remote Scanner"
        )
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    LiquidGlassAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextPrimary)
                }
                OfficialGeminiSparkleLogo(size = 28.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ColorOS AI",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Control UI, themes, buttons, mouse & TV",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }
            }

            // Quick Action Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickChips.forEach { chip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(GlassCard)
                            .border(1.dp, palette.c1.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .clickable(enabled = !isLoading) { onSendPrompt(chip) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(chip, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                    }
                }
            }

            // Conversation Feed
            NeonGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                cornerRadius = 26.dp,
                borderWidth = 1.5.dp,
                glowWidth = 6.dp,
                phase = neonPhase
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 280.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (msg.isUser) palette.c1.copy(alpha = 0.28f)
                                        else GlassElevated
                                    )
                                    .border(
                                        1.dp,
                                        if (msg.isUser) palette.c1.copy(alpha = 0.55f)
                                        else Color.White.copy(alpha = 0.12f),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    color = TextPrimary
                                )
                                if (!msg.actionApplied.isNullOrBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(StatusConnectedGreen.copy(alpha = 0.16f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Bolt, null, tint = StatusConnectedGreen, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = msg.actionApplied,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = StatusConnectedGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isLoading) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                            ) {
                                CircularProgressIndicator(color = palette.c1, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                Text("ColorOS AI is thinking...", fontSize = 12.sp, color = TextTertiary)
                            }
                        }
                    }
                }
            }

            // Prompt Input Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask ColorOS AI to control anything...", fontSize = 13.sp, color = TextTertiary) },
                    singleLine = true,
                    shape = RoundedCornerShape(26.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.c1,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = GlassCard,
                        unfocusedContainerColor = GlassCard
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )

                NeonGlassCircleButton(
                    onClick = {
                        if (input.isNotBlank() && !isLoading) {
                            val prompt = input
                            input = ""
                            onSendPrompt(prompt)
                        }
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("ai_send_button"),
                    phase = neonPhase
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send to ColorOS AI",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
