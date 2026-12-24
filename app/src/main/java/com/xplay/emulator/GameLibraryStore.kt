package com.xplay.emulator

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject

data class XplayGameEntry(
    val uri: String,
    val title: String,
    val platform: String
)

/**
 * Small offline-first SAF library.
 * Only stores user-selected document URIs and display names; it never copies ROM data.
 */
class GameLibraryStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("xplay_library", Context.MODE_PRIVATE)

    fun games(): List<XplayGameEntry> {
        val raw = preferences.getString(KEY_GAMES, "[]") ?: "[]"
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.optJSONObject(index) ?: continue
                    val uri = item.optString("uri")
                    val title = item.optString("title")
                    val platform = item.optString("platform")
                    if (uri.isNotBlank() && title.isNotBlank() && platform in SUPPORTED_PLATFORMS) {
                        add(XplayGameEntry(uri, title, platform))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun add(uri: Uri, platform: String): XplayGameEntry? {
        if (platform !in SUPPORTED_PLATFORMS) return null
        val title = queryDisplayName(uri) ?: uri.lastPathSegment?.substringAfterLast('/') ?: return null
        val entry = XplayGameEntry(uri.toString(), title, platform)
        val updated = games().filterNot { it.uri == entry.uri } + entry
        save(updated)
        return entry
    }

    fun remove(uri: String) {
        save(games().filterNot { it.uri == uri })
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index) else null
                } else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun save(entries: List<XplayGameEntry>) {
        val json = JSONArray()
        entries.forEach { entry ->
            json.put(JSONObject().apply {
                put("uri", entry.uri)
                put("title", entry.title)
                put("platform", entry.platform)
            })
        }
        preferences.edit().putString(KEY_GAMES, json.toString()).apply()
    }

    companion object {
        private const val KEY_GAMES = "games"
        private val SUPPORTED_PLATFORMS = setOf("PSP", "PS2")
    }
}
