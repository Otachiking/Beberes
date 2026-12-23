package com.beberes.app.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Size
import com.beberes.app.domain.NearDupCandidate
import com.beberes.app.domain.clusterNearDuplicates
import com.beberes.app.domain.computeDHash
import com.beberes.app.domain.laplacianVariance
import com.beberes.app.domain.meanBrightness
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

/**
 * Analisis kualitas foto (blur + kecerahan) + dHash untuk foto mirip dalam satu kali decode
 * thumbnail 256px. Hasil di-cache di tabel analysis & photo_hash, lalu dikelompokkan ke near_dup.
 */
class QualityScanner(private val context: Context, private val dao: MediaDao) {

    suspend fun run(maxDistance: Int, onProgress: (done: Int, total: Int) -> Unit) = withContext(Dispatchers.IO) {
        val todo = dao.unanalyzed()
        var done = 0
        todo.chunked(32).forEach { chunk ->
            val res = coroutineScope { chunk.map { async { analyze(it) } }.awaitAll() }
            dao.putAnalysis(res.map { it.first })
            dao.putPhotoHashes(res.mapNotNull { it.second })
            done += chunk.size
            onProgress(done, todo.size)
        }
        dao.pruneAnalysis()
        dao.prunePhotoHashes()
        recluster(dao, maxDistance)
    }

    companion object {
        /** Kelompokkan ulang foto mirip dari cache photo_hash tanpa decode ulang gambar. */
        suspend fun recluster(dao: MediaDao, maxDistance: Int) = withContext(Dispatchers.IO) {
            val candidates = dao.nearDupCandidates().map {
                NearDupCandidate(id = it.id, dhash = it.dhash, blur = it.blur, size = it.size)
            }
            val clustered = clusterNearDuplicates(candidates, maxDistance)
            dao.clearNearDups()
            clustered.chunked(500).forEach { chunk ->
                dao.putNearDups(chunk.map { NearDup(it.id, it.groupId, it.isKeeper) })
            }
            dao.pruneNearDups()
        }
    }

    private fun analyze(item: MediaItemEntity): Pair<Analysis, PhotoHash?> {
        // Gagal dianalisis = dianggap tajam & normal, dan tidak dimasukkan ke photo_hash.
        val fallback = Analysis(item.id, item.dateModified, 999.0, 128.0) to null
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
            val analysis = Analysis(item.id, item.dateModified, laplacianVariance(gray, w, h), meanBrightness(gray))
            val hash = PhotoHash(item.id, item.dateModified, computeDHash(gray, w, h))
            analysis to hash
        }.getOrDefault(fallback)
    }
}
