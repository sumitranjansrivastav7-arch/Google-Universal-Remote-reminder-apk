package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ConnectionMode(val displayName: String, val shortLabel: String, val defaultPort: Int) {
    WIFI("Wi-Fi", "Wi-Fi", 6466),
    WIFI_DIRECT("Wi-Fi Direct", "P2P", 5555),
    HOTSPOT("Mobile Hotspot", "Hotspot", 6466),
    MANUAL_IP("Manual IP", "Manual", 6466),
    BLUETOOTH_HID("Bluetooth HID", "BT HID", 0);

    companion object {
        fun fromRaw(raw: String?): ConnectionMode =
            entries.firstOrNull { it.name == raw } ?: WIFI
    }
}

enum class DeviceCategory(val displayName: String) {
    TV("Smart TV"),
    AC("Air Conditioner"),
    SET_TOP_BOX("Set-Top Box"),
    SOUND_BAR("Soundbar"),
    PROJECTOR("Projector"),
    OTHER("Appliance");

    companion object {
        fun fromRaw(raw: String?): DeviceCategory =
            entries.firstOrNull { it.name == raw } ?: TV
    }
}

enum class RemoteTab {
    REMOTE,
    TOUCHPAD
}

enum class AppOverlay {
    NONE,
    CONNECTIVITY_HUB,
    SCANNER,
    SCANNED_REMOTE_VIEW,
    HOW_TO_USE,
    COLOROS_AI,
    SETTINGS,
    KEYPAD,
    VOICE,
    ADD_EDIT_BUTTON,
    IR_WARNING
}

enum class TvCommand(val label: String, val keyCode: String) {
    POWER("Power", "KEYCODE_POWER"),
    UP("Up", "KEYCODE_DPAD_UP"),
    DOWN("Down", "KEYCODE_DPAD_DOWN"),
    LEFT("Left", "KEYCODE_DPAD_LEFT"),
    RIGHT("Right", "KEYCODE_DPAD_RIGHT"),
    OK("OK", "KEYCODE_DPAD_CENTER"),
    BACK("Back", "KEYCODE_BACK"),
    HOME("Home", "KEYCODE_HOME"),
    VOL_UP("Vol +", "KEYCODE_VOLUME_UP"),
    VOL_DOWN("Vol -", "KEYCODE_VOLUME_DOWN"),
    MUTE("Mute", "KEYCODE_VOLUME_MUTE"),
    CH_UP("CH +", "KEYCODE_CHANNEL_UP"),
    CH_DOWN("CH -", "KEYCODE_CHANNEL_DOWN"),
    MENU("Menu", "KEYCODE_MENU"),
    SOURCE("Input", "KEYCODE_TV_INPUT"),
    PLAY_PAUSE("Play/Pause", "KEYCODE_MEDIA_PLAY_PAUSE"),
    VOICE("Voice", "KEYCODE_VOICE_ASSIST"),
    MOUSE_LEFT("Click", "MOUSE_LEFT"),
    MOUSE_RIGHT("Right Click", "MOUSE_RIGHT")
}

@Keep
@IgnoreExtraProperties
data class SavedDevice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val host: String = "",
    val port: Long = 6466L,
    val connectionMode: String = ConnectionMode.WIFI.name,
    val deviceType: String = "Google TV",
    val macAddress: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: ConnectionMode get() = ConnectionMode.fromRaw(connectionMode)
}

@Keep
@IgnoreExtraProperties
data class CustomButton(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val brandKey: String = "custom_star",
    val actionPayload: String = "",
    val accentColorHex: String = "#4285F4",
    val sortOrder: Long = 0L,
    val pinnedPrimary: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScannedRemote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val deviceCategory: String = DeviceCategory.TV.name,
    val brand: String = "",
    val buttons: List<String> = emptyList(),
    val irEnabled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: DeviceCategory get() = DeviceCategory.fromRaw(deviceCategory)

    fun parsedButtons(): List<ScannedButtonSpec> =
        buttons.mapNotNull { ScannedButtonSpec.decode(it) }
}

