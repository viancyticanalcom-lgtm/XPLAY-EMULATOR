package com.xplay.emulator

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.MotionEvent
import android.view.View

/**
 * Camera input building block for the future emulator-core adapter.
 * Touch deltas and gyro rates are emitted separately so a game profile can
 * choose touch-look, gyro-look, or a calibrated blend.
 */
class CameraInputController(
    context: Context,
    private val onLookDelta: (yaw: Float, pitch: Float, source: Source) -> Unit
) : SensorEventListener {
    enum class Source { TOUCH, GYROSCOPE }

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val gyro: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private var previousX = 0f
    private var previousY = 0f
    private var activePointer = MotionEvent.INVALID_POINTER_ID

    var touchSensitivity: Float = 1.0f
    var gyroSensitivity: Float = 1.0f
    var invertX: Boolean = false
    var invertY: Boolean = false
    var gyroEnabled: Boolean = false
    var smoothing: Float = 0.22f

    private var smoothYaw = 0f
    private var smoothPitch = 0f

    /** Attach this listener to a transparent right-side camera touch zone. */
    val touchLookListener = View.OnTouchListener { _, event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activePointer = event.getPointerId(0)
                previousX = event.x
                previousY = event.y
                true
            }
            MotionEvent.ACTION_MOVE -> {
                val index = event.findPointerIndex(activePointer)
                if (index >= 0) {
                    val dx = event.getX(index) - previousX
                    val dy = event.getY(index) - previousY
                    previousX = event.getX(index)
                    previousY = event.getY(index)
                    val xSign = if (invertX) -1f else 1f
                    val ySign = if (invertY) -1f else 1f
                    onLookDelta(dx * touchSensitivity * xSign, dy * touchSensitivity * ySign, Source.TOUCH)
                }
                true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> {
                if (event.actionMasked == MotionEvent.ACTION_POINTER_UP &&
                    event.getPointerId(event.actionIndex) != activePointer) return@OnTouchListener true
                activePointer = MotionEvent.INVALID_POINTER_ID
                true
            }
            else -> false
        }
    }

    fun startGyroscope(): Boolean {
        val sensor = gyro ?: return false
        gyroEnabled = true
        return sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stopGyroscope() {
        sensorManager.unregisterListener(this)
        gyroEnabled = false
    }

    fun hasGyroscope(): Boolean = gyro != null

    override fun onSensorChanged(event: SensorEvent) {
        if (!gyroEnabled || event.sensor.type != Sensor.TYPE_GYROSCOPE) return
        val factor = gyroSensitivity * smoothing.coerceIn(0.01f, 1f)
        val yaw = event.values[1] * factor * if (invertX) -1f else 1f
        val pitch = event.values[0] * factor * if (invertY) -1f else 1f
        smoothYaw = smoothYaw * (1f - smoothing) + yaw * smoothing
        smoothPitch = smoothPitch * (1f - smoothing) + pitch * smoothing
        onLookDelta(smoothYaw, smoothPitch, Source.GYROSCOPE)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
