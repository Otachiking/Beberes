package com.beberes.app.domain

import java.time.ZonedDateTime

/** Definisi satu "Kartu Keputusan". Murni data, dipakai untuk query Room. */
data class GroupSpec(
    val id: String,
    val title: String,
    val types: List<String>,
    val folderLike: String = "%",
    val minSize: Long = 0,
    /** Kondisi SQL tambahan (konstanta internal, bukan input user). */
    val extraWhere: String? = null,
    /** Alasan singkat kenapa item ini disarankan dihapus. */
    val reason: String = "",
)

private const val MB = 1024L * 1024

const val SCREENSHOT_SQL =
    "folder LIKE '%Screenshot%' OR name LIKE 'Screenshot%' OR name LIKE 'Screen_Shot%' OR name LIKE 'Screen Shot%'"

val DefaultGroups = defaultGroups()

fun defaultGroups(
    blurThreshold: Double = BLUR_THRESHOLD,
    darkThreshold: Double = DARK_THRESHOLD,
): List<GroupSpec> = listOf(
    GroupSpec(
        "duplicates", "Duplikat exact (salinan, aslinya dipertahankan)", listOf("image", "video", "audio"),
        extraWhere = "id IN (SELECT id FROM dup_hash WHERE hash IN " +
            "(SELECT hash FROM dup_hash GROUP BY hash HAVING COUNT(*) > 1) " +
            "AND id NOT IN (SELECT MIN(id) FROM dup_hash GROUP BY hash))",
        reason = "Salinan identik dari file lain",
    ),
    GroupSpec(
        "near_dup", "Foto mirip (terbaik dipertahankan)", listOf("image"),
        extraWhere = "id IN (SELECT id FROM near_dup WHERE isKeeper = 0)",
        reason = "Mirip dengan foto lain yang lebih tajam",
    ),
    GroupSpec("screenshots", "Screenshot", listOf("image"), extraWhere = SCREENSHOT_SQL, reason = "Screenshot"),
    GroupSpec(
        "screenrec", "Rekam layar", listOf("video"),
        extraWhere = "folder LIKE '%Screenrecord%' OR folder LIKE '%Screen record%' OR name LIKE 'Screenrecord%' OR name LIKE 'Screen_Recording%'",
        reason = "Rekaman layar",
    ),
    GroupSpec(
        "blurry", "Foto buram", listOf("image"),
        extraWhere = "id IN (SELECT id FROM analysis WHERE blur < $blurThreshold) AND NOT ($SCREENSHOT_SQL)",
        reason = "Terdeteksi buram (kurang tajam)",
    ),
    GroupSpec(
        "dark", "Foto terlalu gelap", listOf("image"),
        extraWhere = "id IN (SELECT id FROM analysis WHERE brightness < $darkThreshold) AND NOT ($SCREENSHOT_SQL)",
        reason = "Terdeteksi terlalu gelap",
    ),
    GroupSpec("whatsapp", "WhatsApp", listOf("image", "video", "audio"), "%WhatsApp%", reason = "Media WhatsApp"),
    GroupSpec("camera", "Kamera", listOf("image", "video"), "DCIM/Camera%"),
    GroupSpec("download", "Download", listOf("image", "video", "audio"), "Download%"),
    GroupSpec("big_video", "Video besar (>150 MB)", listOf("video"), minSize = 150 * MB, reason = "Video berukuran besar"),
    GroupSpec(
        "high_bitrate_video", "Video boros ukuran (>20 Mbps)", listOf("video"),
        minSize = 20 * MB,
        extraWhere = "durationMs > 0 AND (size * 8000 / durationMs) > 20000000",
        reason = "Bitrate tinggi (ukuran besar untuk durasinya)",
    ),
    GroupSpec("big_any", "File besar (>15 MB)", listOf("image", "video", "audio"), minSize = 15 * MB, reason = "File berukuran besar"),
    GroupSpec("all_image", "Semua gambar", listOf("image")),
    GroupSpec("all_video", "Semua video", listOf("video")),
    GroupSpec("all_audio", "Semua audio", listOf("audio")),
)

/** Urutan prioritas untuk sesi "Beresin 5 menit" (yang paling pasti sampah dulu). */
val QuickSessionOrder = listOf("duplicates", "near_dup", "screenrec", "screenshots", "blurry", "dark", "high_bitrate_video", "big_video")
const val QUICK_SESSION_SIZE = 40

enum class DupScope(val label: String, val types: List<String>) {
    IMAGE_VIDEO("Gambar & Video (Rekomendasi)", listOf("image", "video")),
    AUDIO("Audio & Voice note", listOf("audio")),
    ALL("Semua", listOf("image", "video", "audio")),
}

enum class TimeFilter(val label: String) {
    ALL("Semua"), THIS_MONTH("Bulan ini"), LAST_3_MONTHS("3 bulan"), OLDER_THAN_1Y(">1 tahun")
}

/** Rentang [from, to) dalam epoch ms. */
fun TimeFilter.range(now: ZonedDateTime): Pair<Long, Long> = when (this) {
    TimeFilter.ALL -> 0L to Long.MAX_VALUE
    TimeFilter.THIS_MONTH ->
        now.toLocalDate().withDayOfMonth(1).atStartOfDay(now.zone).toInstant().toEpochMilli() to Long.MAX_VALUE
    TimeFilter.LAST_3_MONTHS -> now.minusMonths(3).toInstant().toEpochMilli() to Long.MAX_VALUE
    TimeFilter.OLDER_THAN_1Y -> 0L to now.minusYears(1).toInstant().toEpochMilli()
}

enum class SortField(val label: String, val column: String) {
    DATE("Tanggal", "dateTaken"),
    NAME("Nama", "name COLLATE NOCASE"),
    SIZE("Ukuran", "size"),
}

/** Pilihan batch; null = semua. */
val BatchOptions: List<Int?> = listOf(50, 100, 500, null)

