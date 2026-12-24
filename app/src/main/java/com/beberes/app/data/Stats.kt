package com.beberes.app.data

import android.content.Context
import java.time.LocalDate

data class DayStat(
    val date: String,
    val count: Int,
    val bytes: Long,
    /** true bila hari tersebut berurutan dengan hari sebelumnya atau sesudahnya (punya aktivitas). */
    val consecutive: Boolean = false,
)

/** Statistik gamifikasi sederhana: item & ukuran dibereskan per hari + histori + total. */
class Stats(context: Context) {
    private val prefs = context.getSharedPreferences("stats", Context.MODE_PRIVATE)
    private fun dayKey(d: LocalDate = LocalDate.now()) = "day_$d"
    private fun dayBytesKey(d: LocalDate = LocalDate.now()) = "day_bytes_$d"

    val today: Int get() = prefs.getInt(dayKey(), 0)
    val todayBytes: Long get() = prefs.getLong(dayBytesKey(), 0L)
    val totalItems: Int get() = prefs.getInt("total_items", 0)
    val totalBytes: Long get() = prefs.getLong("total_bytes", 0L)

    /** Byte yang benar-benar bebas (setelah Trash dikosongkan / dihapus dari layar Trash). */
    val freedBytes: Long get() = prefs.getLong("freed_bytes", 0L)
    fun recordFreed(bytes: Long) = prefs.edit().putLong("freed_bytes", freedBytes + bytes).apply()

    /** Histori harian terbaru dulu, lengkap dengan ukuran & penanda hari berurutan. */
    fun history(): List<DayStat> {
        val raw = prefs.all.entries
            .filter { it.key.startsWith("day_") && !it.key.startsWith("day_bytes_") }
            .mapNotNull { (k, v) ->
                val count = (v as? Int) ?: return@mapNotNull null
                if (count <= 0) return@mapNotNull null
                val dateStr = k.removePrefix("day_")
                val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@mapNotNull null
                val bytes = prefs.getLong("day_bytes_$dateStr", 0L)
                Triple(date, count, bytes)
            }
            .sortedByDescending { it.first }

        val activeDates = raw.map { it.first }.toSet()
        return raw.map { (date, count, bytes) ->
            val hasNeighbor = activeDates.contains(date.minusDays(1)) || activeDates.contains(date.plusDays(1))
            DayStat(date = date.toString(), count = count, bytes = bytes, consecutive = hasNeighbor)
        }
    }

    fun record(items: List<MediaItemEntity>) = add(items.size, items.sumOf { it.size })
    fun undo(items: List<MediaItemEntity>) = add(-items.size, -items.sumOf { it.size })

    private fun add(n: Int, bytes: Long) {
        prefs.edit()
            .putInt(dayKey(), (today + n).coerceAtLeast(0))
            .putLong(dayBytesKey(), (todayBytes + bytes).coerceAtLeast(0L))
            .putInt("total_items", (totalItems + n).coerceAtLeast(0))
            .putLong("total_bytes", (totalBytes + bytes).coerceAtLeast(0L))
            .apply()
    }
}
