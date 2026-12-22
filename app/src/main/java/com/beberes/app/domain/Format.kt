package com.beberes.app.domain

import java.util.Locale

/** Format ukuran file: 1536 -> "1.5 KB". Murni Kotlin supaya bisa di-unit-test tanpa Android. */
fun formatSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val units = arrayOf("KB", "MB", "GB", "TB")
    var value = bytes / 1024.0
    var i = 0
    while (value >= 1024 && i < units.lastIndex) {
        value /= 1024.0
        i++
    }
    return String.format(Locale.US, "%.1f %s", value, units[i])
}
