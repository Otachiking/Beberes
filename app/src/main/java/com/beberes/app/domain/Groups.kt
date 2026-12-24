package com.beberes.app.domain

import java.time.ZonedDateTime

enum class GroupSection(val label: String) {
    RECOMMENDED("Rekomendasi"),
    SOURCE("Sumber folder"),
    ALL("Semua media & file"),
}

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
    val section: GroupSection = GroupSection.RECOMMENDED,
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
        "duplicates", "Duplikat exact", listOf("image", "video", "audio", "file"),
        extraWhere = "id IN (SELECT id FROM dup_hash WHERE hash IN " +
            "(SELECT hash FROM dup_hash GROUP BY hash HAVING COUNT(*) > 1) " +
            "AND id NOT IN (SELECT MIN(id) FROM dup_hash GROUP BY hash))",
        reason = "Salinan identik dari file lain",
        section = GroupSection.RECOMMENDED,
    ),
    GroupSpec(
        "near_dup", "Foto mirip", listOf("image"),
        extraWhere = "id IN (SELECT id FROM near_dup WHERE isKeeper = 0)",
        reason = "Mirip dengan foto lain yang lebih tajam",
        section = GroupSection.RECOMMENDED,
    ),
    GroupSpec("screenshots", "Screenshot", listOf("image"), extraWhere = SCREENSHOT_SQL, reason = "Screenshot", section = GroupSection.SOURCE),
    GroupSpec(
        "screenrec", "Rekam layar", listOf("video"),
        extraWhere = "folder LIKE '%Screenrecord%' OR folder LIKE '%Screen record%' OR name LIKE 'Screenrecord%' OR name LIKE 'Screen_Recording%'",
        reason = "Rekaman layar",
        section = GroupSection.RECOMMENDED,
    ),
    GroupSpec(
        "blurry", "Foto buram", listOf("image"),
        extraWhere = "id IN (SELECT id FROM analysis WHERE blur < $blurThreshold) AND NOT ($SCREENSHOT_SQL)",
        reason = "Terdeteksi buram (kurang tajam)",
        section = GroupSection.RECOMMENDED,
    ),
    GroupSpec(
        "dark", "Foto terlalu gelap", listOf("image"),
        extraWhere = "id IN (SELECT id FROM analysis WHERE brightness < $darkThreshold) AND NOT ($SCREENSHOT_SQL)",
        reason = "Terdeteksi terlalu gelap",
        section = GroupSection.RECOMMENDED,
    ),
    GroupSpec("big_video", "Video besar (>20 MB)", listOf("video"), minSize = 20 * MB, reason = "Video berukuran besar", section = GroupSection.RECOMMENDED),
    GroupSpec("big_any", "File besar (>15 MB)", listOf("image", "video", "audio", "file"), minSize = 15 * MB, reason = "File berukuran besar", section = GroupSection.RECOMMENDED),
    GroupSpec(
        "documents", "Dokumen (PDF/Office)", listOf("file"),
        extraWhere = "name LIKE '%.pdf' OR name LIKE '%.doc' OR name LIKE '%.docx' OR name LIKE '%.xls' OR name LIKE '%.xlsx' OR name LIKE '%.ppt' OR name LIKE '%.pptx' OR name LIKE '%.txt'",
        reason = "Dokumen",
        section = GroupSection.SOURCE,
    ),
    GroupSpec(
        "archives", "Arsip & APK (.zip/.apk)", listOf("file"),
        extraWhere = "name LIKE '%.zip' OR name LIKE '%.rar' OR name LIKE '%.7z' OR name LIKE '%.tar' OR name LIKE '%.gz' OR name LIKE '%.apk'",
        reason = "File arsip / installer APK",
        section = GroupSection.RECOMMENDED,
    ),

    GroupSpec("whatsapp", "WhatsApp", listOf("image", "video", "audio", "file"), "%WhatsApp%", reason = "Media WhatsApp", section = GroupSection.SOURCE),
    GroupSpec("camera", "Kamera", listOf("image", "video"), "DCIM/Camera%", section = GroupSection.SOURCE),
    GroupSpec("download", "Download", listOf("image", "video", "audio", "file"), "Download%", section = GroupSection.SOURCE),

    GroupSpec("all_media", "Semua media", listOf("image", "video", "audio", "file"), section = GroupSection.ALL),
    GroupSpec("all_image", "Semua gambar", listOf("image"), section = GroupSection.ALL),
    GroupSpec("all_video", "Semua video", listOf("video"), section = GroupSection.ALL),
    GroupSpec("all_audio", "Semua audio", listOf("audio"), section = GroupSection.ALL),
    GroupSpec("all_files", "Semua dokumen & file lain", listOf("file"), section = GroupSection.ALL),
)

/** Urutan prioritas untuk sesi "Beresin 5 menit" (yang paling pasti sampah dulu). */
val QuickSessionOrder = listOf("duplicates", "near_dup", "screenrec", "screenshots", "blurry", "dark", "big_video")
const val QUICK_SESSION_SIZE = 40

enum class DupScope(val label: String, val types: List<String>) {
    ALL("Semua", listOf("image", "video", "audio", "file")),
    IMAGE_VIDEO("Gambar & Video", listOf("image", "video")),
    AUDIO("Audio & VN", listOf("audio")),
    FILES("Dokumen & File", listOf("file")),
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
