package com.beberes.app.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Size
import com.beberes.app.domain.laplacianVariance
import com.beberes.app.domain.meanBrightness
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

/** Analisis kualitas foto (blur + kecerahan) dari thumbnail 256px. Hasil di-cache di tabel analysis. */
class QualityScanner(private val context: Context, private val dao: MediaDao) {

    suspend fun run(onProgress: (done: Int, total: Int) -> Unit) = withContext(Dispatchers.IO) {
        val todo = dao.unanalyzed()
        var done = 0
        todo.chunked(32).forEach { chunk ->
            val res = coroutineScope { chunk.map { async { analyze(it) } }.awaitAll() }
            dao.putAnalysis(res)
            done += chunk.size
            onProgress(done, todo.size)
        }
        dao.pruneAnalysis()
    }

    private fun analyze(item: MediaItemEntity): Analysis {
        // Gagal dianalisis = dianggap tajam & normal, supaya tidak pernah disarankan hapus.
        val fallback = Analysis(item.id, item.dateModified, 999.0, 128.0)
        return runCatching {
            val loaded = context.contentResolver.loadThumbnail(Uri.parse(item.uri), Size(256, 256), null)
            val bmp = if (loaded.config == Bitmap.Config.ARGB_8888) loaded else loaded.copy(Bitmap.Config.ARGB_8888, false)
            val w = bmp.width
            val h = bmp.height
            val px = IntArray(w * h)
            bmp.getPixels(px, 0, w, 0, 0, w, h)
            val gray = DoubleArray(w * h) {
                val p = px[it]
                0.299 * ((p shr 16) and 255) + 0.587 * ((p shr 8) and 255) + 0.114 * (p and 255)
            }
            Analysis(item.id, item.dateModified, laplacianVariance(gray, w, h), meanBrightness(gray))
        }.getOrDefault(fallback)
    }
}
