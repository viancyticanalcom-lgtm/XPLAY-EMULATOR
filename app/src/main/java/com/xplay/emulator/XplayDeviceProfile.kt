package com.xplay.emulator

import android.app.ActivityManager
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build

/**
 * Conservative device profile for low-memory ARM64 Android phones.
 *
 * These are XPLAY's host-side defaults. A core adapter must translate them
 * into the selected emulator's real settings before they can affect emulation.
 */
data class XplayDeviceProfile(
    val platform: Platform,
    val performanceMode: String,
    val internalResolutionScale: Float,
    val frameskip: Int,
    val autoFrameskip: Boolean,
    val textureFiltering: Boolean,
    val postProcessing: Boolean,
    val audioSync: Boolean,
    val audioLatency: String,
    val preferredRenderer: String,
    val gyroAvailable: Boolean,
    val gyroEnabledByDefault: Boolean,
    val touchLookSensitivity: Float,
    val touchLookSmoothing: Float,
    val hudScale: Float,
    val hudOpacity: Float
) {
    enum class Platform { PS2, PSP }

    companion object {
        fun detect(context: Context, platform: Platform): XplayDeviceProfile {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memoryMb = activityManager.memoryClass
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val hasGyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null
            val isArm64 = Build.SUPPORTED_ABIS.any { it == "arm64-v8a" }
            val lowMemory = memoryMb <= 256 || !isArm64

            return when (platform) {
                Platform.PS2 -> XplayDeviceProfile(
                    platform = platform,
                    performanceMode = if (lowMemory) "ECO" else "EQUILIBRADO",
                    internalResolutionScale = 1.0f,
                    frameskip = 0,
                    autoFrameskip = false,
                    textureFiltering = false,
                    postProcessing = false,
                    audioSync = true,
                    audioLatency = "BALANCED",
                    preferredRenderer = "AUTO_COMPATIBLE",
                    gyroAvailable = hasGyro,
                    gyroEnabledByDefault = false,
                    touchLookSensitivity = 1.0f,
                    touchLookSmoothing = 0.18f,
                    hudScale = 0.92f,
                    hudOpacity = 0.78f
                )
                Platform.PSP -> XplayDeviceProfile(
                    platform = platform,
                    performanceMode = if (lowMemory) "ECO" else "EQUILIBRADO",
                    internalResolutionScale = 1.0f,
                    frameskip = 0,
                    autoFrameskip = false,
                    textureFiltering = false,
                    postProcessing = false,
                    audioSync = true,
                    audioLatency = "BALANCED",
                    preferredRenderer = "AUTO_COMPATIBLE",
                    gyroAvailable = hasGyro,
                    gyroEnabledByDefault = false,
                    touchLookSensitivity = 1.05f,
                    touchLookSmoothing = 0.18f,
                    hudScale = 0.92f,
                    hudOpacity = 0.78f
                )
            }
        }
    }
}
