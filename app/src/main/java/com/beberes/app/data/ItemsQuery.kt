package com.beberes.app.data

import androidx.sqlite.db.SimpleSQLiteQuery
import com.beberes.app.domain.GroupSpec
import com.beberes.app.domain.SortField

/** Bangun query daftar item. Hanya enum/angka yang masuk ke string SQL; nilai lain lewat bind args. */
fun buildItemsQuery(
    g: GroupSpec,
    from: Long,
    to: Long,
    sort: SortField,
    ascending: Boolean,
    limit: Int?,
): SimpleSQLiteQuery {
    val marks = g.types.joinToString(",") { "?" }
    val dir = if (ascending) "ASC" else "DESC"
    val limitSql = if (limit != null) " LIMIT $limit" else ""
    val sql = "SELECT * FROM media_item WHERE type IN ($marks) AND folder LIKE ? AND size >= ? " +
        "AND dateTaken >= ? AND dateTaken < ? ORDER BY ${sort.column} $dir, id $dir$limitSql"
    val args: Array<Any> = (g.types + listOf<Any>(g.folderLike, g.minSize, from, to)).toTypedArray()
    return SimpleSQLiteQuery(sql, args)
}
