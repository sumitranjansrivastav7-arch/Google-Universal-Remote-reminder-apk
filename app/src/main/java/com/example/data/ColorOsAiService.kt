package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ColorOsAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class ColorOsAiDecision(
    val reply: String,
    val command: String? = null,
    val themeName: String? = null,
    val color1Hex: String? = null,
    val color2Hex: String? = null,
    val color3Hex: String? = null,
    val color4Hex: String? = null,
    val glowIntensity: Double? = null,
    val showExtraGlowAura: Boolean? = null,
    val resetThemeToGoogle: Boolean? = null,
    val hapticsEnabled: Boolean? = null,
    val irEngineEnabled: Boolean? = null,
    val airMouseEnabled: Boolean? = null,
    val airMouseSensitivity: Double? = null,
    val switchConnectionMode: String? = null,
    val openScreen: String? = null,
    val addButtonLabel: String? = null,
    val addButtonBrandKey: String? = null,
    val addButtonAccentHex: String? = null,
    val addButtonPayload: String? = null,
    val addButtonPinned: Boolean? = null
)

data class ScannedRemoteResult(
    val name: String,
    val brand: String,
    val deviceCategory: DeviceCategory,
    val buttons: List<ScannedButtonSpec>
)

class ColorOsAiService {

    private val actionSchema = Schema.obj(
        properties = mapOf(
            "reply" to Schema.string(description = "Short friendly response confirming what ColorOS AI did or answering the user."),
            "command" to Schema.string(description = "Optional TV command: POWER, UP, DOWN, LEFT, RIGHT, OK, BACK, HOME, VOL_UP, VOL_DOWN, MUTE, CH_UP, CH_DOWN, PLAY_PAUSE, MENU, SOURCE.", nullable = true),
            "themeName" to Schema.string(description = "Optional new theme name.", nullable = true),
            "color1Hex" to Schema.string(description = "Optional primary neon hex like #4285F4.", nullable = true),
            "color2Hex" to Schema.string(description = "Optional second neon hex like #EA4335.", nullable = true),
            "color3Hex" to Schema.string(description = "Optional third neon hex like #FBBC05.", nullable = true),
            "color4Hex" to Schema.string(description = "Optional fourth neon hex like #34A853.", nullable = true),
            "glowIntensity" to Schema.double(description = "Optional neon glow intensity from 0.2 to 2.0.", nullable = true),
            "showExtraGlowAura" to Schema.boolean(description = "Optional toggle for extra background liquid aura.", nullable = true),
            "resetThemeToGoogle" to Schema.boolean(description = "Set true to restore default official Google 4-color theme.", nullable = true),
            "hapticsEnabled" to Schema.boolean(description = "Optional toggle for haptic feedback.", nullable = true),
            "irEngineEnabled" to Schema.boolean(description = "Optional toggle for Hardware IR Signal Engine.", nullable = true),
            "airMouseEnabled" to Schema.boolean(description = "Optional toggle for 3D Air Mouse magic wand.", nullable = true),
            "airMouseSensitivity" to Schema.double(description = "Optional sensitivity between 0.5 and 3.0.", nullable = true),
            "switchConnectionMode" to Schema.string(description = "Optional mode: WIFI, WIFI_DIRECT, HOTSPOT, MANUAL_IP, BLUETOOTH_HID.", nullable = true),
            "openScreen" to Schema.string(description = "Optional screen to open: REMOTE, TOUCHPAD, SCANNER, SETTINGS, HOW_TO_USE, KEYPAD, VOICE, CONNECTIVITY_HUB.", nullable = true),
            "addButtonLabel" to Schema.string(description = "Optional label for a new shortcut button to add to the drawer.", nullable = true),
            "addButtonBrandKey" to Schema.string(description = "Optional brand key: netflix, youtube, jiocinema, prime, hotstar, sonyliv, zee5, spotify, custom_star.", nullable = true),
            "addButtonAccentHex" to Schema.string(description = "Optional hex accent color for new button.", nullable = true),
            "addButtonPayload" to Schema.string(description = "Optional app package or action code for new button.", nullable = true),
            "addButtonPinned" to Schema.boolean(description = "Optional whether to pin the new button to primary grid.", nullable = true)
        ),
        optionalProperties = listOf(
            "command", "themeName", "color1Hex", "color2Hex", "color3Hex", "color4Hex",
            "glowIntensity", "showExtraGlowAura", "resetThemeToGoogle", "hapticsEnabled",
            "irEngineEnabled", "airMouseEnabled", "airMouseSensitivity", "switchConnectionMode",
            "openScreen", "addButtonLabel", "addButtonBrandKey", "addButtonAccentHex",
            "addButtonPayload", "addButtonPinned"
        )
    )

