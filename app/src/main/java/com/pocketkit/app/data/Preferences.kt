package com.pocketkit.app.data

import android.content.Context

/** Tiny local-only preference store. Nothing ever leaves the device. */
object ToolPrefs {
    private const val NAME = "pocketkit_prefs"
    private const val FAVORITES = "favorites"
    private const val RECENT = "recent"

    private fun prefs(context: Context) =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun favorites(context: Context): Set<String> =
        prefs(context).getStringSet(FAVORITES, emptySet()) ?: emptySet()

    fun toggleFavorite(context: Context, id: String): Boolean {
        val current = favorites(context).toMutableSet()
        val added = current.add(id)
        if (!added) current.remove(id)
        prefs(context).edit().putStringSet(FAVORITES, current).apply()
        return added
    }

    fun isFavorite(context: Context, id: String): Boolean = id in favorites(context)

    fun recent(context: Context): List<String> =
        prefs(context).getString(RECENT, "").orEmpty()
            .split(",").filter { it.isNotBlank() && it in TOOL_BY_ID }

    fun recordUse(context: Context, id: String) {
        val list = recent(context).toMutableList()
        list.remove(id)
        list.add(0, id)
        prefs(context).edit().putString(RECENT, list.take(12).joinToString(",")).apply()
    }

    fun clearRecent(context: Context) {
        prefs(context).edit().remove(RECENT).apply()
    }
}
