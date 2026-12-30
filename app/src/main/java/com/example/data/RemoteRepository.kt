package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class RemoteRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun sanitizeHex(raw: String, fallback: String): String {
        val trimmed = raw.trim()
        return if (trimmed.matches(Regex("^#[0-9a-fA-F]{3,8}$"))) trimmed else fallback
    }

    private fun <T> observeCollection(
        collectionName: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$collectionName"
        emitAll(
            db.collection("users").document(uid).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedDevices(): Flow<List<SavedDevice>> =
        observeCollection("savedDevices", SavedDevice::class.java)

    fun observeCustomButtons(): Flow<List<CustomButton>> =
        observeCollection("customButtons", CustomButton::class.java)
            .map { list -> list.sortedBy { it.sortOrder } }

    fun observeScannedRemotes(): Flow<List<ScannedRemote>> =
        observeCollection("scannedRemotes", ScannedRemote::class.java)

    fun observePreferences(): Flow<UserPreferences?> = flow {
        val uid = requireUserId()
        val path = "users/$uid/preferences/main"
        emitAll(
            db.collection("users").document(uid).collection("preferences").document("main")
                .snapshots()
                .map { doc ->
                    if (doc.exists()) {
                        doc.toObject(UserPreferences::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveDevice(device: DiscoveredTv): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savedDevices"
        return try {
            val uid = requireUserId()
            val safeId = device.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank {
                db.collection("users").document(uid).collection("savedDevices").document().id
            }
            val docRef = db.collection("users").document(uid).collection("savedDevices").document(safeId)
            docPath = docRef.path
            val existing = docRef.get().await()
            val name = device.name.trim().take(80).ifBlank { "Smart TV" }
            val host = device.host.trim().take(120)
            val port = device.port.coerceIn(0, 65535)
            val deviceType = device.deviceType.trim().take(40).ifBlank { "Google TV" }
            val mac = device.macAddress.trim().take(32)

            if (existing.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "name" to name,
                    "host" to host,
                    "port" to port,
                    "connectionMode" to device.mode.name,
                    "deviceType" to deviceType,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (mac.isNotEmpty()) updateMap["macAddress"] = mac
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "name" to name,
                    "host" to host,
                    "port" to port,
                    "connectionMode" to device.mode.name,
                    "deviceType" to deviceType,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (mac.isNotEmpty()) createMap["macAddress"] = mac
                docRef.set(createMap).await()
            }
            Result.success(safeId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedDevice(deviceId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savedDevices/$deviceId"
        return try {
            val uid = requireUserId()
            require(deviceId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("savedDevices").document(deviceId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultButtonsIfEmpty(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customButtons"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("customButtons")
            path = col.path
            val snapshot = col.limit(1).get().await()
            if (snapshot.isEmpty) {
                val batch = db.batch()
                DefaultBrandButtons.primarySeeds().forEach { btn ->
                    val ref = col.document(btn.id)
                    batch.set(
                        ref,
                        mapOf(
                            "userId" to uid,
                            "label" to btn.label.take(40),
                            "brandKey" to btn.brandKey.take(40),
                            "actionPayload" to btn.actionPayload.take(200),
                            "accentColorHex" to sanitizeHex(btn.accentColorHex, "#4285F4"),
                            "sortOrder" to btn.sortOrder.coerceIn(0, 500),
                            "pinnedPrimary" to btn.pinnedPrimary,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertCustomButton(button: CustomButton): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customButtons"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("customButtons")
            val isNew = button.id.isBlank()
            val safeId = if (isNew) col.document().id else button.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val docRef = col.document(safeId)
            docPath = docRef.path

            val label = button.label.trim().take(40).ifBlank { "Shortcut" }
            val brandKey = button.brandKey.trim().take(40).ifBlank { "custom_star" }
            val payload = button.actionPayload.trim().take(200)
            val color = sanitizeHex(button.accentColorHex, "#4285F4")
            val sortOrder = button.sortOrder.coerceIn(0, 500)

            val existing = if (isNew) null else docRef.get().await()
            if (existing != null && existing.exists()) {
                docRef.update(
                    mapOf(
                        "label" to label,
                        "brandKey" to brandKey,
                        "actionPayload" to payload,
                        "accentColorHex" to color,
                        "sortOrder" to sortOrder,
                        "pinnedPrimary" to button.pinnedPrimary,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "label" to label,
                        "brandKey" to brandKey,
                        "actionPayload" to payload,
                        "accentColorHex" to color,
                        "sortOrder" to sortOrder,
                        "pinnedPrimary" to button.pinnedPrimary,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(safeId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomButton(buttonId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customButtons/$buttonId"
        return try {
            val uid = requireUserId()
            require(buttonId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("customButtons").document(buttonId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveScannedRemote(remote: ScannedRemote): Result<ScannedRemote> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/scannedRemotes"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("scannedRemotes")
            val isNew = remote.id.isBlank()
            val docRef = if (isNew) col.document() else col.document(remote.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_"))
            docPath = docRef.path

            val safeButtons = remote.buttons.take(60).map { it.take(160) }
            val name = remote.name.trim().take(80).ifBlank { "Scanned Remote" }
            val brand = remote.brand.trim().take(60)
            val category = DeviceCategory.fromRaw(remote.deviceCategory).name

            val existing = if (isNew) null else docRef.get().await()
            if (existing != null && existing.exists()) {
                docRef.update(
                    mapOf(
                        "name" to name,
                        "deviceCategory" to category,
                        "brand" to brand,
                        "buttons" to safeButtons,
                        "irEnabled" to remote.irEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to name,
                        "deviceCategory" to category,
                        "brand" to brand,
                        "buttons" to safeButtons,
                        "irEnabled" to remote.irEnabled,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(
                remote.copy(
                    id = docRef.id,
                    userId = uid,
                    name = name,
                    deviceCategory = category,
                    brand = brand,
                    buttons = safeButtons
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteScannedRemote(remoteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/scannedRemotes/$remoteId"
        return try {
            val uid = requireUserId()
            require(remoteId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("scannedRemotes").document(remoteId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePreferences(prefs: UserPreferences): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/preferences/main"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("preferences").document("main")
            docPath = docRef.path
            val existing = docRef.get().await()

            val themeName = prefs.themeName.trim().take(60).ifBlank { "Google Neon" }
            val c1 = sanitizeHex(prefs.color1Hex, "#4285F4")
            val c2 = sanitizeHex(prefs.color2Hex, "#EA4335")
            val c3 = sanitizeHex(prefs.color3Hex, "#FBBC05")
            val c4 = sanitizeHex(prefs.color4Hex, "#34A853")
            val glow = prefs.glowIntensity.coerceIn(0.2, 2.0)
            val sens = prefs.airMouseSensitivity.coerceIn(0.5, 3.0)
            val mode = ConnectionMode.fromRaw(prefs.preferredConnectionMode).name

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "themeName" to themeName,
                        "color1Hex" to c1,
                        "color2Hex" to c2,
                        "color3Hex" to c3,
                        "color4Hex" to c4,
                        "glowIntensity" to glow,
                        "hapticsEnabled" to prefs.hapticsEnabled,
                        "irEngineEnabled" to prefs.irEngineEnabled,
                        "airMouseSensitivity" to sens,
                        "showExtraGlowAura" to prefs.showExtraGlowAura,
                        "compactHeaderMode" to prefs.compactHeaderMode,
                        "preferredConnectionMode" to mode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "themeName" to themeName,
                        "color1Hex" to c1,
                        "color2Hex" to c2,
                        "color3Hex" to c3,
                        "color4Hex" to c4,
                        "glowIntensity" to glow,
                        "hapticsEnabled" to prefs.hapticsEnabled,
                        "irEngineEnabled" to prefs.irEngineEnabled,
                        "airMouseSensitivity" to sens,
                        "showExtraGlowAura" to prefs.showExtraGlowAura,
                        "compactHeaderMode" to prefs.compactHeaderMode,
                        "preferredConnectionMode" to mode,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
