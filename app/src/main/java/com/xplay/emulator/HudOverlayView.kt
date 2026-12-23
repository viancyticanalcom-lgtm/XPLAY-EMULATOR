package com.xplay.emulator

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView

/** Touch HUD scaffold. onButton is connected to the selected core by a later adapter. */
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
        addView(View(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
            setOnTouchListener(cameraInput.touchLookListener)
            contentDescription = "Zona táctil para girar la cámara"
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addDpad()
        addFaceButtons()
        addShoulders()
        addSystemButtons()
        addStick("L_STICK", Gravity.BOTTOM or Gravity.LEFT, dp(18))
        if (platform != Platform.PSP) addStick("R_STICK", Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, dp(18))
    }

    private fun addDpad() {
        val group = FrameLayout(context)
        addKey(group, "↑", "DPAD_UP", Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        addKey(group, "↓", "DPAD_DOWN", Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        addKey(group, "←", "DPAD_LEFT", Gravity.CENTER_VERTICAL or Gravity.LEFT)
        addKey(group, "→", "DPAD_RIGHT", Gravity.CENTER_VERTICAL or Gravity.RIGHT)
        val lp = LayoutParams(dp(112), dp(112), Gravity.BOTTOM or Gravity.LEFT)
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
        val lp = LayoutParams(dp(126), dp(126), Gravity.BOTTOM or Gravity.RIGHT)
        lp.rightMargin = dp(18)
        lp.bottomMargin = dp(18)
        addView(group, lp)
    }

    private fun addShoulders() {
        addKey(this, "L1", "L1", Gravity.TOP or Gravity.LEFT, dp(12), dp(8), dp(48), dp(36))
        addKey(this, "L2", "L2", Gravity.TOP or Gravity.LEFT, dp(66), dp(8), dp(48), dp(36))
        addKey(this, "R2", "R2", Gravity.TOP or Gravity.RIGHT, dp(66), dp(8), dp(48), dp(36))
        addKey(this, "R1", "R1", Gravity.TOP or Gravity.RIGHT, dp(12), dp(8), dp(48), dp(36))
    }

    private fun addSystemButtons() {
        addKey(this, "SELECT", "SELECT", Gravity.TOP or Gravity.CENTER_HORIZONTAL, dp(62), dp(8), dp(66), dp(34))
        addKey(this, "START", "START", Gravity.TOP or Gravity.CENTER_HORIZONTAL, dp(132), dp(8), dp(66), dp(34))
        if (platform == Platform.PS3) addKey(this, "PS", "PS", Gravity.TOP or Gravity.CENTER_HORIZONTAL, dp(202), dp(8), dp(44), dp(34))
    }

    private fun addStick(id: String, gravity: Int, margin: Int) {
        val stick = TextView(context).apply {
            text = "◎"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = shape(Color.argb(90, 8, 17, 38), accent)
            contentDescription = "Stick virtual $id"
            setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                        val nx = ((event.x / width.coerceAtLeast(1)) * 2f - 1f).coerceIn(-1f, 1f)
                        val ny = ((event.y / height.coerceAtLeast(1)) * 2f - 1f).coerceIn(-1f, 1f)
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
        val lp = LayoutParams(dp(78), dp(78), gravity)
        lp.leftMargin = margin
        lp.bottomMargin = margin
        addView(stick, lp)
    }

    private fun addKey(parent: FrameLayout, label: String, id: String, gravity: Int,
                       left: Int = 0, top: Int = 0, width: Int = dp(42), height: Int = dp(42)) {
        val key = TextView(context).apply {
            text = label
            textSize = if (label.length > 2) 10f else 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = shape(Color.argb(145, 12, 24, 48), accent)
            contentDescription = id
            setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                        alpha = 1f
                        onButton(id, true)
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                        alpha = 0.72f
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
