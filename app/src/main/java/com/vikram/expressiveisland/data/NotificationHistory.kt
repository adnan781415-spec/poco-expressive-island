package com.vikram.expressiveisland.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Small, local-only notification history. Retains at most 100 text entries. */
object NotificationHistory {
    private const val PREFS = "notification_history"
    private const val ITEMS = "items"
    private const val LIMIT = 100

    @Synchronized
    fun add(context: Context, packageName: String, title: String?, text: String?, time: Long) {
        if (title.isNullOrBlank() && text.isNullOrBlank()) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = runCatching { JSONArray(prefs.getString(ITEMS, "[]")) }.getOrDefault(JSONArray())
        val entries = buildList {
            for (i in 0 until old.length()) old.optJSONObject(i)?.let(::add)
        }
        val item = JSONObject().put("package", packageName).put("title", title ?: "")
            .put("text", text ?: "").put("time", time)
        prefs.edit().putString(ITEMS, JSONArray().apply {
            put(item)
            entries.take(LIMIT - 1).forEach(::put)
        }.toString()).apply()
    }

    fun read(context: Context): List<JSONObject> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(ITEMS, "[]")
        val array = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        return (0 until array.length()).mapNotNull { array.optJSONObject(it) }
    }

    fun clear(context: Context) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(ITEMS).apply() }
}
