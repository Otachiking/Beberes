package com.beberes.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.beberes.app.data.AppDatabase
import com.beberes.app.data.MediaItemEntity
import com.beberes.app.data.MediaScanner
import com.beberes.app.data.buildItemsQuery
import com.beberes.app.domain.DefaultGroups
import com.beberes.app.domain.GroupSpec
import com.beberes.app.domain.SortField
import com.beberes.app.domain.TimeFilter
import com.beberes.app.domain.range
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

data class GroupCard(val spec: GroupSpec, val count: Int, val totalSize: Long)

data class DetailState(
    val spec: GroupSpec,
    val time: TimeFilter = TimeFilter.ALL,
    val sort: SortField = SortField.SIZE,
    val ascending: Boolean = false,
    val batch: Int? = 100,
    val items: List<MediaItemEntity> = emptyList(),
    val matchCount: Int = 0,
    val matchSize: Long = 0,
)

data class HomeState(
    val scanning: Boolean = false,
    val cards: List<GroupCard> = emptyList(),
    val detail: DetailState? = null,
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).mediaDao()
    private val scanner = MediaScanner(app)

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init { loadCards() }

    private fun loadCards() = viewModelScope.launch {
        val cards = DefaultGroups.map { g ->
            val s = dao.groupStat(g.types, g.folderLike, g.minSize, 0L, Long.MAX_VALUE)
            GroupCard(g, s.count, s.totalSize)
        }.filter { it.count > 0 }
            .sortedByDescending { it.totalSize }
        _state.update { it.copy(cards = cards) }
    }

    fun scan() = viewModelScope.launch {
        _state.update { it.copy(scanning = true) }
        dao.replaceAll(scanner.scan())
        _state.update { it.copy(scanning = false) }
        loadCards()
    }

    fun open(spec: GroupSpec) = reload(DetailState(spec))
    fun close() = _state.update { it.copy(detail = null) }

    fun setTime(t: TimeFilter) = change { it.copy(time = t) }
    fun setBatch(b: Int?) = change { it.copy(batch = b) }
    fun setSort(s: SortField) = change {
        // Ketuk field yang sama membalik arah; field baru mulai dari terbesar/terbaru dulu.
        if (it.sort == s) it.copy(ascending = !it.ascending) else it.copy(sort = s, ascending = s == SortField.NAME)
    }

    private fun change(f: (DetailState) -> DetailState) {
        _state.value.detail?.let { reload(f(it)) }
    }

    private fun reload(d: DetailState) = viewModelScope.launch {
        val (from, to) = d.time.range(ZonedDateTime.now())
        val g = d.spec
        val stat = dao.groupStat(g.types, g.folderLike, g.minSize, from, to)
        val items = dao.items(buildItemsQuery(g, from, to, d.sort, d.ascending, d.batch))
        _state.update { it.copy(detail = d.copy(items = items, matchCount = stat.count, matchSize = stat.totalSize)) }
    }
}
