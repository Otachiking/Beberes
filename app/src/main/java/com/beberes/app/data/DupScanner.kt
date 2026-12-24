package com.beberes.app.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

/**
 * Duplikat exact: kandidat = file dengan size sama, lalu SHA-1 isi file.
 * Hasil di-cache di tabel dup_hash, jadi scan berikutnya hanya menghitung file baru/berubah.
 */
class DupScanner(private val context: Context, private val dao: MediaDao) {

    suspend fun run(scope: List<String>, onProgress: (done: Int, total: Int) -> Unit) = withContext(Dispatchers.IO) {
        val cached = dao.allHashes().associateBy { it.id }
        val todo = dao.dupCandidates(scope).filter {
            val c = cached[it.id]
            c == null || c.size != it.size || c.dateModified != it.dateModified
        }
        val buffer = ByteArray(64 * 1024)
        val batch = ArrayList<DupHash>()
        todo.forEachIndexed { i, item ->
            hash(item, buffer)?.let { batch += DupHash(item.id, item.size, item.dateModified, it) }
            if (batch.size >= 50) { dao.putHashes(batch.toList()); batch.clear() }
            onProgress(i + 1, todo.size)
        }
        if (batch.isNotEmpty()) dao.putHashes(batch)
        dao.pruneHashes()
    }

    private fun hash(item: MediaItemEntity, buffer: ByteArray): String? = runCatching {
        val md = MessageDigest.getInstance("SHA-1")
        val stream = if (item.type == "file") {
            java.io.File(item.uri).inputStream()
        } else {
            context.contentResolver.openInputStream(Uri.parse(item.uri))
        } ?: return null
        stream.use { s ->
            while (true) {
                val n = s.read(buffer)
                if (n < 0) break
                md.update(buffer, 0, n)
            }
        }
        md.digest().joinToString("") { "%02x".format(it) }
    }.getOrNull()
}
