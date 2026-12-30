package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.OfficialGoogleGLogo
import com.example.ui.components.RotatingSweepShader
import com.example.ui.components.StaticGRemoteSquircleIcon
import com.example.ui.components.rememberNeonPhase
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private val PitchBlackOled = Color(0xFF000000)
private val LoginCardBg = Color(0xD9141820)
private val LoginCardBorder = Color(0x14FFFFFF)
private val PillSurfaceDark = Color(0xFF090B10)
private val GoogleBtnSurface = Color(0xFF10131A)
private val CyanButtonBg = Color(0xFF1CE8F5)
private val CyanButtonText = Color(0xFF050A0E)
private val EmailFieldBg = Color(0xFF161A22)
private val EmailFieldBorder = Color(0x28FFFFFF)

/**
 * Silky 6s flowing 4-color Google neon border + feathered soft halo drawn STRICTLY BEHIND
 * the pill/button surface. The pill, text, and icons stay 100% motionless and unblurred.
 */
private fun Modifier.flowingNeonPillBorder(
    cornerRadius: Dp,
    phase: Float,
    borderWidth: Dp = 1.4.dp,
    glowSpread: Dp = 7.dp
): Modifier = this.drawWithCache {
    val cr = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
    val bw = borderWidth.toPx()
    val sp = glowSpread.toPx()
    val cachedShader = RotatingSweepShader(
        colors = listOf(
            Color(0xFF4285F4), // Blue
            Color(0xFFEA4335), // Red
            Color(0xFFFBBC05), // Yellow
            Color(0xFF34A853), // Green
            Color(0xFF4285F4)
        ),
        cx = size.width / 2f,
        cy = size.height / 2f
    )
    val haloLayers = listOf(
        Triple(sp * 1.15f, 0.11f, sp * 1.05f),
        Triple(sp * 0.72f, 0.19f, sp * 0.72f),
        Triple(sp * 0.36f, 0.30f, sp * 0.44f),
        Triple(sp * 0.14f, 0.46f, sp * 0.24f)
    )

    onDrawBehind {
        val sweepBrush = cachedShader.brushAt(phase)
        for ((expand, alpha, stroke) in haloLayers) {
            drawRoundRect(
                brush = sweepBrush,
                topLeft = Offset(-expand, -expand),
                size = Size(size.width + expand * 2f, size.height + expand * 2f),
                cornerRadius = CornerRadius(cr + expand, cr + expand),
                alpha = alpha,
                style = Stroke(width = stroke)
            )
        }
        drawRoundRect(
            brush = sweepBrush,
            topLeft = Offset(bw / 2f, bw / 2f),
            size = Size((size.width - bw).coerceAtLeast(0f), (size.height - bw).coerceAtLeast(0f)),
            cornerRadius = CornerRadius(cr, cr),
            style = Stroke(width = bw)
        )
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showLoginStep by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Single shared GPU-accelerated 6s linear infinite phase driving ONLY behind-element glow layers
    val neonPhase = rememberNeonPhase(durationMillis = 6000)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {}
        )
        delay(1500L)
        showLoginStep = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlackOled)
    ) {
        Crossfade(
            targetState = showLoginStep,
            animationSpec = tween(250),
            label = "splash_to_login_crossfade"
        ) { isLogin ->
            if (!isLogin) {
                SplashStep(neonPhase = neonPhase)
            } else {
                LoginStep(
                    email = email,
                    onEmailChange = {
                        email = it
                        if (errorMessage != null) errorMessage = null
                    },
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    neonPhase = neonPhase,
                    onContinueWithEmail = {
                        val trimmed = email.trim()
                        if (trimmed.isEmpty() || !trimmed.contains("@")) {
                            errorMessage = "Enter a valid email address, or tap Sign in with Google below."
                        } else if (!isLoading) {
                            errorMessage = "Use Google Sign-In to authenticate your account securely."
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        }
                    },
                    onSignInWithGoogle = {
                        if (!isLoading) {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        }
                    }
                )
            }
        }
    }
}

/**
 * Step 1 — Pure #000000 Splash Screen (~1.5s on launch).
 * Icon outline, 'G', title, and pill are 100% motionless; only the 4-color neon wave
 * flows silky-smooth behind the edges.
 */
@Composable
private fun SplashStep(neonPhase: Float) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlackOled)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
        ) {
            StaticGRemoteSquircleIcon(
                size = 128.dp,
                glowPhase = null
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Google Universal Remote",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(14.dp))

            FlowingPoweredByCapsule(neonPhase = (neonPhase + 110f) % 360f)
        }

        // Matching bottom "Version ∞" capsule anchored cleanly at bottom center
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            FlowingVersionBadge(neonPhase = (neonPhase + 210f) % 360f)
        }
    }
}

/**
 * Step 2 — Zero-shake Login Screen.
 * Foreground text, icons, card, and buttons remain 100% stationary and razor-sharp;
 * only isolated behind-the-element 4-color neon glow layers flow smoothly over 6s.
 */
