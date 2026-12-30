package com.example

import com.example.ui.RemoteViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.configureAppCheck
import com.example.data.AppOverlay
import com.example.data.RemoteRepository
import com.example.data.RemoteTab
import com.example.data.TvCommand
import com.example.data.signOutUser
import com.example.ui.components.ExpandedConnectivityHubOverlay
import com.example.ui.components.FloatingBottomCapsule
import com.example.ui.components.LiquidGlassAmbientBackground
import com.example.ui.components.SingleLineTopHeader
import com.example.ui.screens.AddEditButtonDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ColorOsAiScreen
import com.example.ui.screens.HowToUseDialog
import com.example.ui.screens.IrHardwareWarningDialog
import com.example.ui.screens.KeypadOverlayDialog
import com.example.ui.screens.PhysicalRemoteScannerScreen
import com.example.ui.screens.RemoteTabScreen
import com.example.ui.screens.ScannedRemoteInteractiveScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TouchpadTabScreen
import com.example.ui.screens.VoiceAssistantDialog
import com.example.ui.theme.GoogleUniversalRemoteTheme
import com.example.ui.theme.NeonPalette
import com.example.ui.theme.TextPrimary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory Firebase App Check wiring BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Full-bleed edge-to-edge dark liquid-glass canvas
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            AppRoot()
        }
    }
}

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        GoogleUniversalRemoteTheme(neonPalette = NeonPalette()) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedRemoteShell(
                userId = uid,
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedRemoteShell(
    userId: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: RemoteViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                RemoteViewModel(
                    appContext = context.applicationContext,
                    userId = userId,
                    repository = RemoteRepository(context.applicationContext)
                )
            }
        }
    )

    val neonPalette by vm.neonPalette.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val activeOverlay by vm.activeOverlay.collectAsStateWithLifecycle()
    val connectedDevice by vm.connectedDevice.collectAsStateWithLifecycle()
    val selectedMode by vm.selectedMode.collectAsStateWithLifecycle()
    val isScanning by vm.isScanningNetwork.collectAsStateWithLifecycle()
    val availableTvs by vm.allAvailableTvs.collectAsStateWithLifecycle()
    val connectionError by vm.connectionError.collectAsStateWithLifecycle()
    val buttons by vm.customButtons.collectAsStateWithLifecycle()
    val preferences by vm.preferences.collectAsStateWithLifecycle()
    val isAirMouseActive by vm.isAirMouseActive.collectAsStateWithLifecycle()
    val cursorNormalized by vm.airCursorNormalized.collectAsStateWithLifecycle()
    val scannedRemotes by vm.scannedRemotes.collectAsStateWithLifecycle()
    val activeScannedRemote by vm.activeScannedRemote.collectAsStateWithLifecycle()
    val isScannerAnalyzing by vm.isScannerAnalyzing.collectAsStateWithLifecycle()
    val scannerError by vm.scannerError.collectAsStateWithLifecycle()
    val aiMessages by vm.aiMessages.collectAsStateWithLifecycle()
    val aiLoading by vm.aiLoading.collectAsStateWithLifecycle()
    val editingButton by vm.editingButton.collectAsStateWithLifecycle()
    val statusToast by vm.statusToast.collectAsStateWithLifecycle()

    LaunchedEffect(statusToast) {
        if (statusToast != null) {
            delay(2000L)
            vm.clearToast()
        }
    }

    GoogleUniversalRemoteTheme(neonPalette = neonPalette) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Main Home Shell (Strictly Single-Line Top Header + 2-Tab Body + Floating Bottom Capsule)
            LiquidGlassAmbientBackground {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    SingleLineTopHeader(
                        connectedDevice = connectedDevice,
                        isHubExpanded = activeOverlay == AppOverlay.CONNECTIVITY_HUB,
                        onScanClick = { vm.openOverlay(AppOverlay.SCANNER) },
                        onHowToUseClick = { vm.openOverlay(AppOverlay.HOW_TO_USE) },
                        onStatusPillClick = {
                            if (activeOverlay == AppOverlay.CONNECTIVITY_HUB) vm.closeOverlay()
                            else vm.openOverlay(AppOverlay.CONNECTIVITY_HUB)
                        },
                        onColorOsAiClick = { vm.openOverlay(AppOverlay.COLOROS_AI) },
                        onSettingsClick = { vm.openOverlay(AppOverlay.SETTINGS) }
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val forward = targetState == RemoteTab.TOUCHPAD
                                (slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { if (forward) it else -it } + fadeIn())
                                    .togetherWith(
                                        slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { if (forward) -it else it } + fadeOut()
                                    )
                            },
                            label = "remote_touchpad_switch"
                        ) { tab ->
                            when (tab) {
                                RemoteTab.REMOTE -> RemoteTabScreen(
                                    buttons = buttons,
                                    hapticsEnabled = preferences.hapticsEnabled,
                                    onSendCommand = vm::sendCommand,
                                    onAppShortcutClick = vm::sendAppShortcut,
                                    onVoiceClick = { vm.openOverlay(AppOverlay.VOICE) },
                                    onKeypadClick = { vm.openOverlay(AppOverlay.KEYPAD) },
                                    onAddButtonClick = { vm.openAddButtonModal(null) },
                                    onEditButtonClick = { vm.openAddButtonModal(it) },
                                    onDeleteButtonClick = vm::deleteCustomButton,
                                    onMoveButtonOrder = vm::moveButtonOrder
                                )

                                RemoteTab.TOUCHPAD -> TouchpadTabScreen(
                                    connectedDevice = connectedDevice,
                                    isAirMouseActive = isAirMouseActive,
                                    cursorNormalized = cursorNormalized,
                                    isUsingGyroscope = vm.isUsingGyroscope,
                                    hapticsEnabled = preferences.hapticsEnabled,
                                    onTouchMove = vm::onTouchpadMove,
                                    onToggleAirMouse = { vm.toggleAirMouse() },
                                    onOkClick = { vm.sendCommand(TvCommand.OK) },
                                    onVoiceClick = { vm.openOverlay(AppOverlay.VOICE) },
                                    onKeypadClick = { vm.openOverlay(AppOverlay.KEYPAD) },
                                    onRightClick = { vm.sendCommand(TvCommand.MOUSE_RIGHT) }
                                )
                            }
                        }
                    }
                }

                // Unified Floating 2-Tab Bottom Capsule ("Remote" | "Touchpad")
                FloatingBottomCapsule(
                    selectedTab = selectedTab,
                    onSelectTab = vm::selectTab,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                // Expanded Dynamic Island Connectivity Hub Overlay
                ExpandedConnectivityHubOverlay(
                    visible = activeOverlay == AppOverlay.CONNECTIVITY_HUB,
                    connectedDevice = connectedDevice,
                    selectedMode = selectedMode,
                    isScanning = isScanning,
                    devices = availableTvs,
                    connectionError = connectionError,
                    onSelectMode = vm::selectConnectionMode,
                    onConnect = vm::connectToDevice,
                    onDisconnect = vm::disconnectDevice,
                    onConnectManualIp = vm::connectManualIp,
                    onDeleteSaved = vm::deleteSavedDevice,
                    onRescan = vm::rescanDevices,
                    onDismiss = vm::closeOverlay
                )

                // Crisp status toast banner
                AnimatedVisibility(
                    visible = !statusToast.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 86.dp, start = 24.dp, end = 24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xE8161C2C))
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = statusToast.orEmpty(),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Full-Screen Secondary Destinations
            when (activeOverlay) {
                AppOverlay.SCANNER -> PhysicalRemoteScannerScreen(
                    scannedRemotes = scannedRemotes,
                    isAnalyzing = isScannerAnalyzing,
                    scannerError = scannerError,
                    hasIrBlaster = vm.hasIrBlaster,
                    irEngineEnabled = preferences.irEngineEnabled,
                    onToggleIrEngine = { on -> vm.updatePreferences { it.copy(irEngineEnabled = on) } },
                    onImageCaptured = vm::scanPhysicalRemoteBitmap,
                    onOpenSavedRemote = vm::openScannedRemote,
                    onDeleteRemote = vm::deleteScannedRemote,
                    onBack = vm::closeOverlay
                )

                AppOverlay.SCANNED_REMOTE_VIEW -> {
                    val active = activeScannedRemote
                    if (active != null) {
                        ScannedRemoteInteractiveScreen(
                            remote = active,
                            allRemotes = scannedRemotes,
                            hapticsEnabled = preferences.hapticsEnabled,
                            onPressKey = vm::sendCustomKey,
                            onSelectRemote = vm::openScannedRemote,
                            onDeleteRemote = vm::deleteScannedRemote,
                            onBack = { vm.openOverlay(AppOverlay.SCANNER) }
                        )
                    } else {
                        vm.closeOverlay()
                    }
                }

                AppOverlay.COLOROS_AI -> ColorOsAiScreen(
                    messages = aiMessages,
                    isLoading = aiLoading,
                    onSendPrompt = vm::sendColorOsAiPrompt,
                    onBack = vm::closeOverlay
                )

                AppOverlay.SETTINGS -> SettingsScreen(
                    userEmail = userEmail,
                    preferences = preferences,
                    hasIrBlaster = vm.hasIrBlaster,
                    scannedRemotesCount = scannedRemotes.size,
                    onUpdatePreferences = vm::updatePreferences,
                    onOpenColorOsAi = { vm.openOverlay(AppOverlay.COLOROS_AI) },
                    onSignOut = {
                        signOutUser(credentialManager, scope) {
                            vm.closeOverlay()
                        }
                    },
                    onBack = vm::closeOverlay
                )

                AppOverlay.KEYPAD -> KeypadOverlayDialog(
                    onSendText = vm::sendTextToTv,
                    onSendKey = vm::sendCommand,
                    onDismiss = vm::closeOverlay
                )

                AppOverlay.VOICE -> VoiceAssistantDialog(
                    onSpokenCommand = { spoken ->
                        vm.openOverlay(AppOverlay.COLOROS_AI)
                        vm.sendColorOsAiPrompt(spoken)
                    },
                    onDismiss = vm::closeOverlay
                )

                AppOverlay.HOW_TO_USE -> HowToUseDialog(onDismiss = vm::closeOverlay)

                AppOverlay.ADD_EDIT_BUTTON -> AddEditButtonDialog(
                    existing = editingButton,
                    onSave = vm::saveCustomButton,
                    onDismiss = vm::closeOverlay
                )

                AppOverlay.IR_WARNING -> IrHardwareWarningDialog(
                    onDismiss = vm::forceDisableIrEngine
                )

                else -> Unit
            }
        }
    }
}
