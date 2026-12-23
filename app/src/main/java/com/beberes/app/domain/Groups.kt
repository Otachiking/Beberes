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
)

private const val MB = 1024L * 1024

val DefaultGroups = listOf(
    GroupSpec(
        "duplicates", "Duplikat exact (salinan, aslinya dipertahankan)", listOf("image", "video", "audio"),
        extraWhere = "id IN (SELECT id FROM dup_hash WHERE hash IN " +
            "(SELECT hash FROM dup_hash GROUP BY hash HAVING COUNT(*) > 1) " +
            "AND id NOT IN (SELECT MIN(id) FROM dup_hash GROUP BY hash))",
    ),
    GroupSpec(
        "screenshots", "Screenshot", listOf("image"),
        extraWhere = "folder LIKE '%Screenshot%' OR name LIKE 'Screenshot%' OR name LIKE 'Screen_Shot%' OR name LIKE 'Screen Shot%'",
    ),
    GroupSpec(
        "screenrec", "Rekam layar", listOf("video"),
        extraWhere = "folder LIKE '%Screenrecord%' OR folder LIKE '%Screen record%' OR name LIKE 'Screenrecord%' OR name LIKE 'Screen_Recording%'",
    ),
    GroupSpec("whatsapp", "WhatsApp", listOf("image", "video", "audio"), "%WhatsApp%"),
    GroupSpec("camera", "Kamera", listOf("image", "video"), "DCIM/Camera%"),
    GroupSpec("download", "Download", listOf("image", "video", "audio"), "Download%"),
    GroupSpec("big_video", "Video besar (>200 MB)", listOf("video"), minSize = 200 * MB),
    GroupSpec("big_any", "File besar (>50 MB)", listOf("image", "video", "audio"), minSize = 50 * MB),
    GroupSpec("all_image", "Semua gambar", listOf("image")),
    GroupSpec("all_video", "Semua video", listOf("video")),
    GroupSpec("all_audio", "Semua audio", listOf("audio")),
)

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
