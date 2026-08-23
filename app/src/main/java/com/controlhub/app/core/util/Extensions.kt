package com.controlhub.app.core.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Format uptime seconds into human-readable string.
 */
fun Long.formatUptime(): String {
    val days = TimeUnit.SECONDS.toDays(this)
    val hours = TimeUnit.SECONDS.toHours(this) % 24
    val minutes = TimeUnit.SECONDS.toMinutes(this) % 60
    val seconds = this % 60

    return buildString {
        if (days > 0) append("${days}d ")
        if (hours > 0) append("${hours}h ")
        if (minutes > 0) append("${minutes}m ")
        append("${seconds}s")
    }.trim()
}

/**
 * Format bytes into human-readable size.
 */
fun Long.formatBytes(): String {
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var size = this.toDouble()
    var unitIndex = 0
    while (size >= 1024 && unitIndex < units.size - 1) {
        size /= 1024
        unitIndex++
    }
    return "%.1f %s".format(size, units[unitIndex])
}

/**
 * Format date to ISO-like string.
 */
fun Date.toIsoString(): String {
    val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    return format.format(this)
}

/**
 * Truncate string with ellipsis.
 */
fun String.truncate(maxLength: Int): String {
    return if (length > maxLength) "${take(maxLength - 1)}\u2026" else this
}

/**
 * Parse host:port string, returning pair of (host, port).
 */
fun String.parseHostPort(defaultPort: Int): Pair<String, Int> {
    val parts = split(":")
    return when {
        parts.size == 2 -> parts[0] to (parts[1].toIntOrNull() ?: defaultPort)
        else -> this to defaultPort
    }
}
