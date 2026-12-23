package com.beberes.app.data

import android.content.Context
import java.time.LocalDate

data class DayStat(val date: String, val count: Int)

/** Statistik gamifikasi sederhana (tanpa streak): item dibereskan per hari + histori + total. */
class Stats(context: Context) {
    private val prefs = context.getSharedPreferences("stats", Context.MODE_PRIVATE)
    private fun dayKey() = "day_" + LocalDate.now()

    val today: Int get() = prefs.getInt(dayKey(), 0)
    val totalItems: Int get() = prefs.getInt("total_items", 0)
    val totalBytes: Long get() = prefs.getLong("total_bytes", 0)

    /** Byte yang benar-benar bebas (setelah Trash dikosongkan permanen). */
    val freedBytes: Long get() = prefs.getLong("freed_bytes", 0)
    fun recordFreed(bytes: Long) = prefs.edit().putLong("freed_bytes", freedBytes + bytes).apply()

    /** Histori harian terbaru dulu, hanya hari dengan hitungan > 0. */
    fun history(): List<DayStat> = prefs.all.entries
        .filter { it.key.startsWith("day_") }
        .mapNotNull { (k, v) ->
            val count = (v as? Int) ?: return@mapNotNull null
            if (count > 0) DayStat(k.removePrefix("day_"), count) else null
        }
        .sortedByDescending { it.date }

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
