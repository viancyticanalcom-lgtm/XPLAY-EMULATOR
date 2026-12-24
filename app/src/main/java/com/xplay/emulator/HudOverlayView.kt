package com.xplay.emulator

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView

/** Digital console HUD. Input is emitted as semantic button IDs for a future core adapter. */
class HudOverlayView(
    context: Context,
    private val platform: Platform,
    private val cameraInput: CameraInputController,
    private val onButton: (buttonId: String, pressed: Boolean) -> Unit
) : FrameLayout(context) {

    enum class Platform { PSP, PS2, PS3 }
    private val accent = when (platform) {
        Platform.PSP -> Color.rgb(0, 195, 255)
        Platform.PS2 -> Color.rgb(185, 75, 255)
        Platform.PS3 -> Color.rgb(255, 55, 160)
    }

    init {
        setBackgroundColor(Color.TRANSPARENT)
        // The camera zone sits behind controls. It only receives touches in empty areas.
        addView(View(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
            setOnTouchListener(cameraInput.touchLookListener)
            contentDescription = "Zona táctil para girar la cámara"
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addDpad()
        addFaceButtons()
        addShoulders()
        addSystemButtons()
        addStick("L_STICK", Gravity.BOTTOM or Gravity.LEFT, dp(142), dp(18))
        if (platform != Platform.PSP) {
            addStick("R_STICK", Gravity.BOTTOM or Gravity.RIGHT, dp(154), dp(18))
        }
    }

    private fun addDpad() {
        val group = FrameLayout(context)
        addKey(group, "↑", "DPAD_UP", Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        addKey(group, "↓", "DPAD_DOWN", Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        addKey(group, "←", "DPAD_LEFT", Gravity.CENTER_VERTICAL or Gravity.LEFT)
        addKey(group, "→", "DPAD_RIGHT", Gravity.CENTER_VERTICAL or Gravity.RIGHT)
        val lp = LayoutParams(dp(108), dp(108), Gravity.BOTTOM or Gravity.LEFT)
        lp.leftMargin = dp(18)
        lp.bottomMargin = dp(18)
        addView(group, lp)
    }

    private fun addFaceButtons() {
        val group = FrameLayout(context)
        addKey(group, "△", "TRIANGLE", Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        addKey(group, "□", "SQUARE", Gravity.CENTER_VERTICAL or Gravity.LEFT)
        addKey(group, "○", "CIRCLE", Gravity.CENTER_VERTICAL or Gravity.RIGHT)
        addKey(group, "✕", "CROSS", Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        val lp = LayoutParams(dp(118), dp(118), Gravity.BOTTOM or Gravity.RIGHT)
        lp.rightMargin = dp(18)
        lp.bottomMargin = dp(18)
        addView(group, lp)
    }

    private fun addShoulders() {
        if (platform == Platform.PSP) {
            addKey(this, "L", "L1", Gravity.TOP or Gravity.LEFT, dp(16), dp(8), dp(62), dp(34))
            addKey(this, "R", "R1", Gravity.TOP or Gravity.RIGHT, dp(16), dp(8), dp(62), dp(34))
        } else {
            addKey(this, "L2", "L2", Gravity.TOP or Gravity.LEFT, dp(16), dp(8), dp(58), dp(34))
            addKey(this, "L1", "L1", Gravity.TOP or Gravity.LEFT, dp(80), dp(8), dp(58), dp(34))
            addKey(this, "R2", "R2", Gravity.TOP or Gravity.RIGHT, dp(80), dp(8), dp(58), dp(34))
            addKey(this, "R1", "R1", Gravity.TOP or Gravity.RIGHT, dp(16), dp(8), dp(58), dp(34))
        }
    }

    private fun addSystemButtons() {
        addKey(this, "SELECT", "SELECT", Gravity.TOP or Gravity.CENTER_HORIZONTAL, dp(40), dp(8), dp(62), dp(32))
        addKey(this, "START", "START", Gravity.TOP or Gravity.CENTER_HORIZONTAL, dp(108), dp(8), dp(62), dp(32))
        if (platform == Platform.PS3) {
            addKey(this, "PS", "PS", Gravity.TOP or Gravity.CENTER_HORIZONTAL, dp(176), dp(8), dp(42), dp(32))
        }
    }

    private fun addStick(id: String, gravity: Int, horizontalMargin: Int, bottomMargin: Int) {
        val stick = TextView(context).apply {
            text = "◎"
            textSize = 32f
            this.gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = shape(Color.argb(90, 8, 17, 38), accent)
            contentDescription = "Stick virtual $id"
            setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_POINTER_DOWN -> {
                        val index = if (event.actionMasked == MotionEvent.ACTION_POINTER_DOWN) event.actionIndex else 0
                        val nx = ((event.getX(index) / width.coerceAtLeast(1)) * 2f - 1f).coerceIn(-1f, 1f)
                        val ny = ((event.getY(index) / height.coerceAtLeast(1)) * 2f - 1f).coerceIn(-1f, 1f)
                        onButton("$id:X:$nx", true)
                        onButton("$id:Y:$ny", true)
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        onButton("$id:X:0", false)
                        onButton("$id:Y:0", false)
                        true
                    }
                    else -> true
                }
            }
        }
        val lp = LayoutParams(dp(72), dp(72), gravity)
        if (gravity and Gravity.RIGHT == Gravity.RIGHT) lp.rightMargin = horizontalMargin
        else lp.leftMargin = horizontalMargin
        lp.bottomMargin = bottomMargin
        addView(stick, lp)
    }

    private fun addKey(parent: FrameLayout, label: String, id: String, gravity: Int,
                       left: Int = 0, top: Int = 0, width: Int = dp(40), height: Int = dp(40)) {
        val key = TextView(context).apply {
            text = label
            textSize = if (label.length > 2) 9f else 16f
            this.gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = shape(Color.argb(145, 12, 24, 48), accent)
            contentDescription = id
            var activePointer = MotionEvent.INVALID_POINTER_ID
            setOnTouchListener { pressedView, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                        activePointer = event.getPointerId(event.actionIndex)
                        pressedView.alpha = 1f
                        onButton(id, true)
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                        if (event.getPointerId(event.actionIndex) == activePointer) {
                            activePointer = MotionEvent.INVALID_POINTER_ID
                            pressedView.alpha = 0.78f
                            onButton(id, false)
                        }
                        true
                    }
                    MotionEvent.ACTION_CANCEL -> {
                        activePointer = MotionEvent.INVALID_POINTER_ID
                        pressedView.alpha = 0.78f
                        onButton(id, false)
                        true
                    }
                    else -> true
                }
            }
        }
        val lp = LayoutParams(width, height, gravity)
        lp.leftMargin = left
        lp.topMargin = top
        parent.addView(key, lp)
    }

    private fun shape(fill: Int, stroke: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(fill)
        setStroke(dp(2), stroke)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
