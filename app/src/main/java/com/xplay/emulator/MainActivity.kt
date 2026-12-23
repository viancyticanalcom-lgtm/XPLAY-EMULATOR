package com.xplay.emulator

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val backgroundColorValue = Color.rgb(12, 16, 25)
    private val panel = Color.rgb(24, 31, 45)
    private val accent = Color.rgb(55, 211, 190)
    private val muted = Color.rgb(165, 178, 196)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColorValue
        window.navigationBarColor = backgroundColorValue

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(18), dp(24), dp(18))
            setBackgroundColor(backgroundColorValue)
        }
        content.addView(label("XPLAY", 32f, Color.WHITE, true))
        content.addView(label("EMULATOR  •  ONE APP, THREE GENERATIONS", 12f, accent, true))
        content.addView(label("Tu biblioteca de juegos, en un solo lugar.", 16f, muted, false).apply {
            setPadding(0, dp(12), 0, dp(16))
        })

        val cards = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        cards.addView(platformCard("PSP", "PRIMER OBJETIVO", "Preparación del núcleo y pruebas ARM64.", "En preparación"))
        cards.addView(platformCard("PS2", "SEGUNDA ETAPA", "Integración sujeta a auditoría técnica y de licencia.", "Pendiente"))
        cards.addView(platformCard("PS3", "EXPERIMENTAL", "Requisitos elevados. Compatibilidad no garantizada.", "Investigación"))
        val scroll = ScrollView(this).apply { addView(cards) }
        content.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        content.addView(label("Versión 0.1.0 • Base Android", 11f, muted, false))
        setContentView(content)
    }

    private fun platformCard(title: String, tag: String, description: String, status: String) =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(14))
            setBackgroundColor(panel)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
            addView(label(title, 23f, Color.WHITE, true))
            addView(label(tag, 10f, accent, true))
            addView(label(description, 13f, muted, false))
            addView(label(status, 12f, Color.WHITE, true))
        }

    private fun label(text: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.START
            setPadding(0, dp(3), 0, dp(3))
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
