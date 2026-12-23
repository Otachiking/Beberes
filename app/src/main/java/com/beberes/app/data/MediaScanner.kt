package com.beberes.app.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.os.Bundle
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Membaca image/video/audio dari MediaStore (tanpa MANAGE_EXTERNAL_STORAGE). */
class MediaScanner(private val context: Context) {

    suspend fun scan(): List<MediaItemEntity> = query(trashed = false)

    /** Item yang sedang ada di Trash sistem. */
    suspend fun scanTrashed(): List<MediaItemEntity> = query(trashed = true)

    private suspend fun query(trashed: Boolean): List<MediaItemEntity> = withContext(Dispatchers.IO) {
        val uri = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.MEDIA_TYPE,
            MediaStore.Files.FileColumns.RELATIVE_PATH,
            MediaStore.Files.FileColumns.WIDTH,
            MediaStore.Files.FileColumns.HEIGHT,
            MediaStore.Files.FileColumns.DURATION,
            MediaStore.Files.FileColumns.DATE_TAKEN,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
        )
        val image = MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
        val video = MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
        val audio = MediaStore.Files.FileColumns.MEDIA_TYPE_AUDIO
        val args = Bundle().apply {
            putString(
                ContentResolver.QUERY_ARG_SQL_SELECTION,
                "${MediaStore.Files.FileColumns.MEDIA_TYPE} IN ($image,$video,$audio)"
            )
            putInt(MediaStore.QUERY_ARG_MATCH_TRASHED, if (trashed) MediaStore.MATCH_ONLY else MediaStore.MATCH_EXCLUDE)
        }

        val out = ArrayList<MediaItemEntity>()
        context.contentResolver.query(uri, projection, args, null)?.use { c ->
            val iId = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val iName = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
            val iSize = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
            val iMime = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)
            val iType = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
            val iPath = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.RELATIVE_PATH)
            val iW = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.WIDTH)
            val iH = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.HEIGHT)
            val iDur = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DURATION)
            val iTaken = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_TAKEN)
            val iMod = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED)

            while (c.moveToNext()) {
                val id = c.getLong(iId)
                val typeInt = c.getInt(iType)
                val base = when (typeInt) {
                    image -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    video -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    else -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                }
                val modified = c.getLong(iMod) * 1000L
                val taken = c.getLong(iTaken).takeIf { it > 0 } ?: modified
                out += MediaItemEntity(
                    id = id,
                    uri = ContentUris.withAppendedId(base, id).toString(),
                    type = when (typeInt) { image -> "image"; video -> "video"; else -> "audio" },
                    name = c.getString(iName) ?: "",
                    folder = (c.getString(iPath) ?: "").trimEnd('/').ifEmpty { "(root)" },
                    mime = c.getString(iMime) ?: "",
                    size = c.getLong(iSize),
                    width = c.getInt(iW),
                    height = c.getInt(iH),
                    durationMs = c.getLong(iDur),
                    dateTaken = taken,
                    dateModified = modified,
                )
            }
        }
        out
    }
}
