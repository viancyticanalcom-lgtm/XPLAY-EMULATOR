package com.xplay.emulator

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(7, 10, 23)
    private val panel = Color.rgb(16, 23, 43)
    private val cyan = Color.rgb(0, 195, 255)
    private val purple = Color.rgb(185, 75, 255)
    private val pink = Color.rgb(255, 55, 160)
    private val muted = Color.rgb(165, 184, 210)
    private var selectedPlatform = "PSP"
    private lateinit var library: GameLibraryStore
    private var selectedGame: XplayGameEntry? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        library = GameLibraryStore(this)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        setContentView(buildHome())
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_IMPORT || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        runCatching { contentResolver.takePersistableUriPermission(uri, flags) }
        val added = library.add(uri, selectedPlatform)
        if (added == null) {
            Toast.makeText(this, "No se pudo leer el archivo seleccionado.", Toast.LENGTH_LONG).show()
        } else {
            selectedGame = added
            Toast.makeText(this, "Añadido a la biblioteca: ${added.title}", Toast.LENGTH_SHORT).show()
        }
        setContentView(buildHome())
    }

    private fun importGame(platform: String) {
        selectedPlatform = platform
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/octet-stream", "application/x-cd-image", "application/zip"))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_IMPORT)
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
            tab.background = rounded(if (selectedPlatform == platform) color.withAlpha(55) else panel, color, 2)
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
        val visibleGames = library.games().filter {
            selectedPlatform == "TODOS" || it.platform == selectedPlatform
        }
        left.addView(text(
            if (selectedPlatform == "TODOS") "MI BIBLIOTECA" else "MIS JUEGOS  •  $selectedPlatform",
            17f, Color.WHITE, true
        ))
        left.addView(text("Tus archivos permanecen en el almacenamiento que elegiste.", 11f, muted, false))

        val importRow = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, dp(4))
        }
        if (selectedPlatform == "TODOS" || selectedPlatform == "PSP") {
            importRow.addView(actionText("+ AÑADIR PSP", cyan) { importGame("PSP") })
        }
        if (selectedPlatform == "TODOS" || selectedPlatform == "PS2") {
            val button = actionText("+ AÑADIR PS2", purple) { importGame("PS2") }
            (button.layoutParams as? LinearLayout.LayoutParams)?.marginStart = dp(8)
            importRow.addView(button)
        }
        left.addView(importRow)

        val gameStrip = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val games = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), dp(8), dp(8))
        }
        if (visibleGames.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = rounded(panel, muted.withAlpha(100), 1)
                setPadding(dp(18), dp(16), dp(18), dp(16))
            }
            empty.addView(text("＋", 28f, cyan, true))
            empty.addView(text("AÚN NO HAY JUEGOS", 12f, Color.WHITE, true))
            empty.addView(text("Añade tus archivos PSP o PS2.", 10f, muted, false))
            games.addView(empty, LinearLayout.LayoutParams(dp(230), dp(126)))
        } else {
            visibleGames.forEach { game ->
                val accent = if (game.platform == "PSP") cyan else purple
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    background = rounded(panel, accent, 1)
                    setPadding(dp(10), dp(12), dp(10), dp(12))
                }
                card.addView(text(if (game.platform == "PSP") "◈ PSP" else "◉ PS2", 12f, accent, true))
                card.addView(text(game.title, 11f, Color.WHITE, true).apply { gravity = Gravity.CENTER })
                card.addView(text("ARCHIVO AÑADIDO", 9f, muted, false))
                card.setOnClickListener {
                    selectedGame = game
                    Toast.makeText(this, "Archivo guardado. El puente de emulación aún está en integración.", Toast.LENGTH_LONG).show()
                }
                val lp = LinearLayout.LayoutParams(dp(150), dp(126))
                lp.marginEnd = dp(9)
                games.addView(card, lp)
            }
        }
        gameStrip.addView(games)
        left.addView(gameStrip)
        left.addView(text(
            "La biblioteca ya guarda tus selecciones. La ejecución de juegos se habilitará cuando los motores estén conectados al host.",
            10f, muted, false
        ))
        body.addView(left, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.55f))

        val right = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }
        right.addView(text("ESTADO DE LOS MOTORES", 14f, cyan, true))
        right.addView(engineStatus("PSP  •  PPSSPP", "Compilación Android validada", cyan))
        right.addView(engineStatus("PS2  •  ARMSX2", "Compilación Android validada", purple))
        right.addView(engineStatus("XPLAY HOST", "Compilación Android validada", Color.WHITE))
        right.addView(text("SIGUIENTE FASE", 12f, Color.WHITE, true).apply { setPadding(0, dp(8), 0, dp(4)) })
        right.addView(text(
            "Conectar ciclo de vida, superficie gráfica, audio, almacenamiento e input de cada motor mediante JNI.",
            10f, muted, false
        ))
        right.addView(text(
            "PS3 permanece experimental y desactivado.",
            10f, pink, true
        ))
        body.addView(right, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        root.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val footer = text("XPLAY  •  Biblioteca local   |   Ajustes   |   Personalizar HUD", 11f, muted, false)
        footer.gravity = Gravity.CENTER
        footer.setPadding(0, dp(8), 0, 0)
        root.addView(footer)
        return root
    }

    private fun engineStatus(title: String, detail: String, accent: Int): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.rgb(12, 20, 39), accent, 1)
            setPadding(dp(9), dp(7), dp(9), dp(7))
        }
        card.addView(text(title, 12f, accent, true))
        card.addView(text(detail, 10f, muted, false))
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = dp(6)
        card.layoutParams = lp
        return card
    }

    private fun actionText(label: String, accent: Int, action: () -> Unit): TextView =
        text(label, 10f, Color.WHITE, true).apply {
            background = rounded(accent.withAlpha(45), accent, 1)
            setPadding(dp(12), dp(9), dp(12), dp(9))
            setOnClickListener { action() }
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

    companion object {
        private const val REQUEST_IMPORT = 4102
    }
}
