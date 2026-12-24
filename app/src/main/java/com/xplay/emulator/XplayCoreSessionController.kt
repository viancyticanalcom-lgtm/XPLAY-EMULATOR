package com.xplay.emulator

import android.net.Uri
import android.view.Surface

/**
 * Owns the one gameplay surface and guarantees that at most one console core
 * receives it. All methods are intended to be called on the Android main thread.
 *
 * This is host-side lifecycle plumbing, not an emulator implementation.
 */
class XplayCoreSessionController(
    private val registry: XplayCoreRegistry
) {
    private var activeCore: XplayCore? = null
    private var activeGame: Uri? = null
    private var surface: Surface? = null
    private var surfaceWidth = 0
    private var surfaceHeight = 0
    private val heldButtons = linkedSetOf<String>()
    private val analogValues = mutableMapOf(
        "L_STICK" to floatArrayOf(0f, 0f),
        "R_STICK" to floatArrayOf(0f, 0f)
    )

    val activePlatform: XplayDeviceProfile.Platform?
        get() = activeCore?.platform

    val hasActiveSession: Boolean
        get() = activeCore != null && activeGame != null

    fun onSurfaceAvailable(newSurface: Surface, width: Int, height: Int): CoreResult {
        if (!newSurface.isValid || width <= 0 || height <= 0) {
            return CoreResult.Failure("La superficie gráfica no es válida.")
        }
        if (surface !== newSurface) {
            activeCore?.let { current ->
                current.pause()
                current.detachSurface()
            }
        }
        surface = newSurface
        surfaceWidth = width
        surfaceHeight = height
        val core = activeCore ?: return CoreResult.Success
        return core.attachSurface(newSurface, width, height)
    }

    fun onSurfaceSizeChanged(width: Int, height: Int): CoreResult {
        val currentSurface = surface ?: return CoreResult.Unsupported("La pantalla de juego todavía no está disponible.")
        return onSurfaceAvailable(currentSurface, width, height)
    }

    fun onSurfaceDestroyed(): CoreResult {
        releaseAllInputs()
        activeCore?.pause()
        val result = activeCore?.detachSurface() ?: CoreResult.Success
        surface = null
        surfaceWidth = 0
        surfaceHeight = 0
        return result
    }

    fun launch(
        platform: XplayDeviceProfile.Platform,
        gameUri: Uri,
        biosDirectory: Uri? = null,
        profile: XplayDeviceProfile
    ): CoreResult {
        val core = registry.get(platform)
            ?: return CoreResult.Unsupported("El motor $platform todavía no está integrado en XPLAY.")
        if (!core.isLoaded) {
            return CoreResult.Unsupported("El motor $platform no está cargado en esta compilación.")
        }
        val currentSurface = surface
            ?: return CoreResult.Unsupported("La pantalla de juego todavía no está preparada.")

        if (activeCore !== core) {
            stopCurrentSession()
        } else {
            releaseAllInputs()
            core.pause()
        }

        val profileResult = core.setPerformanceProfile(profile)
        if (profileResult !is CoreResult.Success) return profileResult

        val surfaceResult = core.attachSurface(currentSurface, surfaceWidth, surfaceHeight)
        if (surfaceResult !is CoreResult.Success) return surfaceResult

        val loadResult = core.loadGame(gameUri, biosDirectory)
        if (loadResult !is CoreResult.Success) {
            core.detachSurface()
            return loadResult
        }

        activeCore = core
        activeGame = gameUri
        heldButtons.clear()
        return CoreResult.Success
    }

    fun pause(): CoreResult {
        releaseAllInputs()
        return activeCore?.pause() ?: CoreResult.Unsupported("No hay una sesión activa.")
    }

    fun resume(): CoreResult {
        val core = activeCore ?: return CoreResult.Unsupported("No hay una sesión activa.")
        val currentSurface = surface
            ?: return CoreResult.Unsupported("La pantalla de juego no está disponible.")
        val attach = core.attachSurface(currentSurface, surfaceWidth, surfaceHeight)
        if (attach !is CoreResult.Success) return attach
        return core.resume()
    }

    fun reset(): CoreResult {
        releaseAllInputs()
        return activeCore?.reset() ?: CoreResult.Unsupported("No hay una sesión activa.")
    }

    /** Accepts semantic HUD button IDs and the HUD's encoded analog-axis events. */
    fun dispatchHudEvent(eventId: String, pressed: Boolean): CoreResult {
        val parts = eventId.split(':')
        if (parts.size == 3 && parts[0] in analogValues && parts[1] in setOf("X", "Y")) {
            val value = parts[2].toFloatOrNull()?.takeIf { it.isFinite() }?.coerceIn(-1f, 1f) ?: 0f
            val axes = analogValues.getValue(parts[0])
            axes[if (parts[1] == "X") 0 else 1] = value
            return setAnalog(parts[0], axes[0], axes[1])
        }
        return setButton(eventId, pressed)
    }

    fun setButton(buttonId: String, pressed: Boolean): CoreResult {
        val core = activeCore ?: return CoreResult.Unsupported("No hay una sesión activa.")
        if (pressed) heldButtons.add(buttonId) else heldButtons.remove(buttonId)
        return core.setButton(buttonId, pressed)
    }

    fun setAnalog(stick: String, x: Float, y: Float): CoreResult {
        val core = activeCore ?: return CoreResult.Unsupported("No hay una sesión activa.")
        val safeX = if (x.isFinite()) x.coerceIn(-1f, 1f) else 0f
        val safeY = if (y.isFinite()) y.coerceIn(-1f, 1f) else 0f
        return core.setAnalog(stick, safeX, safeY)
    }

    fun close(): CoreResult {
        releaseAllInputs()
        val core = activeCore ?: return CoreResult.Success
        core.pause()
        core.detachSurface()
        val result = core.close()
        activeCore = null
        activeGame = null
        return result
    }

    private fun stopCurrentSession() {
        val previous = activeCore ?: return
        releaseAllInputs()
        previous.pause()
        previous.detachSurface()
        // Keep the adapter registered and loaded so switching back to this
        // console does not try to reuse a closed native runtime.
        activeCore = null
        activeGame = null
    }

    private fun releaseAllInputs() {
        val core = activeCore
        if (core != null) {
            heldButtons.toList().forEach { button -> core.setButton(button, false) }
        }
        heldButtons.clear()
        analogValues.values.forEach { it[0] = 0f; it[1] = 0f }
        core?.setAnalog("L_STICK", 0f, 0f)
        core?.setAnalog("R_STICK", 0f, 0f)
    }
}