    private val scannerSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Clear remote title like 'Sony Bravia TV Remote' or 'LG Split AC Remote'."),
            "brand" to Schema.string(description = "Detected brand name or 'Generic'."),
            "deviceCategory" to Schema.enumeration(
                values = listOf("TV", "AC", "SET_TOP_BOX", "SOUND_BAR", "PROJECTOR", "OTHER"),
                description = "Category of the physical remote."
            ),
            "buttons" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Short button text (max 16 chars)."),
                        "category" to Schema.string(description = "Category: POWER, NAV, VOLUME, CHANNEL, MEDIA, MODE, NUM, APP, ACTION."),
                        "code" to Schema.string(description = "Key code like KEY_POWER, KEY_TEMP_UP, KEY_VOL_UP, KEY_OK.")
                    )
                ),
                description = "All visible buttons detected on the remote (up to 40)."
            )
        )
    )

    private val controlSystemInstruction = content {
        text(
            """
            You are ColorOS AI, the supreme control engine inside Google Universal Remote.
            You can execute TV commands, customize the 4-color neon theme/glow dynamically, add new custom buttons/apps,
            toggle haptics/IR engine/3D air mouse, switch connection modes, and open screens.
            Always respond strictly matching the JSON schema. Keep 'reply' concise, crisp, and helpful (1-2 sentences).
            If the user asks for a custom theme (e.g., Cyberpunk, Sunset, Ocean, Matrix, Arctic, Gold), pick 4 vibrant, harmonious hex colors.
            If the user asks to restore default colors or Google theme, set resetThemeToGoogle=true.
            If the user asks to add a button/app (like Zee5, Spotify, Apple TV, Crunchyroll, Sleep Timer), populate addButtonLabel, addButtonBrandKey, addButtonAccentHex, addButtonPayload.
            """.trimIndent()
        )
    }

    private fun createControlModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = controlSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = actionSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private fun createScannerModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = scannerSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryControlModel by lazy {
        createControlModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }
    private val fallbackControlModel by lazy {
        createControlModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryScannerModel by lazy {
        createScannerModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }
    private val fallbackScannerModel by lazy {
        createScannerModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun executeControlPrompt(
        prompt: String,
        currentStateSummary: String
    ): Result<ColorOsAiDecision> {
        return try {
            val fullPrompt = "Current App State: $currentStateSummary\nUser Request: $prompt"
            val rawJson = runWithFallback(primaryControlModel, fallbackControlModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(fullPrompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("ColorOS AI returned an empty response."))
            }
            val obj = JSONObject(rawJson)
            fun optStr(key: String): String? =
                if (obj.has(key) && !obj.isNull(key)) obj.optString(key).takeIf { it.isNotBlank() } else null
            fun optDbl(key: String): Double? =
                if (obj.has(key) && !obj.isNull(key)) obj.optDouble(key).takeIf { !it.isNaN() } else null
            fun optBool(key: String): Boolean? =
                if (obj.has(key) && !obj.isNull(key)) obj.optBoolean(key) else null

            Result.success(
                ColorOsAiDecision(
                    reply = optStr("reply") ?: "Done.",
                    command = optStr("command"),
                    themeName = optStr("themeName"),
                    color1Hex = optStr("color1Hex"),
                    color2Hex = optStr("color2Hex"),
                    color3Hex = optStr("color3Hex"),
                    color4Hex = optStr("color4Hex"),
                    glowIntensity = optDbl("glowIntensity"),
                    showExtraGlowAura = optBool("showExtraGlowAura"),
                    resetThemeToGoogle = optBool("resetThemeToGoogle"),
                    hapticsEnabled = optBool("hapticsEnabled"),
                    irEngineEnabled = optBool("irEngineEnabled"),
                    airMouseEnabled = optBool("airMouseEnabled"),
                    airMouseSensitivity = optDbl("airMouseSensitivity"),
                    switchConnectionMode = optStr("switchConnectionMode"),
                    openScreen = optStr("openScreen"),
                    addButtonLabel = optStr("addButtonLabel"),
                    addButtonBrandKey = optStr("addButtonBrandKey"),
                    addButtonAccentHex = optStr("addButtonAccentHex"),
                    addButtonPayload = optStr("addButtonPayload"),
                    addButtonPinned = optBool("addButtonPinned")
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "ColorOS AI control prompt failed", e)
            Result.failure(e)
        }
    }

    suspend fun scanPhysicalRemote(bitmap: Bitmap): Result<ScannedRemoteResult> {
        return try {
            val multimodalPrompt = content {
                image(bitmap)
                text(
                    "Identify this physical TV, AC, Set-Top Box, Soundbar, or Projector remote. " +
                        "Extract its brand, device category, a short clean name, and all clearly visible functional buttons " +
                        "so we can render a live interactive digital remote. If the image is unclear or not a remote, " +
                        "provide a sensible standard layout matching the visible clues."
                )
            }
            val rawJson = runWithFallback(primaryScannerModel, fallbackScannerModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(multimodalPrompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("Remote scanner returned an empty response."))
            }
            val obj = JSONObject(rawJson)
            val name = obj.optString("name", "Scanned Remote").take(80)
            val brand = obj.optString("brand", "Universal").take(60)
            val cat = DeviceCategory.fromRaw(obj.optString("deviceCategory", "TV"))
            val arr = obj.optJSONArray("buttons")
            val buttons = mutableListOf<ScannedButtonSpec>()
            if (arr != null) {
                for (i in 0 until arr.length().coerceAtMost(40)) {
                    val b = arr.optJSONObject(i) ?: continue
                    val label = b.optString("label").trim().take(24)
                    if (label.isNotEmpty()) {
                        buttons.add(
                            ScannedButtonSpec(
                                label = label,
                                category = b.optString("category", "ACTION").uppercase(),
                                code = b.optString("code", "KEY_${label.uppercase().replace(" ", "_")}")
                            )
                        )
                    }
                }
            }
            if (buttons.isEmpty()) {
                buttons.addAll(
                    listOf(
                        ScannedButtonSpec("Power", "POWER", "KEY_POWER"),
                        ScannedButtonSpec("Mute", "VOLUME", "KEY_MUTE"),
                        ScannedButtonSpec("Vol +", "VOLUME", "KEY_VOL_UP"),
                        ScannedButtonSpec("Vol -", "VOLUME", "KEY_VOL_DOWN"),
                        ScannedButtonSpec("CH +", "CHANNEL", "KEY_CH_UP"),
                        ScannedButtonSpec("CH -", "CHANNEL", "KEY_CH_DOWN"),
                        ScannedButtonSpec("Menu", "NAV", "KEY_MENU"),
                        ScannedButtonSpec("OK", "NAV", "KEY_OK")
                    )
                )
            }
            Result.success(ScannedRemoteResult(name = name, brand = brand, deviceCategory = cat, buttons = buttons))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Physical remote scan failed", e)
            Result.failure(e)
        }
    }
}