data class ScannedButtonSpec(
    val label: String,
    val category: String,
    val code: String
) {
    fun encode(): String = "${label.replace("::", " ")}::${category.replace("::", " ")}::${code.replace("::", " ")}"

    companion object {
        fun decode(raw: String): ScannedButtonSpec? {
            val parts = raw.split("::")
            if (parts.isEmpty() || parts[0].isBlank()) return null
            return ScannedButtonSpec(
                label = parts[0].trim().take(24),
                category = parts.getOrNull(1)?.trim()?.uppercase() ?: "ACTION",
                code = parts.getOrNull(2)?.trim() ?: "KEY_${parts[0].trim().uppercase().replace(" ", "_")}"
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val themeName: String = "Google Neon",
    val color1Hex: String = "#4285F4",
    val color2Hex: String = "#EA4335",
    val color3Hex: String = "#FBBC05",
    val color4Hex: String = "#34A853",
    val glowIntensity: Double = 1.0,
    val hapticsEnabled: Boolean = true,
    val irEngineEnabled: Boolean = false,
    val airMouseSensitivity: Double = 1.25,
    val showExtraGlowAura: Boolean = true,
    val compactHeaderMode: Boolean = false,
    val preferredConnectionMode: String = ConnectionMode.WIFI.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: ConnectionMode get() = ConnectionMode.fromRaw(preferredConnectionMode)

    companion object {
        fun default(userId: String = "") = UserPreferences(
            id = "main",
            userId = userId,
            themeName = "Google Neon",
            color1Hex = "#4285F4",
            color2Hex = "#EA4335",
            color3Hex = "#FBBC05",
            color4Hex = "#34A853",
            glowIntensity = 1.0,
            hapticsEnabled = true,
            irEngineEnabled = false,
            airMouseSensitivity = 1.25,
            showExtraGlowAura = true,
            compactHeaderMode = false,
            preferredConnectionMode = ConnectionMode.WIFI.name
        )
    }
}

data class DiscoveredTv(
    val id: String,
    val name: String,
    val host: String,
    val port: Int,
    val mode: ConnectionMode,
    val deviceType: String,
    val isSaved: Boolean = false,
    val macAddress: String = ""
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val actionApplied: String? = null
)

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

object DefaultBrandButtons {
    fun primarySeeds(): List<CustomButton> = listOf(
        CustomButton(id = "seed_netflix", label = "Netflix", brandKey = "netflix", actionPayload = "com.netflix.ninja", accentColorHex = "#E50914", sortOrder = 0, pinnedPrimary = true),
        CustomButton(id = "seed_youtube", label = "YouTube", brandKey = "youtube", actionPayload = "com.google.android.youtube.tv", accentColorHex = "#FF0000", sortOrder = 1, pinnedPrimary = true),
        CustomButton(id = "seed_jiocinema", label = "JioCinema", brandKey = "jiocinema", actionPayload = "com.jio.media.ondemand", accentColorHex = "#D9008D", sortOrder = 2, pinnedPrimary = true),
        CustomButton(id = "seed_prime", label = "Prime Video", brandKey = "prime", actionPayload = "com.amazon.amazonvideo.livingroom", accentColorHex = "#00A8E1", sortOrder = 3, pinnedPrimary = true),
        CustomButton(id = "seed_hotstar", label = "Hotstar", brandKey = "hotstar", actionPayload = "in.startv.hotstar", accentColorHex = "#0A66FF", sortOrder = 4, pinnedPrimary = true),
        CustomButton(id = "seed_sonyliv", label = "SonyLIV", brandKey = "sonyliv", actionPayload = "com.sonyliv", accentColorHex = "#F5A623", sortOrder = 5, pinnedPrimary = true),
        CustomButton(id = "seed_zee5", label = "Zee5", brandKey = "zee5", actionPayload = "com.graymatrix.did", accentColorHex = "#8B5CF6", sortOrder = 6, pinnedPrimary = false),
        CustomButton(id = "seed_spotify", label = "Spotify", brandKey = "spotify", actionPayload = "com.spotify.tv.android", accentColorHex = "#1DB954", sortOrder = 7, pinnedPrimary = false)
    )
}
