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

    @Query(
        "SELECT COUNT(*) AS count, COALESCE(SUM(size),0) AS totalSize FROM media_item " +
            "WHERE type IN (:types) AND folder LIKE :folderLike AND size >= :minSize " +
            "AND dateTaken >= :from AND dateTaken < :to"
    )
    suspend fun groupStat(types: List<String>, folderLike: String, minSize: Long, from: Long, to: Long): CountSize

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

@Database(entities = [MediaItemEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "beberes.db")
                .build().also { instance = it }
        }
    }
}
