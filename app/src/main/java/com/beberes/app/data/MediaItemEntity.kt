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

    @Query(
        "SELECT * FROM media_item WHERE size > 0 AND type IN (:types) AND size IN " +
            "(SELECT size FROM media_item WHERE type IN (:types) GROUP BY size HAVING COUNT(*) > 1)"
    )
    suspend fun dupCandidates(types: List<String>): List<MediaItemEntity>

    @Query("SELECT * FROM media_item WHERE type = 'image' AND (id NOT IN (SELECT id FROM analysis) OR id NOT IN (SELECT id FROM photo_hash))")
    suspend fun unanalyzed(): List<MediaItemEntity>

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun putAnalysis(list: List<Analysis>)

    @Query("DELETE FROM analysis WHERE id NOT IN (SELECT id FROM media_item)")
    suspend fun pruneAnalysis()

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun putPhotoHashes(list: List<PhotoHash>)

    @Query("DELETE FROM photo_hash WHERE id NOT IN (SELECT id FROM media_item)")
    suspend fun prunePhotoHashes()

    @Query("SELECT p.id, p.dhash, COALESCE(a.blur, 0.0) AS blur, m.size FROM photo_hash p JOIN media_item m ON m.id = p.id LEFT JOIN analysis a ON a.id = p.id WHERE NOT (m.folder LIKE '%Screenshot%' OR m.name LIKE 'Screenshot%' OR m.name LIKE 'Screen_Shot%' OR m.name LIKE 'Screen Shot%')")
    suspend fun nearDupCandidates(): List<NearDupRow>

    @Query("DELETE FROM near_dup")
    suspend fun clearNearDups()

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun putNearDups(list: List<NearDup>)

    @Query("DELETE FROM near_dup WHERE id NOT IN (SELECT id FROM media_item)")
    suspend fun pruneNearDups()

    @Query(
        "SELECT d.id AS dupId, (SELECT MIN(d2.id) FROM dup_hash d2 JOIN media_item m2 ON m2.id = d2.id WHERE d2.hash = d.hash) AS keeperId " +
            "FROM dup_hash d WHERE d.id IN (:dupIds)"
    )
    suspend fun exactDupKeepers(dupIds: List<Long>): List<KeeperPair>

    @Query(
        "SELECT n.id AS dupId, k.id AS keeperId FROM near_dup n " +
            "JOIN near_dup k ON k.groupId = n.groupId AND k.isKeeper = 1 " +
            "WHERE n.id IN (:dupIds) AND n.isKeeper = 0"
    )
    suspend fun nearDupKeepers(dupIds: List<Long>): List<KeeperPair>

    @Query("SELECT * FROM media_item WHERE id IN (:ids)")
    suspend fun itemsByIds(ids: List<Long>): List<MediaItemEntity>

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

/** Hasil analisis kualitas foto. blur = variansi Laplacian (kecil = buram), brightness = 0..255. */
@Entity(tableName = "analysis")
data class Analysis(@PrimaryKey val id: Long, val dateModified: Long, val blur: Double, val brightness: Double)

/** Difference hash 64-bit untuk deteksi foto mirip (near-duplicate). */
@Entity(tableName = "photo_hash")
data class PhotoHash(@PrimaryKey val id: Long, val dateModified: Long, val dhash: Long)

/** Hasil pengelompokan foto mirip. isKeeper = true berarti paling tajam (dipertahankan). */
@Entity(tableName = "near_dup", indices = [Index("groupId")])
data class NearDup(@PrimaryKey val id: Long, val groupId: Long, val isKeeper: Boolean)

data class NearDupRow(val id: Long, val dhash: Long, val blur: Double, val size: Long)
data class KeeperPair(val dupId: Long, val keeperId: Long)

@Database(
    entities = [MediaItemEntity::class, DupHash::class, Kept::class, Analysis::class, PhotoHash::class, NearDup::class],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        private val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `analysis` (`id` INTEGER NOT NULL, `dateModified` INTEGER NOT NULL, " +
                        "`blur` REAL NOT NULL, `brightness` REAL NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        private val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `photo_hash` (`id` INTEGER NOT NULL, `dateModified` INTEGER NOT NULL, " +
                        "`dhash` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `near_dup` (`id` INTEGER NOT NULL, `groupId` INTEGER NOT NULL, " +
                        "`isKeeper` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_near_dup_groupId` ON `near_dup` (`groupId`)")
            }
        }
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "beberes.db")
                .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                .fallbackToDestructiveMigration() // data bisa dibangun ulang lewat scan
                .build().also { instance = it }
        }
    }
}
