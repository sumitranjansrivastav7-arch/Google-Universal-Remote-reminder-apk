package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AirMouseSensorController
import com.example.core.TvConnectionEngine
import com.example.data.AiChatMessage
import com.example.data.AppOverlay
import com.example.data.ColorOsAiDecision
import com.example.data.ColorOsAiService
import com.example.data.ConnectionMode
import com.example.data.CustomButton
import com.example.data.DefaultBrandButtons
import com.example.data.DeviceCategory
import com.example.data.DiscoveredTv
import com.example.data.RemoteRepository
import com.example.data.RemoteTab
import com.example.data.SavedDevice
import com.example.data.ScannedButtonSpec
import com.example.data.ScannedRemote
import com.example.data.TvCommand
import com.example.data.UserPreferences
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.NeonPalette
import com.example.ui.theme.parseHexColorSafe
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class RemoteViewModel(
    appContext: Context,
    private val userId: String,
    private val repository: RemoteRepository
) : ViewModel() {

    private val connectionEngine = TvConnectionEngine(appContext, viewModelScope)
    private val aiService = ColorOsAiService()

    private val _selectedTab = MutableStateFlow(RemoteTab.REMOTE)
    val selectedTab: StateFlow<RemoteTab> = _selectedTab.asStateFlow()

    private val _activeOverlay = MutableStateFlow(AppOverlay.NONE)
    val activeOverlay: StateFlow<AppOverlay> = _activeOverlay.asStateFlow()

    private val _selectedMode = MutableStateFlow(ConnectionMode.WIFI)
    val selectedMode: StateFlow<ConnectionMode> = _selectedMode.asStateFlow()

    private val _editingButton = MutableStateFlow<CustomButton?>(null)
    val editingButton: StateFlow<CustomButton?> = _editingButton.asStateFlow()

    private val _activeScannedRemote = MutableStateFlow<ScannedRemote?>(null)
    val activeScannedRemote: StateFlow<ScannedRemote?> = _activeScannedRemote.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    private val _isAirMouseActive = MutableStateFlow(false)
    val isAirMouseActive: StateFlow<Boolean> = _isAirMouseActive.asStateFlow()

    private val _airCursorNormalized = MutableStateFlow(Pair(0.5f, 0.5f))
    val airCursorNormalized: StateFlow<Pair<Float, Float>> = _airCursorNormalized.asStateFlow()

    private val _isScannerAnalyzing = MutableStateFlow(false)
    val isScannerAnalyzing: StateFlow<Boolean> = _isScannerAnalyzing.asStateFlow()

    private val _scannerError = MutableStateFlow<String?>(null)
    val scannerError: StateFlow<String?> = _scannerError.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "welcome",
                isUser = false,
                text = "Hi, I'm ColorOS AI. Ask me to control your TV, switch themes & neon colors, add custom shortcut buttons, toggle 3D Air Mouse, or open any tool."
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _dataError = MutableStateFlow<String?>(null)
    val dataError: StateFlow<String?> = _dataError.asStateFlow()

    // Connectivity hub state from real engine
    val connectedDevice: StateFlow<DiscoveredTv?> = connectionEngine.connectedDevice
    val isScanningNetwork: StateFlow<Boolean> = connectionEngine.isScanning
    val connectionError: StateFlow<String?> = connectionEngine.connectionError
    val discoveredDevices: StateFlow<List<DiscoveredTv>> = connectionEngine.discoveredDevices
    val hasIrBlaster: Boolean = connectionEngine.hasIrBlaster()

    private val airMouseController = AirMouseSensorController(appContext) { dx, dy ->
        val (curX, curY) = _airCursorNormalized.value
        val nextX = (curX + dx / 600f).coerceIn(0.05f, 0.95f)
        val nextY = (curY + dy / 800f).coerceIn(0.05f, 0.95f)
        _airCursorNormalized.value = Pair(nextX, nextY)
        connectionEngine.sendMouseDelta(dx, dy, isAirMouse = true)
    }

    val isAirMouseSensorAvailable: Boolean = airMouseController.isSensorAvailable()
    val isUsingGyroscope: Boolean = airMouseController.isUsingGyroscope()

    // Firestore-observed collections with safe CancellationException unwrapping
    val savedDevices: StateFlow<List<SavedDevice>> = repository.observeSavedDevices()
        .catch { err ->
            handleStreamError(err, "saved devices")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customButtons: StateFlow<List<CustomButton>> = repository.observeCustomButtons()
        .map { list -> if (list.isEmpty()) DefaultBrandButtons.primarySeeds() else list }
        .catch { err ->
            handleStreamError(err, "custom buttons")
            emit(DefaultBrandButtons.primarySeeds())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DefaultBrandButtons.primarySeeds())

    val scannedRemotes: StateFlow<List<ScannedRemote>> = repository.observeScannedRemotes()
        .catch { err ->
            handleStreamError(err, "scanned remotes")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val preferences: StateFlow<UserPreferences> = repository.observePreferences()
        .map { prefs -> prefs ?: UserPreferences.default(userId) }
        .catch { err ->
            handleStreamError(err, "preferences")
            emit(UserPreferences.default(userId))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserPreferences.default(userId))

    val neonPalette: StateFlow<NeonPalette> = preferences
        .map { p ->
            NeonPalette(
                themeName = p.themeName,
                c1 = parseHexColorSafe(p.color1Hex, GoogleBlue),
                c2 = parseHexColorSafe(p.color2Hex, GoogleRed),
                c3 = parseHexColorSafe(p.color3Hex, GoogleYellow),
                c4 = parseHexColorSafe(p.color4Hex, GoogleGreen),
                glowIntensity = p.glowIntensity.toFloat(),
                showExtraAura = p.showExtraGlowAura
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), NeonPalette())

    val allAvailableTvs: StateFlow<List<DiscoveredTv>> =
        combine(discoveredDevices, savedDevices) { live, saved ->
            val savedMapped = saved.map { s ->
                DiscoveredTv(
                    id = s.id,
                    name = s.name,
                    host = s.host,
                    port = s.port.toInt(),
                    mode = s.modeEnum,
                    deviceType = s.deviceType,
                    isSaved = true,
                    macAddress = s.macAddress
                )
            }
            val merged = mutableListOf<DiscoveredTv>()
            merged.addAll(live)
            savedMapped.forEach { s ->
                if (merged.none { it.host == s.host && it.port == s.port && it.mode == s.mode }) {
                    merged.add(s)
                }
            }
            merged
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.seedDefaultButtonsIfEmpty()
        }
        viewModelScope.launch {
            preferences.collect { p ->
                airMouseController.sensitivity = p.airMouseSensitivity.toFloat()
            }
        }
    }

    private suspend fun handleStreamError(error: Throwable, label: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        _dataError.value = "Sync issue with $label: ${(fsError ?: error).localizedMessage}"
    }

    fun selectTab(tab: RemoteTab) {
        _selectedTab.value = tab
        if (tab != RemoteTab.TOUCHPAD && _isAirMouseActive.value) {
            toggleAirMouse(false)
        }
    }

    fun openOverlay(overlay: AppOverlay) {
        if (overlay == AppOverlay.CONNECTIVITY_HUB) {
            connectionEngine.startScan(_selectedMode.value)
        }
        _activeOverlay.value = overlay
    }

    fun closeOverlay() {
        _activeOverlay.value = AppOverlay.NONE
        _editingButton.value = null
    }

    fun selectConnectionMode(mode: ConnectionMode) {
        _selectedMode.value = mode
        connectionEngine.startScan(mode)
    }

    fun rescanDevices() {
        connectionEngine.startScan(_selectedMode.value)
        showToast("Scanning via ${_selectedMode.value.displayName}...")
    }

    fun connectToDevice(device: DiscoveredTv) {
        viewModelScope.launch {
            showToast("Connecting to ${device.name}...")
            val result = connectionEngine.connect(device)
            result.onSuccess {
                repository.saveDevice(device)
                showToast("Connected • ${device.name}")
                if (_activeOverlay.value == AppOverlay.CONNECTIVITY_HUB) {
                    _activeOverlay.value = AppOverlay.NONE
                }
            }.onFailure { e ->
                showToast(e.localizedMessage ?: "Connection failed")
            }
        }
    }

    fun connectManualIp(name: String, host: String, portText: String) {
        val port = portText.toIntOrNull()?.coerceIn(1, 65535) ?: ConnectionMode.MANUAL_IP.defaultPort
        val cleanHost = host.trim()
        if (cleanHost.isEmpty()) {
            showToast("Enter a valid TV IP address")
            return
        }
        val tv = DiscoveredTv(
            id = "manual_${cleanHost.replace(".", "_")}_$port",
            name = name.trim().ifBlank { "Manual TV ($cleanHost)" },
            host = cleanHost,
            port = port,
            mode = ConnectionMode.MANUAL_IP,
            deviceType = "Manual IP TV",
            isSaved = true
        )
        viewModelScope.launch {
            // Auto-save manual IP immediately per user spec
            repository.saveDevice(tv)
            connectToDevice(tv)
        }
    }

    fun deleteSavedDevice(deviceId: String) {
        viewModelScope.launch {
            repository.deleteSavedDevice(deviceId)
        }
    }

    fun disconnectDevice() {
        connectionEngine.disconnect()
        showToast("Disconnected")
    }

    fun sendCommand(command: TvCommand) {
        val result = connectionEngine.sendCommand(command, preferences.value.irEngineEnabled)
        if (result == "IR_UNSUPPORTED") {
            _activeOverlay.value = AppOverlay.IR_WARNING
        } else {
            showToast(result)
        }
    }

    fun sendCustomKey(label: String, keyCode: String) {
        val result = connectionEngine.sendCustomKey(label, keyCode, preferences.value.irEngineEnabled)
        if (result == "IR_UNSUPPORTED") {
            _activeOverlay.value = AppOverlay.IR_WARNING
        } else {
            showToast(result)
        }
    }

    fun sendAppShortcut(button: CustomButton) {
        val result = connectionEngine.sendCustomKey(
            button.label,
            "LAUNCH:${button.actionPayload.ifBlank { button.brandKey }}",
            preferences.value.irEngineEnabled
        )
        if (result == "IR_UNSUPPORTED") {
            _activeOverlay.value = AppOverlay.IR_WARNING
        } else {
            showToast("Launching ${button.label}")
        }
    }

    fun sendTextToTv(text: String) {
        if (text.isBlank()) return
        connectionEngine.sendText(text)
        showToast("Sent text: $text")
    }

    fun onTouchpadMove(dx: Float, dy: Float) {
        val sens = preferences.value.airMouseSensitivity.toFloat()
        val (cx, cy) = _airCursorNormalized.value
        _airCursorNormalized.value = Pair(
            (cx + dx * sens / 700f).coerceIn(0.05f, 0.95f),
            (cy + dy * sens / 700f).coerceIn(0.05f, 0.95f)
        )
        connectionEngine.sendMouseDelta(dx * sens, dy * sens, isAirMouse = false)
    }

    fun toggleAirMouse(forceState: Boolean? = null) {
        val target = forceState ?: !_isAirMouseActive.value
        _isAirMouseActive.value = target
        if (target) {
            if (!isAirMouseSensorAvailable) {
                showToast("No gyroscope/accelerometer detected — using touch mode")
                _isAirMouseActive.value = false
                return
            }
            airMouseController.start()
            val sensorName = if (isUsingGyroscope) "Gyroscope" else "Accelerometer"
            showToast("3D Air Mouse Active ($sensorName + Kalman)")
        } else {
            airMouseController.stop()
            showToast("3D Air Mouse Off")
        }
    }

    fun openAddButtonModal(existing: CustomButton? = null) {
        _editingButton.value = existing
        _activeOverlay.value = AppOverlay.ADD_EDIT_BUTTON
    }

    fun saveCustomButton(
        existingId: String,
        label: String,
        brandKey: String,
        payload: String,
        accentHex: String,
        pinnedPrimary: Boolean
    ) {
        val sortOrder = if (existingId.isBlank()) customButtons.value.size.toLong()
        else customButtons.value.firstOrNull { it.id == existingId }?.sortOrder ?: 0L

        viewModelScope.launch {
            val res = repository.upsertCustomButton(
                CustomButton(
                    id = existingId,
                    userId = userId,
                    label = label,
                    brandKey = brandKey,
                    actionPayload = payload,
                    accentColorHex = accentHex,
                    sortOrder = sortOrder,
                    pinnedPrimary = pinnedPrimary
                )
            )
            res.onSuccess {
                showToast("Saved $label")
                _editingButton.value = null
                _activeOverlay.value = AppOverlay.NONE
            }.onFailure {
                showToast("Could not save button: ${it.localizedMessage}")
            }
        }
    }

    fun deleteCustomButton(buttonId: String) {
        if (buttonId.startsWith("seed_")) {
            // Still delete if stored in Firestore
        }
        viewModelScope.launch {
            repository.deleteCustomButton(buttonId)
            showToast("Button removed")
            _editingButton.value = null
            _activeOverlay.value = AppOverlay.NONE
        }
    }

    fun moveButtonOrder(button: CustomButton, delta: Int) {
        val list = customButtons.value.toMutableList()
        val idx = list.indexOfFirst { it.id == button.id }
        val target = (idx + delta).coerceIn(0, list.lastIndex)
        if (idx == -1 || idx == target) return
        val item = list.removeAt(idx)
        list.add(target, item)
        viewModelScope.launch {
            list.forEachIndexed { index, btn ->
                repository.upsertCustomButton(btn.copy(sortOrder = index.toLong()))
            }
        }
    }

    fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        val updated = transform(preferences.value).copy(userId = userId)
        if (updated.irEngineEnabled && !hasIrBlaster && !preferences.value.irEngineEnabled) {
            // Show clean hardware compatibility warning dialog immediately
            _activeOverlay.value = AppOverlay.IR_WARNING
            return
        }
        viewModelScope.launch {
            repository.savePreferences(updated).onFailure {
                showToast("Could not save preference: ${it.localizedMessage}")
            }
        }
    }

    fun forceDisableIrEngine() {
        viewModelScope.launch {
            repository.savePreferences(preferences.value.copy(userId = userId, irEngineEnabled = false))
        }
        if (_activeOverlay.value == AppOverlay.IR_WARNING) {
            _activeOverlay.value = AppOverlay.NONE
        }
    }

    fun scanPhysicalRemoteBitmap(bitmap: Bitmap) {
        if (_isScannerAnalyzing.value) return
        _isScannerAnalyzing.value = true
        _scannerError.value = null
        viewModelScope.launch {
            val result = aiService.scanPhysicalRemote(bitmap)
            result.onSuccess { scanned ->
                val toSave = ScannedRemote(
                    userId = userId,
                    name = scanned.name,
                    deviceCategory = scanned.deviceCategory.name,
                    brand = scanned.brand,
                    buttons = scanned.buttons.map { it.encode() },
                    irEnabled = hasIrBlaster
                )
                val savedRes = repository.saveScannedRemote(toSave)
                val finalRemote = savedRes.getOrElse { toSave.copy(id = UUID.randomUUID().toString()) }
                _activeScannedRemote.value = finalRemote
                _activeOverlay.value = AppOverlay.SCANNED_REMOTE_VIEW
                showToast("Generated ${finalRemote.name}")
            }.onFailure { err ->
                _scannerError.value = err.localizedMessage ?: "Failed to analyze remote image. Please try again."
            }
            _isScannerAnalyzing.value = false
        }
    }

    fun openScannedRemote(remote: ScannedRemote) {
        _activeScannedRemote.value = remote
        _activeOverlay.value = AppOverlay.SCANNED_REMOTE_VIEW
    }

    fun deleteScannedRemote(remoteId: String) {
        viewModelScope.launch {
            repository.deleteScannedRemote(remoteId)
            if (_activeScannedRemote.value?.id == remoteId) {
                _activeScannedRemote.value = null
                _activeOverlay.value = AppOverlay.SCANNER
            }
            showToast("Scanned remote deleted")
        }
    }

    fun sendColorOsAiPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _aiLoading.value) return

        val userMsg = AiChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = clean)
        _aiMessages.value = _aiMessages.value + userMsg
        _aiLoading.value = true

        val p = preferences.value
        val summary = "Theme='${p.themeName}' (${p.color1Hex},${p.color2Hex},${p.color3Hex},${p.color4Hex}), " +
            "Glow=${p.glowIntensity}, Connected=${connectedDevice.value?.name ?: "None"}, " +
            "Mode=${_selectedMode.value.name}, AirMouse=${_isAirMouseActive.value}, " +
            "Haptics=${p.hapticsEnabled}, HasIR=$hasIrBlaster, Tab=${_selectedTab.value.name}"

        viewModelScope.launch {
            val result = aiService.executeControlPrompt(clean, summary)
            result.onSuccess { decision ->
                val applied = applyAiDecision(decision)
                _aiMessages.value = _aiMessages.value + AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = decision.reply,
                    actionApplied = applied.takeIf { it.isNotEmpty() }?.joinToString(" • ")
                )
            }.onFailure { err ->
                _aiMessages.value = _aiMessages.value + AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = "Error: ${err.localizedMessage ?: "Unable to reach ColorOS AI right now."}"
                )
            }
            _aiLoading.value = false
        }
    }

    private suspend fun applyAiDecision(d: ColorOsAiDecision): List<String> {
        val actions = mutableListOf<String>()

        d.command?.let { cmdRaw ->
            val cmd = TvCommand.entries.firstOrNull { it.name.equals(cmdRaw, ignoreCase = true) }
            if (cmd != null) {
                sendCommand(cmd)
                actions.add("Sent ${cmd.label}")
            }
        }

        if (d.resetThemeToGoogle == true) {
            repository.savePreferences(
                preferences.value.copy(
                    userId = userId,
                    themeName = "Google Neon",
                    color1Hex = "#4285F4",
                    color2Hex = "#EA4335",
                    color3Hex = "#FBBC05",
                    color4Hex = "#34A853",
                    glowIntensity = 1.0,
                    showExtraGlowAura = true
                )
            )
            actions.add("Restored Google 4-color theme")
        } else if (d.themeName != null || d.color1Hex != null || d.glowIntensity != null || d.showExtraGlowAura != null || d.hapticsEnabled != null || d.airMouseSensitivity != null) {
            val cur = preferences.value
            val updated = cur.copy(
                userId = userId,
                themeName = d.themeName ?: cur.themeName,
                color1Hex = d.color1Hex ?: cur.color1Hex,
                color2Hex = d.color2Hex ?: cur.color2Hex,
                color3Hex = d.color3Hex ?: cur.color3Hex,
                color4Hex = d.color4Hex ?: cur.color4Hex,
                glowIntensity = (d.glowIntensity ?: cur.glowIntensity).coerceIn(0.2, 2.0),
                showExtraGlowAura = d.showExtraGlowAura ?: cur.showExtraGlowAura,
                hapticsEnabled = d.hapticsEnabled ?: cur.hapticsEnabled,
                airMouseSensitivity = (d.airMouseSensitivity ?: cur.airMouseSensitivity).coerceIn(0.5, 3.0)
            )
            repository.savePreferences(updated)
            actions.add("Updated UI theme & preferences")
        }

        d.irEngineEnabled?.let { wantIr ->
            if (wantIr && !hasIrBlaster) {
                _activeOverlay.value = AppOverlay.IR_WARNING
                actions.add("Blocked IR (no blaster)")
            } else {
                repository.savePreferences(preferences.value.copy(userId = userId, irEngineEnabled = wantIr))
                actions.add("IR Engine ${if (wantIr) "ON" else "OFF"}")
            }
        }

        d.airMouseEnabled?.let { on ->
            if (on) _selectedTab.value = RemoteTab.TOUCHPAD
            toggleAirMouse(on)
            actions.add("3D Air Mouse ${if (on) "ON" else "OFF"}")
        }

        d.switchConnectionMode?.let { m ->
            val mode = ConnectionMode.entries.firstOrNull { it.name.equals(m, ignoreCase = true) }
            if (mode != null) {
                selectConnectionMode(mode)
                actions.add("Mode: ${mode.displayName}")
            }
        }

        if (!d.addButtonLabel.isNullOrBlank()) {
            val btn = CustomButton(
                userId = userId,
                label = d.addButtonLabel.take(40),
                brandKey = d.addButtonBrandKey ?: "custom_star",
                actionPayload = d.addButtonPayload ?: d.addButtonLabel,
                accentColorHex = d.addButtonAccentHex ?: "#4285F4",
                sortOrder = customButtons.value.size.toLong(),
                pinnedPrimary = d.addButtonPinned ?: false
            )
            repository.upsertCustomButton(btn)
            actions.add("Added '${btn.label}'")
        }

        d.openScreen?.let { s ->
            when (s.uppercase()) {
                "TOUCHPAD" -> {
                    _selectedTab.value = RemoteTab.TOUCHPAD
                    _activeOverlay.value = AppOverlay.NONE
                    actions.add("Opened Touchpad")
                }
                "REMOTE" -> {
                    _selectedTab.value = RemoteTab.REMOTE
                    _activeOverlay.value = AppOverlay.NONE
                    actions.add("Opened Remote")
                }
                "SCANNER" -> _activeOverlay.value = AppOverlay.SCANNER
                "SETTINGS" -> _activeOverlay.value = AppOverlay.SETTINGS
                "HOW_TO_USE" -> _activeOverlay.value = AppOverlay.HOW_TO_USE
                "KEYPAD" -> _activeOverlay.value = AppOverlay.KEYPAD
                "VOICE" -> _activeOverlay.value = AppOverlay.VOICE
                "CONNECTIVITY_HUB" -> openOverlay(AppOverlay.CONNECTIVITY_HUB)
            }
        }
        return actions
    }

    fun showToast(message: String) {
        _statusToast.value = message
    }

    fun clearToast() {
        _statusToast.value = null
    }

    override fun onCleared() {
        super.onCleared()
        airMouseController.stop()
        connectionEngine.release()
    }
}
