package com.beberes.app.data

import androidx.sqlite.db.SimpleSQLiteQuery
import com.beberes.app.domain.GroupSpec
import com.beberes.app.domain.SortField

/** Hanya enum/angka/konstanta internal yang masuk ke string SQL; nilai lain lewat bind args. */
private fun whereClause(g: GroupSpec, from: Long, to: Long): Pair<String, List<Any>> {
    val marks = g.types.joinToString(",") { "?" }
    val sql = "type IN ($marks) AND folder LIKE ? AND size >= ? AND dateTaken >= ? AND dateTaken < ? " +
        "AND id NOT IN (SELECT id FROM kept)" + (g.extraWhere?.let { " AND ($it)" } ?: "")
    return sql to (g.types + listOf<Any>(g.folderLike, g.minSize, from, to))
}

fun buildItemsQuery(
    g: GroupSpec, from: Long, to: Long, sort: SortField, ascending: Boolean, limit: Int?,
): SimpleSQLiteQuery {
    val (w, args) = whereClause(g, from, to)
    val dir = if (ascending) "ASC" else "DESC"
    val limitSql = if (limit != null) " LIMIT $limit" else ""
    return SimpleSQLiteQuery(
        "SELECT * FROM media_item WHERE $w ORDER BY ${sort.column} $dir, id $dir$limitSql", args.toTypedArray()
    )
}

fun buildStatQuery(g: GroupSpec, from: Long, to: Long): SimpleSQLiteQuery {
    val (w, args) = whereClause(g, from, to)
    return SimpleSQLiteQuery(
        "SELECT COUNT(*) AS count, COALESCE(SUM(size),0) AS totalSize FROM media_item WHERE $w", args.toTypedArray()
    )
}
