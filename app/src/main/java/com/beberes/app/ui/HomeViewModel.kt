package com.beberes.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.beberes.app.data.AppDatabase
import com.beberes.app.data.MediaItemEntity
import com.beberes.app.data.MediaScanner
import com.beberes.app.data.Stats
import com.beberes.app.data.buildItemsQuery
import com.beberes.app.data.buildStatQuery
import com.beberes.app.data.DupScanner
import com.beberes.app.data.Kept
import com.beberes.app.domain.DefaultGroups
import com.beberes.app.domain.GroupSpec
import com.beberes.app.domain.SortField
import com.beberes.app.domain.TimeFilter
import com.beberes.app.domain.formatSize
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
    val selected: Set<Long> = emptySet(),
    val swipe: Boolean = false,
) {
    val selectedItems get() = items.filter { it.id in selected }
}

data class HomeState(
    val scanning: Boolean = false,
    val cards: List<GroupCard> = emptyList(),
    val detail: DetailState? = null,
    val todayCount: Int = 0,
    val totalItems: Int = 0,
    val totalBytes: Long = 0,
    val message: String? = null,
    val canUndo: Boolean = false,
    val dupProgress: String? = null,
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).mediaDao()
    private val scanner = MediaScanner(app)
    private val stats = Stats(app)
    private var lastTrashed: List<MediaItemEntity> = emptyList()

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init { loadCards() }

    private suspend fun refreshCards() {
        val cards = DefaultGroups.map { g ->
            val s = dao.stat(buildStatQuery(g, 0L, Long.MAX_VALUE))
            GroupCard(g, s.count, s.totalSize)
        }.filter { it.count > 0 }.sortedByDescending { it.totalSize }
        _state.update {
            it.copy(cards = cards, todayCount = stats.today, totalItems = stats.totalItems, totalBytes = stats.totalBytes)
        }
    }

    private fun loadCards() = viewModelScope.launch { refreshCards() }

    fun scan() = viewModelScope.launch {
        _state.update { it.copy(scanning = true) }
        dao.replaceAll(scanner.scan())
        dao.pruneHashes()
        dao.pruneKept()
        _state.update { it.copy(scanning = false) }
        refreshCards()
        _state.value.detail?.let { reload(it) }
    }

    fun open(spec: GroupSpec) = reload(DetailState(spec))
    fun close() = _state.update { it.copy(detail = null) }

    fun setTime(t: TimeFilter) = change { it.copy(time = t) }
    fun setBatch(b: Int?) = change { it.copy(batch = b) }
    fun setSort(s: SortField) = change {
        if (it.sort == s) it.copy(ascending = !it.ascending) else it.copy(sort = s, ascending = s == SortField.NAME)
    }

    fun toggleSelect(id: Long) = selection { if (id in it) it - id else it + id }
    fun selectAllShown() = selection { _ -> _state.value.detail?.items?.map { it.id }?.toSet() ?: emptySet() }
    fun clearSelection() = selection { emptySet() }

    private fun selection(f: (Set<Long>) -> Set<Long>) = _state.update { s ->
        s.copy(detail = s.detail?.let { it.copy(selected = f(it.selected)) })
    }

    /** Dipanggil setelah user menyetujui dialog Trash dari sistem. */
    fun onTrashed(items: List<MediaItemEntity>) = viewModelScope.launch {
        dao.deleteByIds(items.map { it.id })
        stats.record(items)
        lastTrashed = items
        _state.update {
            it.copy(message = "${items.size} item (${formatSize(items.sumOf { i -> i.size })}) dipindah ke Trash", canUndo = true)
        }
        refreshCards()
        _state.value.detail?.let { reload(it.copy(selected = emptySet())) }
    }

    fun lastTrashedItems() = lastTrashed

    /** Dipanggil setelah user menyetujui restore dari Trash. */
    fun onRestored() {
        stats.undo(lastTrashed)
        lastTrashed = emptyList()
        _state.update { it.copy(message = "Dikembalikan dari Trash", canUndo = false) }
        scan()
    }

    fun dismissMessage() = _state.update { it.copy(message = null, canUndo = false) }

    fun findDuplicates() = viewModelScope.launch {
        if (_state.value.dupProgress != null) return@launch
        _state.update { it.copy(dupProgress = "Menyiapkan...") }
        runCatching {
            DupScanner(getApplication(), dao).run { done, total ->
                _state.update { it.copy(dupProgress = "Hash file $done/$total") }
            }
        }
        _state.update { it.copy(dupProgress = null) }
        refreshCards()
    }

    fun startSwipe() = _state.update { s -> s.copy(detail = s.detail?.copy(swipe = true)) }

    fun finishSwipe(keptIds: List<Long>) = viewModelScope.launch {
        if (keptIds.isNotEmpty()) dao.keep(keptIds.map { Kept(it) })
        refreshCards()
        _state.value.detail?.let { reload(it.copy(swipe = false, selected = emptySet())) }
    }

    fun resetKept() = viewModelScope.launch {
        dao.resetKept()
        _state.update { it.copy(message = "Keputusan Simpan direset") }
        refreshCards()
    }

    private fun change(f: (DetailState) -> DetailState) {
        _state.value.detail?.let { reload(f(it).copy(selected = emptySet())) }
    }

    private fun reload(d: DetailState) = viewModelScope.launch {
        val (from, to) = d.time.range(ZonedDateTime.now())
        val g = d.spec
        val stat = dao.stat(buildStatQuery(g, from, to))
        val items = dao.items(buildItemsQuery(g, from, to, d.sort, d.ascending, d.batch))
        _state.update { it.copy(detail = d.copy(items = items, matchCount = stat.count, matchSize = stat.totalSize)) }
    }
}
