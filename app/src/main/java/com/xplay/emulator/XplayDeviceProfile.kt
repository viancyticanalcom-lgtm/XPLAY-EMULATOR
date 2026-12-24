package com.xplay.emulator

import android.app.ActivityManager
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build

/**
 * Conservative XPLAY host presets for low-end ARM64 Android devices.
 *
 * These values are policy only until the native adapters translate them into
 * real PPSSPP/ARMSX2 settings. They must never be presented as measured FPS.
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
            val memoryInfo = ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
            val totalRamMb = memoryInfo.totalMem / (1024L * 1024L)
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val hasGyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null
            val isArm64 = Build.SUPPORTED_ABIS.any { it == "arm64-v8a" }
            val isX6515 = Build.MODEL.contains("X6515", ignoreCase = true)
            val constrainedDevice = activityManager.isLowRamDevice || totalRamMb < 3500L || !isArm64

            // X6515 is explicitly conservative: four small CPU cores and a
            // PowerVR-class mobile GPU are not a safe target for enhancements.
            val mode = if (isX6515 || constrainedDevice) "ECO" else "BALANCED"

            return when (platform) {
                Platform.PS2 -> XplayDeviceProfile(
                    platform = platform,
                    performanceMode = mode,
                    internalResolutionScale = 1.0f,
                    frameskip = 0,
                    autoFrameskip = false,
                    textureFiltering = false,
                    postProcessing = false,
                    audioSync = true,
                    audioLatency = "BALANCED",
                    // Probe supported backends and choose the stable one on PowerVR.
                    // Vulkan is not assumed to outperform OpenGL on this GPU.
                    preferredRenderer = "AUTO_PROBE_VULKAN_OPENGL_STABLE",
                    gyroAvailable = hasGyro,
                    gyroEnabledByDefault = false,
                    touchLookSensitivity = 1.0f,
                    touchLookSmoothing = 0.18f,
                    hudScale = 0.92f,
                    hudOpacity = 0.78f
                )
                Platform.PSP -> XplayDeviceProfile(
                    platform = platform,
                    performanceMode = mode,
                    internalResolutionScale = 1.0f,
                    frameskip = 0,
                    autoFrameskip = false,
                    textureFiltering = false,
                    postProcessing = false,
                    audioSync = true,
                    audioLatency = "BALANCED",
                    // User-confirmed X6515 baseline: PPSSPP runs God of War:
                    // Chains of Olympus well at 1x with Vulkan. Keep OpenGL fallback.
                    preferredRenderer = "VULKAN_PREFERRED_OPENGL_FALLBACK",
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
