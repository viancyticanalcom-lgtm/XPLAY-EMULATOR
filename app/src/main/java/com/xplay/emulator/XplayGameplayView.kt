package com.xplay.emulator

import android.content.Context
import android.view.Gravity
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.FrameLayout

/**
 * Reusable single-surface gameplay container.
 *
 * The native core draws into the SurfaceView; the existing touch HUD stays
 * above it. No emulator is faked here: an unregistered core remains unavailable.
 */
class XplayGameplayView(
    context: Context,
    platform: XplayDeviceProfile.Platform,
    private val session: XplayCoreSessionController,
    private val onCameraDelta: (yaw: Float, pitch: Float) -> Unit = { _, _ -> }
) : FrameLayout(context), SurfaceHolder.Callback {

    private val renderSurface = SurfaceView(context)
    private val cameraInput = CameraInputController(context) { yaw, pitch, _ ->
        onCameraDelta(yaw, pitch)
    }

    init {
        setBackgroundColor(android.graphics.Color.BLACK)
        renderSurface.holder.addCallback(this)
        addView(renderSurface, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        val hudPlatform = when (platform) {
            XplayDeviceProfile.Platform.PSP -> HudOverlayView.Platform.PSP
            XplayDeviceProfile.Platform.PS2 -> HudOverlayView.Platform.PS2
        }
        addView(
            HudOverlayView(context, hudPlatform, cameraInput) { buttonId, pressed ->
                session.dispatchHudEvent(buttonId, pressed)
            },
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.TOP)
        )
    }

    fun enableGyroscope(enabled: Boolean): Boolean {
        if (!enabled) {
            cameraInput.stopGyroscope()
            return true
        }
        return cameraInput.startGyroscope()
    }

    fun setTouchSensitivity(value: Float) {
        cameraInput.touchSensitivity = value.coerceIn(0.1f, 5f)
    }

    fun setGyroSensitivity(value: Float) {
        cameraInput.gyroSensitivity = value.coerceIn(0.1f, 5f)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        val frame = holder.surfaceFrame
        session.onSurfaceAvailable(holder.surface, frame.width().coerceAtLeast(width), frame.height().coerceAtLeast(height))
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        session.onSurfaceSizeChanged(width, height)
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        session.onSurfaceDestroyed()
    }

    override fun onDetachedFromWindow() {
        cameraInput.stopGyroscope()
        super.onDetachedFromWindow()
    }
}
