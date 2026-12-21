package com.velcord.app.core

import android.content.Context
import java.io.File

/** Small cache utilities for Velcord, adapted as an independent implementation. */
object VelcordCache {
    fun sizeBytes(context: Context): Long = context.cacheDir.walkTopDown()
        .filter { it.isFile }
        .sumOf { it.length() }

    fun clear(context: Context): Long {
        val root = context.cacheDir
        val before = root.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        root.listFiles()?.forEach { child -> child.deleteRecursively() }
        return before
    }

    fun delete(file: File): Boolean = runCatching { !file.exists() || file.delete() }.getOrDefault(false)
}
