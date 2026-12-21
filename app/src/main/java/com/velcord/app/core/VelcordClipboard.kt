package com.velcord.app.core

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

/** Clipboard helper independent of Discord-specific application singletons. */
object VelcordClipboard {
    fun copy(context: Context, text: String): Boolean {
        if (text.isEmpty()) return false
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("", text))
        return true
    }
}
