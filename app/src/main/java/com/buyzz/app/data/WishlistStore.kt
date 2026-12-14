package com.buyzz.app.data

import android.content.Context

object WishlistStore {
    private const val PREFS = "buyzz_wishlist"
    private const val KEY = "ids"

    fun ids(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY, emptySet()) ?: emptySet()

    fun has(context: Context, id: String): Boolean = ids(context).contains(id)

    fun toggle(context: Context, id: String): Boolean {
        val set = ids(context).toMutableSet()
        val added = if (set.contains(id)) {
            set.remove(id)
            false
        } else {
            set.add(id)
            true
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY, set).apply()
        return added
    }
}