package com.beberes.app.ui

import android.content.ContentResolver
import android.net.Uri
import android.util.LruCache
import android.util.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Cache thumbnail ringan di memori (maks 160 bitmap 256px) supaya scrolling grid mulus
 * tanpa decode ulang dari disk terus-menerus.
 */
object ThumbCache {
    private val cache = LruCache<String, ImageBitmap>(160)

    fun get(resolver: ContentResolver, uri: String, px: Int = 256): ImageBitmap? {
        val key = "$uri@$px"
        cache.get(key)?.let { return it }
        val loaded = runCatching {
            resolver.loadThumbnail(Uri.parse(uri), Size(px, px), null).asImageBitmap()
        }.getOrNull() ?: return null
        cache.put(key, loaded)
        return loaded
    }
}
