package com.beberes.app.data

import android.os.Environment
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Scanner opsional untuk seluruh file non-media (.pdf, .docx, .zip, .apk, dll.).
 * Membutuhkan izin MANAGE_EXTERNAL_STORAGE ("All files access").
 * Menggunakan ID negatif deterministik supaya tidak pernah bentrok dengan _ID MediaStore.
 */
class FileScanner {

    companion object {
        private val MEDIA_EXT = setOf(
            "jpg", "jpeg", "png", "webp", "gif", "heic", "heif", "bmp", "dng", "raw",
            "mp4", "mkv", "mov", "avi", "3gp", "webm", "wmv", "flv", "m4v",
            "mp3", "wav", "m4a", "aac", "ogg", "opus", "flac", "amr", "wma",
        )
        private val SKIP_DIRS = setOf("Android", ".thumbnails", ".trashed", ".Trash", "lost+found")

        fun hasAllFilesAccess(): Boolean = Environment.isExternalStorageManager()

        /** ID negatif stabil dari path file (tidak pernah 0 atau positif). */
        private fun stableId(path: String): Long {
            var h = 1125899906842597L
            for (c in path) h = 31L * h + c.code
            val pos = if (h == Long.MIN_VALUE) 1L else kotlin.math.abs(h).coerceAtLeast(1L)
            return -pos
        }
    }

    suspend fun scanNonMedia(): List<MediaItemEntity> = withContext(Dispatchers.IO) {
        if (!hasAllFilesAccess()) return@withContext emptyList()
        val root = Environment.getExternalStorageDirectory()
        val rootPath = root.absolutePath.trimEnd('/') + "/"
        val out = ArrayList<MediaItemEntity>()
        val stack = ArrayDeque<File>()
        stack.add(root)

        while (stack.isNotEmpty()) {
            val dir = stack.removeLast()
            val children = dir.listFiles() ?: continue
            for (f in children) {
                val name = f.name
                if (name.startsWith(".trashed")) continue
                if (f.isDirectory) {
                    if (dir == root && name in SKIP_DIRS) continue
                    if (name == ".thumbnails" || name == ".cache") continue
                    stack.add(f)
                } else {
                    val ext = f.extension.lowercase()
                    if (ext in MEDIA_EXT) continue
                    if (f.length() <= 0L) continue
                    val relPath = f.parentFile?.absolutePath
                        ?.removePrefix(rootPath)
                        ?.trimEnd('/')
                        ?.ifEmpty { "(root)" } ?: "(root)"
                    val mime = MimeTypeMap.getSingleton()
                        .getMimeTypeFromExtension(ext)
                        ?: "application/octet-stream"
                    val mod = f.lastModified()
                    out += MediaItemEntity(
                        id = stableId(f.absolutePath),
                        uri = f.absolutePath, // disimpan sebagai path absolut untuk type = "file"
                        type = "file",
                        name = name,
                        folder = relPath,
                        mime = mime,
                        size = f.length(),
                        width = 0,
                        height = 0,
                        durationMs = 0L,
                        dateTaken = mod,
                        dateModified = mod,
                    )
                }
            }
        }
        out
    }
}
