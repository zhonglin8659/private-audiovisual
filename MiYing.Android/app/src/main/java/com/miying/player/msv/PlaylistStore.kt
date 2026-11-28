package com.miying.player.msv

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class PlaylistRecord(
    val uri: String,
    val name: String,
    val kind: String,
    val encryptedName: String,
)

class PlaylistStore(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences("miying_playlist", Context.MODE_PRIVATE)

    fun load(): List<PlaylistRecord> {
        val raw = preferences.getString("items", null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val value = array.getJSONObject(index)
                PlaylistRecord(
                    uri = value.optString("uri"),
                    name = value.optString("name"),
                    kind = value.optString("kind", "video"),
                    encryptedName = value.optString("encryptedName"),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(items: List<PlaylistRecord>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("uri", item.uri)
                    .put("name", item.name)
                    .put("kind", item.kind)
                    .put("encryptedName", item.encryptedName),
            )
        }
        preferences.edit().putString("items", array.toString()).apply()
    }

    fun clear() {
        preferences.edit().remove("items").apply()
    }
}