@Composable
private fun LoginStep(
    email: String,
    onEmailChange: (String) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    neonPhase: Float,
    onContinueWithEmail: () -> Unit,
    onSignInWithGoogle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlackOled)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .padding(horizontal = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            // Top Branding & Login Form Cluster
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                StaticGRemoteSquircleIcon(
                    size = 96.dp,
                    glowPhase = null
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Welcome to",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    lineHeight = 26.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Google Universal Remote",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(12.dp))

                FlowingPoweredByCapsule(neonPhase = (neonPhase + 110f) % 360f)

                Spacer(modifier = Modifier.height(26.dp))

                // Dark frosted glass card (100% stationary, subtle 1dp border)
                val cardShape = RoundedCornerShape(22.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(LoginCardBg, cardShape)
                        .border(1.dp, LoginCardBorder, cardShape)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        placeholder = {
                            Text(
                                text = "Email Address",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 14.5.sp,
                                color = TextSecondary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.PersonOutline,
                                contentDescription = "Email Address",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanButtonBg.copy(alpha = 0.72f),
                            unfocusedBorderColor = EmailFieldBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = EmailFieldBg,
                            unfocusedContainerColor = EmailFieldBg,
                            cursorColor = CyanButtonBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input")
                    )

                    // Bright Cyan-Blue "Continue with Email" pill button
                    val cyanShape = RoundedCornerShape(27.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(cyanShape)
                            .background(CyanButtonBg, cyanShape)
                            .clickable(
                                enabled = !isLoading,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.Black.copy(alpha = 0.2f)),
                                onClick = onContinueWithEmail
                            )
                            .testTag("continue_email_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Continue with Email",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = CyanButtonText,
                            maxLines = 1
                        )
                    }

                    // Subtle "or" divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = Color(0x1EFFFFFF)
                        )
                        Text(
                            text = "or",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.5.sp,
                            color = TextTertiary
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = Color(0x1EFFFFFF)
                        )
                    }

                    // "Sign in with Google" pill with smooth behind-element 4-color neon flow
                    val googleShape = RoundedCornerShape(27.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .flowingNeonPillBorder(
                                cornerRadius = 27.dp,
                                phase = (neonPhase + 45f) % 360f,
                                borderWidth = 1.6.dp,
                                glowSpread = 7.dp
                            )
                            .clip(googleShape)
                            .background(GoogleBtnSurface, googleShape)
                            .clickable(
                                enabled = !isLoading,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White.copy(alpha = 0.16f)),
                                onClick = onSignInWithGoogle
                            )
                            .testTag("google_sign_in_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.2.dp
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OfficialGoogleGLogo(size = 20.dp)
                                Text(
                                    text = "Sign in with Google",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = StatusDisconnectedRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Single Bottom Footer Badge — ONLY place where "Version ∞" appears
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = 20.dp, bottom = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                FlowingVersionBadge(neonPhase = (neonPhase + 210f) % 360f)
            }
        }
    }
}

/**
 * Powered-By capsule reading ONLY "Powered by Dhakad UI & ColorOS AI"
 * — 100% motionless text and pill with silky 6s flowing 4-color neon glow strictly behind.
 */
@Composable
private fun FlowingPoweredByCapsule(neonPhase: Float) {
    val pillShape = RoundedCornerShape(17.dp)
    Box(
        modifier = Modifier
            .height(34.dp)
            .flowingNeonPillBorder(
                cornerRadius = 17.dp,
                phase = neonPhase,
                borderWidth = 1.35.dp,
                glowSpread = 6.dp
            )
            .clip(pillShape)
            .background(PillSurfaceDark, pillShape)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Powered by Dhakad UI & ColorOS AI",
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = Color.White,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Matching bottom footer pill reading "Version ∞"
 * — 100% motionless pill and text with gentle flowing 4-color neon glow strictly behind
 *   and a subtle luminous 4-color shimmer across the text itself.
 */
@Composable
private fun FlowingVersionBadge(neonPhase: Float) {
    val rad = Math.toRadians(neonPhase.toDouble())
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF8AB4F8), // Soft luminous Google Blue
            Color(0xFFFFFFFF),
            Color(0xFFF28B82), // Soft luminous Google Red
            Color(0xFFFDD663), // Soft luminous Google Yellow
            Color(0xFF81C995), // Soft luminous Google Green
            Color(0xFF8AB4F8)
        ),
        start = Offset((cos(rad) * 48f).toFloat(), 0f),
        end = Offset((130f + sin(rad) * 48f).toFloat(), 24f)
    )
    val pillShape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .height(32.dp)
            .flowingNeonPillBorder(
                cornerRadius = 16.dp,
                phase = neonPhase,
                borderWidth = 1.3.dp,
                glowSpread = 6.dp
            )
            .clip(pillShape)
            .background(PillSurfaceDark, pillShape)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            brush = shimmerBrush,
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append("Version ∞")
                    }
                },
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
