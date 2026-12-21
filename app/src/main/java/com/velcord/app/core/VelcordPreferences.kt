package com.velcord.app.core

import android.content.Context

/** Lightweight local preferences for UI settings; no account credentials are stored here. */
class VelcordPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("velcord_preferences", Context.MODE_PRIVATE)

    var compactMode: Boolean
        get() = prefs.getBoolean("compact_mode", true)
        set(value) { prefs.edit().putBoolean("compact_mode", value).apply() }

    var language: String
        get() = prefs.getString("language", "ar") ?: "ar"
        set(value) { prefs.edit().putString("language", value).apply() }

    var accentColor: Long
        get() = prefs.getLong("accent_color", 0xFF6575E8)
        set(value) { prefs.edit().putLong("accent_color", value).apply() }
}
