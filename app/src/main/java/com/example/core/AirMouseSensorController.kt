package com.example.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import kotlin.math.abs

private class Kalman1D(
    private val processNoise: Float = 0.08f,
    private val measurementNoise: Float = 0.28f
) {
    private var estimate = 0f
    private var errorCov = 1f

    fun update(measurement: Float): Float {
        errorCov += processNoise
        val gain = errorCov / (errorCov + measurementNoise)
        estimate += gain * (measurement - estimate)
        errorCov *= (1f - gain)
        return estimate
    }

    fun reset() {
        estimate = 0f
        errorCov = 1f
    }
}

/**
 * Real-time Gyroscope + Accelerometer 3D Air Mouse controller ("Magic-Stick")
 * with 1D Kalman anti-jitter smoothing and DisplayManager screen rotation remapping.
 */
class AirMouseSensorController(
    context: Context,
    private val onCursorDelta: (dx: Float, dy: Float) -> Unit
) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(SensorManager::class.java)
    private val displayManager = appContext.getSystemService(DisplayManager::class.java)
    private val gyroSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val accelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val kalmanX = Kalman1D()
    private val kalmanY = Kalman1D()

    var sensitivity: Float = 1.25f
    private var isRunning = false
    private var hasGyro = gyroSensor != null
    private var lastAccelX = 0f
    private var lastAccelY = 0f

    fun isSensorAvailable(): Boolean = gyroSensor != null || accelSensor != null

    fun isUsingGyroscope(): Boolean = hasGyro

    fun start() {
        if (isRunning) return
        kalmanX.reset()
        kalmanY.reset()
        val mgr = sensorManager ?: return
        if (gyroSensor != null) {
            hasGyro = true
            mgr.registerListener(this, gyroSensor, SensorManager.SENSOR_DELAY_GAME)
        } else if (accelSensor != null) {
            hasGyro = false
            mgr.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_GAME)
        }
        isRunning = true
    }

    fun stop() {
        if (!isRunning) return
        sensorManager?.unregisterListener(this)
        isRunning = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rotation = displayManager
            ?.getDisplay(Display.DEFAULT_DISPLAY)
            ?.rotation ?: Surface.ROTATION_0

        var rawDx = 0f
        var rawDy = 0f

        when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> {
                // Standard magic wand: yaw (z) controls X, pitch (x) controls Y
                val gx = event.values[0]
                val gz = event.values[2]
                val (rx, ry) = remap(gz, gx, rotation)
                rawDx = -rx * 18f * sensitivity
                rawDy = -ry * 18f * sensitivity
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = event.values[0]
                val ay = event.values[1]
                val deltaX = ax - lastAccelX
                val deltaY = ay - lastAccelY
                lastAccelX = ax
                lastAccelY = ay
                val (rx, ry) = remap(deltaX, deltaY, rotation)
                rawDx = -rx * 8f * sensitivity
                rawDy = ry * 8f * sensitivity
            }
        }

        val smoothX = kalmanX.update(rawDx)
        val smoothY = kalmanY.update(rawDy)

        if (abs(smoothX) > 0.12f || abs(smoothY) > 0.12f) {
            onCursorDelta(smoothX, smoothY)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun remap(x: Float, y: Float, rotation: Int): Pair<Float, Float> = when (rotation) {
        Surface.ROTATION_90 -> Pair(-y, x)
        Surface.ROTATION_180 -> Pair(-x, -y)
        Surface.ROTATION_270 -> Pair(y, -x)
        else -> Pair(x, y)
    }
}
