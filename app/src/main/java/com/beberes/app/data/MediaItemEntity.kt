package com.beberes.app.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import android.content.Context

@Entity(
    tableName = "media_item",
    indices = [Index("type", "dateTaken"), Index("folder"), Index("size")]
)
data class MediaItemEntity(
    @PrimaryKey val id: Long,       // MediaStore _ID
    val uri: String,
    val type: String,               // image | video | audio
    val name: String,
    val folder: String,
    val mime: String,
    val size: Long,
    val width: Int,
    val height: Int,
    val durationMs: Long,
    val dateTaken: Long,            // epoch ms
    val dateModified: Long          // epoch ms
)

data class TypeStat(val type: String, val count: Int, val totalSize: Long)
data class CountSize(val count: Int, val totalSize: Long)
data class FolderStat(val folder: String, val count: Int, val totalSize: Long)

@Dao
interface MediaDao {
    @Query("SELECT type, COUNT(*) AS count, COALESCE(SUM(size),0) AS totalSize FROM media_item GROUP BY type")
    suspend fun typeStats(): List<TypeStat>

    @Query("SELECT folder, COUNT(*) AS count, COALESCE(SUM(size),0) AS totalSize FROM media_item GROUP BY folder ORDER BY totalSize DESC LIMIT :limit")
    suspend fun topFolders(limit: Int): List<FolderStat>

    @androidx.room.RawQuery
    suspend fun stat(query: androidx.sqlite.db.SupportSQLiteQuery): CountSize

    @Query("SELECT * FROM media_item WHERE size > 0 AND size IN (SELECT size FROM media_item GROUP BY size HAVING COUNT(*) > 1)")
    suspend fun dupCandidates(): List<MediaItemEntity>

    @Query("SELECT * FROM dup_hash")
    suspend fun allHashes(): List<DupHash>

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun putHashes(list: List<DupHash>)

    @Query("DELETE FROM dup_hash WHERE id NOT IN (SELECT id FROM media_item)")
    suspend fun pruneHashes()

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun keep(list: List<Kept>)

    @Query("DELETE FROM kept WHERE id NOT IN (SELECT id FROM media_item)")
    suspend fun pruneKept()

    @Query("DELETE FROM kept")
    suspend fun resetKept()

    @androidx.room.RawQuery
    suspend fun items(query: androidx.sqlite.db.SupportSQLiteQuery): List<MediaItemEntity>

    @Query("DELETE FROM media_item WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM media_item")
    suspend fun clear()

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MediaItemEntity>)

    @Transaction
    suspend fun replaceAll(items: List<MediaItemEntity>) {
        clear()
        items.chunked(500).forEach { insertAll(it) }
    }
}

/** Cache hash isi file untuk deteksi duplikat exact. Valid selama size & dateModified sama. */
@Entity(tableName = "dup_hash", indices = [Index("hash")])
data class DupHash(@PrimaryKey val id: Long, val size: Long, val dateModified: Long, val hash: String)

/** Item yang user putuskan "Simpan" (swipe kanan); tidak direkomendasikan lagi. */
@Entity(tableName = "kept")
data class Kept(@PrimaryKey val id: Long)

@Database(entities = [MediaItemEntity::class, DupHash::class, Kept::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "beberes.db")
                .fallbackToDestructiveMigration() // data bisa dibangun ulang lewat scan
                .build().also { instance = it }
        }
    }
}
