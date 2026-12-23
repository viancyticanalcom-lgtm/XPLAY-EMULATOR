package com.xplay.emulator

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = Color.rgb(7, 10, 23)
    private val panel = Color.rgb(16, 23, 43)
    private val cyan = Color.rgb(0, 195, 255)
    private val purple = Color.rgb(185, 75, 255)
    private val pink = Color.rgb(255, 55, 160)
    private val muted = Color.rgb(165, 184, 210)
    private var selectedPlatform = "PSP"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        setContentView(buildHome())
    }

    private fun buildHome(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(8, 13, 35), Color.rgb(21, 12, 42), Color.rgb(5, 15, 31)))
        }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(text("XPLAY", 27f, Color.WHITE, true))
        header.addView(text("  EMULATOR", 18f, cyan, true))
        header.addView(space(), LinearLayout.LayoutParams(0, 1, 1f))
        header.addView(text("JUEGA  •  EXPLORA  •  DISFRUTA", 10f, muted, true))
        root.addView(header)

        val tabs = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        }
        listOf("PSP", "PS2", "PS3", "TODOS").forEach { platform ->
            val color = when (platform) { "PSP" -> cyan; "PS2" -> purple; "PS3" -> pink; else -> Color.WHITE }
            val tab = text(platform, 15f, if (selectedPlatform == platform) Color.WHITE else muted, true)
            tab.gravity = Gravity.CENTER
            tab.background = rounded(if (selectedPlatform == platform) color.withAlpha(55) else panel,
                color, 2)
            tab.setPadding(dp(22), dp(9), dp(22), dp(9))
            tab.setOnClickListener {
                selectedPlatform = platform
                setContentView(buildHome())
            }
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42))
            lp.marginEnd = dp(8)
            tabs.addView(tab, lp)
        }
        root.addView(tabs)

        val body = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        left.addView(text(if (selectedPlatform == "TODOS") "MIS JUEGOS  •  TODAS LAS CONSOLAS" else "MIS JUEGOS  •  $selectedPlatform", 17f, Color.WHITE, true))
        left.addView(text("Tu biblioteca aparecerá aquí al cargar tus juegos", 11f, muted, false))
        val gameStrip = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val games = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(10), dp(8), dp(10))
        }
        val samples = listOf("GOD OF WAR", "CRISIS CORE", "MONSTER HUNTER", "TEKKEN 6")
        samples.forEachIndexed { index, name ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = rounded(panel, if (index == 0) cyan else purple, 1)
                setPadding(dp(10), dp(18), dp(10), dp(18))
            }
            card.addView(text("✦", 25f, if (index == 0) cyan else purple, true))
            card.addView(text(name, 12f, Color.WHITE, true).apply { gravity = Gravity.CENTER })
            card.addView(text(selectedPlatform, 10f, cyan, true))
            val lp = LinearLayout.LayoutParams(dp(132), dp(124))
            lp.marginEnd = dp(9)
            games.addView(card, lp)
        }
        gameStrip.addView(games)
        left.addView(gameStrip)
        left.addView(text("Selecciona un juego para ver su ficha, ajustes y compatibilidad.", 10f, muted, false))
        left.addView(text("CONTROLES DIGITALES", 15f, Color.WHITE, true).apply { setPadding(0, dp(12), 0, dp(6)) })
        left.addView(text("Los HUD se cargarán automáticamente según la consola del juego.", 11f, muted, false))
        body.addView(left, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.55f))

        val right = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }
        right.addView(text("HUD GAMER  •  VISTA PREVIA", 14f, cyan, true))
        val ps2Profile = XplayDeviceProfile.detect(this, XplayDeviceProfile.Platform.PS2)
        val pspProfile = XplayDeviceProfile.detect(this, XplayDeviceProfile.Platform.PSP)
        right.addView(text(
            "PERFIL XPLAY  •  PS2 " + ps2Profile.performanceMode + " / " + ps2Profile.internalResolutionScale + "x  •  PSP " + pspProfile.performanceMode + " / " + pspProfile.internalResolutionScale + "x  •  AUDIO SINCRONIZADO",
            9f, muted, true
        ))
        right.addView(hudPanel("PSP", "D-PAD", "STICK", "△   □   ○   ✕", "L                 R", cyan))
        right.addView(hudPanel("PS2", "D-PAD", "STICK L     STICK R", "△   □   ○   ✕", "L1  L2       R2  R1", purple))
        right.addView(hudPanel("PS3", "D-PAD", "STICK L     STICK R", "△   □   ○   ✕", "L1  L2   PS   R2  R1", pink))
        body.addView(right, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        root.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val footer = text("XPLAY  •  Biblioteca local   |   Ajustes   |   Personalizar HUD", 11f, muted, false)
        footer.gravity = Gravity.CENTER
        footer.setPadding(0, dp(8), 0, 0)
        root.addView(footer)
        return root
    }

    private fun hudPanel(title: String, dpad: String, sticks: String, face: String, shoulders: String, color: Int): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.rgb(12, 20, 39), color, 2)
            setPadding(dp(9), dp(5), dp(9), dp(5))
        }
        card.addView(text(title, 12f, color, true))
        val line = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        line.addView(text("✥", 19f, Color.WHITE, true))
        line.addView(space(), LinearLayout.LayoutParams(0, 1, 1f))
        line.addView(text("◉", 19f, color, true))
        line.addView(space(), LinearLayout.LayoutParams(0, 1, 1f))
        line.addView(text("△  □\n○  ✕", 12f, Color.WHITE, true))
        card.addView(line)
        val details = "$dpad   •   $sticks\n$face     $shoulders"
        card.addView(text(details, 9f, muted, false))
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        lp.bottomMargin = dp(5)
        return card.also { it.layoutParams = lp }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun space() = View(this)

    private fun rounded(fill: Int, stroke: Int, width: Int) = GradientDrawable().apply {
        cornerRadius = dp(12).toFloat()
        setColor(fill)
        setStroke(dp(width), stroke)
    }

    private fun Int.withAlpha(alpha: Int): Int = (this and 0x00ffffff) or (alpha shl 24)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
