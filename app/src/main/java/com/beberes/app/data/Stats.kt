package com.beberes.app.data

import android.content.Context
import java.time.LocalDate

/** Statistik gamifikasi sederhana (tanpa streak): item dibereskan per hari + total. */
class Stats(context: Context) {
    private val prefs = context.getSharedPreferences("stats", Context.MODE_PRIVATE)
    private fun dayKey() = "day_" + LocalDate.now()

    val today: Int get() = prefs.getInt(dayKey(), 0)
    val totalItems: Int get() = prefs.getInt("total_items", 0)
    val totalBytes: Long get() = prefs.getLong("total_bytes", 0)

    fun record(items: List<MediaItemEntity>) = add(items.size, items.sumOf { it.size })
    fun undo(items: List<MediaItemEntity>) = add(-items.size, -items.sumOf { it.size })

    private fun add(n: Int, bytes: Long) {
        prefs.edit()
            .putInt(dayKey(), (today + n).coerceAtLeast(0))
            .putInt("total_items", (totalItems + n).coerceAtLeast(0))
            .putLong("total_bytes", (totalBytes + bytes).coerceAtLeast(0))
            .apply()
    }
}
