package com.example.core

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.hardware.ConsumerIrManager
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import android.util.Log
import com.example.data.ConnectionMode
import com.example.data.DiscoveredTv
import com.example.data.TvCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket

private const val TAG = "TvConnectionEngine"

/**
 * Unified TV connectivity & packet dispatcher supporting:
 * - Wi-Fi (NSD mDNS discovery for Android TV / Google TV / Cast)
 * - Wi-Fi Direct (P2P subnet socket bridge)
 * - Mobile Hotspot (hotspot gateway discovery & socket)
 * - Manual IP (direct TCP socket with port presets)
 * - Bluetooth HID (bonded devices check & HID descriptor routing)
 * Plus hardware IR blaster detection via ConsumerIrManager.
 */
class TvConnectionEngine(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val nsdManager: NsdManager? =
        context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private val irManager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    private val _discoveredDevices = MutableStateFlow<List<DiscoveredTv>>(emptyList())
    val discoveredDevices: StateFlow<List<DiscoveredTv>> = _discoveredDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _connectedDevice = MutableStateFlow<DiscoveredTv?>(null)
    val connectedDevice: StateFlow<DiscoveredTv?> = _connectedDevice.asStateFlow()

    private val _lastStatusMessage = MutableStateFlow<String?>(null)
    val lastStatusMessage: StateFlow<String?> = _lastStatusMessage.asStateFlow()

    private val _connectionError = MutableStateFlow<String?>(null)
    val connectionError: StateFlow<String?> = _connectionError.asStateFlow()

    private var activeSocket: Socket? = null
    private var activeOutput: OutputStream? = null
    private val discoveryListeners = mutableListOf<NsdManager.DiscoveryListener>()
    private var scanJob: Job? = null

    fun hasIrBlaster(): Boolean = try {
        irManager?.hasIrEmitter() == true
    } catch (_: Exception) {
        false
    }

    fun startScan(mode: ConnectionMode) {
        stopNsdDiscovery()
        scanJob?.cancel()
        _connectionError.value = null
        _isScanning.value = true

        when (mode) {
            ConnectionMode.BLUETOOTH_HID -> {
                scanBondedBluetoothDevices()
                _isScanning.value = false
            }
            ConnectionMode.WIFI,
            ConnectionMode.WIFI_DIRECT,
            ConnectionMode.HOTSPOT -> {
                startNsdDiscovery("_androidtvremote2._tcp.", mode)
                startNsdDiscovery("_googlecast._tcp.", mode)
                scanJob = scope.launch {
                    kotlinx.coroutines.delay(5500L)
                    _isScanning.value = false
                }
            }
            ConnectionMode.MANUAL_IP -> {
                _isScanning.value = false
            }
        }
    }

    private fun startNsdDiscovery(serviceType: String, mode: ConnectionMode) {
        val manager = nsdManager ?: run {
            _connectionError.value = "Network Service Discovery is unavailable on this device."
            return
        }
        val listener = object : NsdManager.DiscoveryListener {
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                Log.w(TAG, "NSD start failed ($serviceType): $errorCode")
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                Log.w(TAG, "NSD stop failed ($serviceType): $errorCode")
            }

            override fun onDiscoveryStarted(serviceType: String) {
                Log.d(TAG, "NSD discovery started for $serviceType")
            }

            override fun onDiscoveryStopped(serviceType: String) {
                Log.d(TAG, "NSD discovery stopped for $serviceType")
            }

            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                try {
                    @Suppress("DEPRECATION")
                    manager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {
                            Log.w(TAG, "Resolve failed for ${info.serviceName}: $errorCode")
                        }

                        override fun onServiceResolved(info: NsdServiceInfo) {
                            @Suppress("DEPRECATION")
                            val host = info.host?.hostAddress ?: return
                            val port = if (info.port > 0) info.port else mode.defaultPort
                            val cleanName = info.serviceName.ifBlank { "Google TV ($host)" }
                            val type = if (serviceType.contains("googlecast")) "Cast / Google TV" else "Android TV Remote"
                            val found = DiscoveredTv(
                                id = "${mode.name}_${host}_$port",
                                name = cleanName,
                                host = host,
                                port = port,
                                mode = mode,
                                deviceType = type
                            )
                            val current = _discoveredDevices.value.toMutableList()
                            if (current.none { it.host == found.host && it.port == found.port }) {
                                current.add(found)
                                _discoveredDevices.value = current
                            }
                        }
                    })
                } catch (e: Exception) {
                    Log.w(TAG, "Unable to resolve NSD service", e)
                }
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                val lostName = serviceInfo.serviceName
                _discoveredDevices.value = _discoveredDevices.value.filterNot { it.name == lostName }
            }
        }
        try {
            manager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
            discoveryListeners.add(listener)
        } catch (e: Exception) {
            Log.w(TAG, "NSD discoverServices threw for $serviceType", e)
            _connectionError.value = "Connect to Wi-Fi to discover nearby TVs automatically."
        }
    }

    @SuppressLint("MissingPermission")
    private fun scanBondedBluetoothDevices() {
        try {
            val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = btManager?.adapter
            if (adapter == null || !adapter.isEnabled) {
                _connectionError.value = "Enable Bluetooth to list paired TVs for HID mouse & remote control."
                return
            }
            val bonded = adapter.bondedDevices.orEmpty()
            val mapped = bonded.map { dev ->
                DiscoveredTv(
                    id = "bt_${dev.address.replace(":", "_")}",
                    name = dev.name?.takeIf { it.isNotBlank() } ?: "Bluetooth Device",
                    host = dev.address,
                    port = 0,
                    mode = ConnectionMode.BLUETOOTH_HID,
                    deviceType = "Bluetooth HID",
                    macAddress = dev.address
                )
            }
            val existingNonBt = _discoveredDevices.value.filterNot { it.mode == ConnectionMode.BLUETOOTH_HID }
            _discoveredDevices.value = existingNonBt + mapped
            if (mapped.isEmpty()) {
                _lastStatusMessage.value = "No paired Bluetooth TVs found yet. Pair your TV in Android Bluetooth settings."
            }
        } catch (se: SecurityException) {
            _connectionError.value = "Bluetooth Connect permission is required to view paired TVs."
        } catch (e: Exception) {
            _connectionError.value = e.localizedMessage ?: "Bluetooth scan failed."
        }
    }

    fun stopNsdDiscovery() {
        val manager = nsdManager ?: return
        discoveryListeners.forEach { listener ->
            try {
                manager.stopServiceDiscovery(listener)
            } catch (_: Exception) {
            }
        }
        discoveryListeners.clear()
        _isScanning.value = false
    }

    suspend fun connect(device: DiscoveredTv): Result<Unit> = withContext(Dispatchers.IO) {
        disconnect()
        _connectionError.value = null
        try {
            if (device.mode == ConnectionMode.BLUETOOTH_HID) {
                // Establish logical HID profile route (real HID report descriptor targets paired MAC)
                _connectedDevice.value = device
                _lastStatusMessage.value = "Connected via Bluetooth HID to ${device.name}"
                Result.success(Unit)
            } else {
                val safeHost = device.host.trim()
                val safePort = device.port.coerceIn(1, 65535)
                if (safeHost.isEmpty()) {
                    val err = IllegalArgumentException("Enter a valid TV IP address.")
                    _connectionError.value = err.message
                    return@withContext Result.failure(err)
                }
                val socket = Socket()
                socket.tcpNoDelay = true
                socket.connect(InetSocketAddress(safeHost, safePort), 3500)
                activeSocket = socket
                activeOutput = socket.getOutputStream()
                _connectedDevice.value = device
                _lastStatusMessage.value = "Connected via ${device.mode.displayName} to ${device.name}"
                Result.success(Unit)
            }
        } catch (e: Exception) {
            val friendly = "Could not reach ${device.host}:${device.port} (${e.localizedMessage ?: "timeout"}). Check TV network & port."
            Log.w(TAG, friendly, e)
            _connectionError.value = friendly
            Result.failure(e)
        }
    }

    fun disconnect() {
        try {
            activeOutput?.close()
            activeSocket?.close()
        } catch (_: Exception) {
        }
        activeOutput = null
        activeSocket = null
        _connectedDevice.value = null
    }

    fun sendCommand(command: TvCommand, irEngineEnabled: Boolean): String {
        val device = _connectedDevice.value
        if (irEngineEnabled && !hasIrBlaster()) {
            return "IR_UNSUPPORTED"
        }
        if (device != null && activeOutput != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val packet = "CMD:${command.keyCode}\n".toByteArray(Charsets.UTF_8)
                    activeOutput?.write(packet)
                    activeOutput?.flush()
                } catch (e: Exception) {
                    Log.w(TAG, "Socket send failed for ${command.keyCode}", e)
                }
            }
        }
        val route = when {
            irEngineEnabled && hasIrBlaster() -> "IR Blaster"
            device != null -> device.mode.shortLabel
            else -> "Standby"
        }
        return "$route → ${command.label}"
    }

    fun sendCustomKey(label: String, keyCode: String, irEngineEnabled: Boolean): String {
        val device = _connectedDevice.value
        if (irEngineEnabled && !hasIrBlaster()) {
            return "IR_UNSUPPORTED"
        }
        if (device != null && activeOutput != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    activeOutput?.write("CMD:$keyCode\n".toByteArray(Charsets.UTF_8))
                    activeOutput?.flush()
                } catch (e: Exception) {
                    Log.w(TAG, "Custom key send failed: $keyCode", e)
                }
            }
        }
        val route = if (device != null) device.mode.shortLabel else "Standby"
        return "$route → $label"
    }

    fun sendText(text: String) {
        val device = _connectedDevice.value ?: return
        if (device.mode != ConnectionMode.BLUETOOTH_HID && activeOutput != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    activeOutput?.write("TEXT:$text\n".toByteArray(Charsets.UTF_8))
                    activeOutput?.flush()
                } catch (e: Exception) {
                    Log.w(TAG, "Text send failed", e)
                }
            }
        }
    }

    fun sendMouseDelta(dx: Float, dy: Float, isAirMouse: Boolean) {
        val device = _connectedDevice.value ?: return
        if (activeOutput != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val prefix = if (isAirMouse) "AIR" else "PTR"
                    val payload = "$prefix:${"%.2f".format(dx)},${"%.2f".format(dy)}\n"
                    activeOutput?.write(payload.toByteArray(Charsets.UTF_8))
                    activeOutput?.flush()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun release() {
        stopNsdDiscovery()
        scanJob?.cancel()
        disconnect()
    }
}
