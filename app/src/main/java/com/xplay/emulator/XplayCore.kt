package com.xplay.emulator

import android.net.Uri
import android.view.Surface

/**
 * Single in-process contract used by the XPLAY host for every console.
 * Implementations must forward to a real native core through JNI.
 */
interface XplayCore {
    val platform: XplayDeviceProfile.Platform
    val isLoaded: Boolean

    /** Called whenever the host creates or resizes its single gameplay surface. */
    fun attachSurface(surface: Surface, width: Int, height: Int): CoreResult =
        CoreResult.Unsupported("Este motor todavía no implementa la conexión de superficie.")

    /** Called before the host releases or transfers its gameplay surface. */
    fun detachSurface(): CoreResult = CoreResult.Success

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

/** Runtime registry. A console is available only when its native adapter is loaded. */
class XplayCoreRegistry {
    private val cores = mutableMapOf<XplayDeviceProfile.Platform, XplayCore>()

    fun register(core: XplayCore) {
        val previous = cores.put(core.platform, core)
        if (previous !== core) previous?.close()
    }

    fun get(platform: XplayDeviceProfile.Platform): XplayCore? = cores[platform]

    fun availablePlatforms(): Set<XplayDeviceProfile.Platform> =
        cores.filterValues { it.isLoaded }.keys

    fun unregister(platform: XplayDeviceProfile.Platform) {
        cores.remove(platform)?.close()
    }

    fun closeAll() {
        cores.values.toList().forEach { it.close() }
        cores.clear()
    }
}
