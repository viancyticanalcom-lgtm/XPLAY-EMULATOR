package com.xplay.emulator

import android.net.Uri

/**
 * Single in-process contract used by the XPLAY host for every console.
 *
 * Implementations must live in this process and forward to the native core
 * through JNI. This interface deliberately contains no fake emulator logic.
 */
interface XplayCore {
    val platform: XplayDeviceProfile.Platform
    val isLoaded: Boolean

    fun loadGame(uri: Uri, biosDirectory: Uri? = null): CoreResult
    fun pause(): CoreResult
    fun resume(): CoreResult
    fun reset(): CoreResult
    fun setButton(buttonId: String, pressed: Boolean): CoreResult
    fun setAnalog(stick: String, x: Float, y: Float): CoreResult
    fun setPerformanceProfile(profile: XplayDeviceProfile): CoreResult
    fun close(): CoreResult
}

sealed class CoreResult {
    data object Success : CoreResult()
    data class Unsupported(val detail: String) : CoreResult()
    data class Failure(val detail: String) : CoreResult()
}

/** Runtime registry. A console becomes launchable only after a real core is registered. */
class XplayCoreRegistry {
    private val cores = mutableMapOf<XplayDeviceProfile.Platform, XplayCore>()

    fun register(core: XplayCore) {
        cores[core.platform] = core
    }

    fun get(platform: XplayDeviceProfile.Platform): XplayCore? = cores[platform]

    fun availablePlatforms(): Set<XplayDeviceProfile.Platform> =
        cores.filterValues { true }.keys

    fun unregister(platform: XplayDeviceProfile.Platform) {
        cores.remove(platform)?.close()
    }
}
