package com.beberes.app.ui

import android.app.Application
import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.beberes.app.data.AppDatabase
import com.beberes.app.data.MediaItemEntity
import com.beberes.app.data.MediaScanner
import com.beberes.app.data.Stats
import com.beberes.app.data.buildItemsQuery
import com.beberes.app.data.buildStatQuery
import com.beberes.app.data.DayStat
import com.beberes.app.data.DupScanner
import com.beberes.app.data.FileScanner
import com.beberes.app.data.Kept
import com.beberes.app.data.TypeStat
import com.beberes.app.data.QualityScanner
import com.beberes.app.data.Settings
import com.beberes.app.domain.BLUR_THRESHOLD
import com.beberes.app.domain.DARK_THRESHOLD
import com.beberes.app.domain.DupScope
import com.beberes.app.domain.NEAR_DUP_MAX_DISTANCE
import com.beberes.app.domain.QUICK_SESSION_SIZE
import com.beberes.app.domain.QuickSessionOrder
import com.beberes.app.domain.DefaultGroups
import com.beberes.app.domain.defaultGroups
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
    val reasonById: Map<Long, String> = emptyMap(),
    val keeperById: Map<Long, MediaItemEntity> = emptyMap(),
) {
    val selectedItems get() = items.filter { it.id in selected }
}

data class TrashState(
    val items: List<MediaItemEntity>,
    val selected: Set<Long> = emptySet(),
    val sort: SortField = SortField.DATE,
    val ascending: Boolean = false,
) {
    val selectedItems get() = items.filter { it.id in selected }
    val sortedItems: List<MediaItemEntity>
        get() {
            val base = when (sort) {
                SortField.DATE -> items.sortedBy { it.dateTaken }
                SortField.NAME -> items.sortedBy { it.name.lowercase() }
                SortField.SIZE -> items.sortedBy { it.size }
            }
            return if (ascending) base else base.reversed()
        }
}

data class HomeState(
    val scanning: Boolean = false,
    val cards: List<GroupCard> = emptyList(),
    val detail: DetailState? = null,
    val todayCount: Int = 0,
    val todayBytes: Long = 0,
    val dayHistory: List<DayStat> = emptyList(),
    val totalItems: Int = 0,
    val totalBytes: Long = 0,
    val message: String? = null,
    val canUndo: Boolean = false,
    val dupProgress: String? = null,
    val dupScope: DupScope = DupScope.ALL,
    val qualityProgress: String? = null,
    val typeStats: List<TypeStat> = emptyList(),
    val trashCount: Int = 0,
    val trashSize: Long = 0,
    val freedBytes: Long = 0,
    val freeStorageBytes: Long = 0,
    val totalStorageBytes: Long = 0,
    val trash: TrashState? = null,
    val blurThreshold: Float = BLUR_THRESHOLD.toFloat(),
    val darkThreshold: Float = DARK_THRESHOLD.toFloat(),
    val nearDupDistance: Int = NEAR_DUP_MAX_DISTANCE,
    val hasAllFiles: Boolean = false,
    val palette: AppPalette = AppPalette.OCEAN_INDIGO,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).mediaDao()
    private val scanner = MediaScanner(app)
    private val fileScanner = FileScanner()
    private val stats = Stats(app)
    private val settings = Settings(app)
    private var lastTrashed: List<MediaItemEntity> = emptyList()

    private fun currentGroups(): List<GroupSpec> =
        defaultGroups(settings.blurThreshold.toDouble(), settings.darkThreshold.toDouble())

    private val _state = MutableStateFlow(
        HomeState(palette = settings.palette, themeMode = settings.themeMode)
    )
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init { loadCards() }

    private suspend fun refreshCards() {
        val cards = currentGroups().map { g ->
            val s = dao.stat(buildStatQuery(g, 0L, Long.MAX_VALUE))
            GroupCard(g, s.count, s.totalSize)
        }.filter { it.count > 0 }.sortedByDescending { it.totalSize }
        val trashed = runCatching { scanner.scanTrashed() }.getOrDefault(emptyList())
        val (freeStorage, totalStorage) = runCatching {
            val statFs = StatFs(Environment.getDataDirectory().path)
            statFs.availableBytes to statFs.totalBytes
        }.getOrDefault(0L to 0L)
        _state.update {
            it.copy(
                cards = cards, todayCount = stats.today, todayBytes = stats.todayBytes, dayHistory = stats.history(),
                totalItems = stats.totalItems, totalBytes = stats.totalBytes,
                typeStats = dao.typeStats(), trashCount = trashed.size, trashSize = trashed.sumOf { t -> t.size },
                freedBytes = stats.freedBytes,
                freeStorageBytes = freeStorage,
                totalStorageBytes = totalStorage,
                blurThreshold = settings.blurThreshold,
                darkThreshold = settings.darkThreshold,
                nearDupDistance = settings.nearDupDistance,
                dupScope = settings.dupScope,
                hasAllFiles = FileScanner.hasAllFilesAccess(),
                palette = settings.palette,
                themeMode = settings.themeMode,
            )
        }
    }

    // --- Layar Trash ---
    fun openTrash() = viewModelScope.launch {
        _state.update { it.copy(trash = TrashState(scanner.scanTrashed())) }
    }

    fun closeTrash() = _state.update { it.copy(trash = null) }

    fun toggleTrashSelect(id: Long) = trashSelection { if (id in it) it - id else it + id }
    fun trashSelectAll() = trashSelection { _ -> _state.value.trash?.items?.map { it.id }?.toSet() ?: emptySet() }
    fun trashClearSelection() = trashSelection { emptySet() }

    fun setTrashSort(s: SortField) = _state.update { st ->
        st.copy(trash = st.trash?.let {
            if (it.sort == s) it.copy(ascending = !it.ascending) else it.copy(sort = s, ascending = s == SortField.NAME)
        })
    }

    private fun trashSelection(f: (Set<Long>) -> Set<Long>) = _state.update { s ->
        s.copy(trash = s.trash?.let { it.copy(selected = f(it.selected)) })
    }

    /** Setelah user menyetujui restore dari layar Trash. */
    fun onTrashRestored(items: List<MediaItemEntity>) = viewModelScope.launch {
        stats.undo(items)
        _state.update { it.copy(message = "${items.size} item dikembalikan") }
        reloadTrashScreen()
        scan()
    }

    /** Setelah user menyetujui hapus permanen: baru sekarang ruang benar-benar bebas. */
    fun onPermanentlyDeleted(items: List<MediaItemEntity>) = viewModelScope.launch {
        stats.recordFreed(items.sumOf { it.size })
        _state.update {
            it.copy(message = "${items.size} item dihapus permanen, ${formatSize(items.sumOf { i -> i.size })} bebas")
        }
        reloadTrashScreen()
        refreshCards()
    }

    private suspend fun reloadTrashScreen() {
        _state.update { it.copy(trash = it.trash?.let { _ -> TrashState(scanner.scanTrashed()) }) }
    }

    private fun loadCards() = viewModelScope.launch { refreshCards() }

    fun scan() = viewModelScope.launch {
        _state.update { it.copy(scanning = true) }
        val media = scanner.scan()
        val files = fileScanner.scanNonMedia()
        dao.replaceAll(media + files)
        dao.pruneHashes()
        dao.pruneKept()
        dao.pruneAnalysis()
        dao.prunePhotoHashes()
        dao.pruneNearDups()
        _state.update { it.copy(scanning = false) }
        refreshCards()
        _state.value.detail?.let { reload(it) }
    }

    fun refreshAccess() = _state.update { it.copy(hasAllFiles = FileScanner.hasAllFilesAccess()) }

    /** Hapus file non-media (.pdf/.docx/.zip/.apk) langsung setelah konfirmasi dialog. */
    fun deleteFiles(items: List<MediaItemEntity>) = viewModelScope.launch {
        val deleted = items.filter { runCatching { java.io.File(it.uri).delete() }.getOrDefault(false) }
        if (deleted.isNotEmpty()) {
            dao.deleteByIds(deleted.map { it.id })
            stats.record(deleted)
            stats.recordFreed(deleted.sumOf { it.size })
            _state.update {
                it.copy(message = "${deleted.size} file (${formatSize(deleted.sumOf { i -> i.size })}) dihapus")
            }
        } else {
            _state.update { it.copy(message = "Gagal menghapus file. Pastikan izin akses semua file aktif.") }
        }
        refreshCards()
        _state.value.detail?.let { reload(it.copy(selected = emptySet())) }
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
            DupScanner(getApplication(), dao).run(_state.value.dupScope.types) { done, total ->
                _state.update { it.copy(dupProgress = "Hash file $done/$total") }
            }
        }
        _state.update { it.copy(dupProgress = null) }
        refreshCards()
    }

    fun setDupScope(s: DupScope) = _state.update { it.copy(dupScope = s) }

    fun analyzeQuality() = viewModelScope.launch {
        if (_state.value.qualityProgress != null) return@launch
        _state.update { it.copy(qualityProgress = "Menyiapkan...") }
        runCatching {
            QualityScanner(getApplication(), dao).run(settings.nearDupDistance) { done, total ->
                _state.update { it.copy(qualityProgress = "Analisis foto $done/$total") }
            }
        }
        _state.update { it.copy(qualityProgress = null) }
        refreshCards()
    }

    fun updateThresholds(
        blur: Float,
        dark: Float,
        nearDup: Int,
        dupScope: DupScope,
        palette: AppPalette,
        themeMode: ThemeMode,
    ) = viewModelScope.launch {
        val needRecluster = nearDup != settings.nearDupDistance
        settings.blurThreshold = blur
        settings.darkThreshold = dark
        settings.nearDupDistance = nearDup
        settings.dupScope = dupScope
        settings.palette = palette
        settings.themeMode = themeMode
        _state.update { it.copy(palette = palette, themeMode = themeMode) }
        if (needRecluster) {
            _state.update { it.copy(qualityProgress = "Mengelompokkan ulang foto mirip...") }
            runCatching { QualityScanner.recluster(dao, nearDup) }
            _state.update { it.copy(qualityProgress = null) }
        }
        refreshCards()
        _state.update { it.copy(message = "Preferensi diperbarui") }
    }

    /** "Beresin 5 menit": antrean kecil dari grup yang paling pasti sampah, langsung masuk mode swipe. */
    fun quickSession() = viewModelScope.launch {
        val picked = LinkedHashMap<Long, MediaItemEntity>()
        val reasons = HashMap<Long, String>()
        val groups = currentGroups()
        for (id in QuickSessionOrder) {
            if (picked.size >= QUICK_SESSION_SIZE) break
            val g = groups.first { it.id == id }
            val found = dao.items(buildItemsQuery(g, 0L, Long.MAX_VALUE, SortField.SIZE, false, QUICK_SESSION_SIZE))
            for (m in found) {
                if (picked.size >= QUICK_SESSION_SIZE) break
                if (picked.putIfAbsent(m.id, m) == null) reasons[m.id] = g.reason
            }
        }
        if (picked.isEmpty()) {
            _state.update { it.copy(message = "Belum ada rekomendasi. Scan dulu, lalu cari duplikat / analisis foto.") }
            return@launch
        }
        val spec = GroupSpec("quick", "Beresin 5 menit", listOf("image", "video", "audio"))
        val items = picked.values.toList()
        val keepers = loadKeepers(items.map { it.id }, loadExact = true, loadNear = true)
        _state.update {
            it.copy(detail = DetailState(spec, items = items, matchCount = items.size,
                matchSize = items.sumOf { i -> i.size }, swipe = true, reasonById = reasons, keeperById = keepers))
        }
    }

    fun startSwipe() = _state.update { s -> s.copy(detail = s.detail?.copy(swipe = true)) }

    fun finishSwipe(keptIds: List<Long>) = viewModelScope.launch {
        if (keptIds.isNotEmpty()) dao.keep(keptIds.map { Kept(it) })
        refreshCards()
        _state.value.detail?.let {
            if (it.spec.id == "quick") _state.update { s -> s.copy(detail = null) }
            else reload(it.copy(swipe = false, selected = emptySet()))
        }
    }

    fun resetKept() = viewModelScope.launch {
        dao.resetKept()
        _state.update { it.copy(message = "Keputusan Simpan direset") }
        refreshCards()
    }

    private fun change(f: (DetailState) -> DetailState) {
        _state.value.detail?.let { reload(f(it).copy(selected = emptySet())) }
    }

    private suspend fun loadKeepers(ids: List<Long>, loadExact: Boolean, loadNear: Boolean): Map<Long, MediaItemEntity> {
        if (ids.isEmpty() || (!loadExact && !loadNear)) return emptyMap()
        val pairs = ArrayList<com.beberes.app.data.KeeperPair>()
        ids.chunked(500).forEach { chunk ->
            if (loadExact) pairs += dao.exactDupKeepers(chunk).filter { it.dupId != it.keeperId }
            if (loadNear) pairs += dao.nearDupKeepers(chunk)
        }
        if (pairs.isEmpty()) return emptyMap()
        val keeperItems = pairs.map { it.keeperId }.distinct().chunked(500)
            .flatMap { dao.itemsByIds(it) }
            .associateBy { it.id }
        val result = HashMap<Long, MediaItemEntity>()
        pairs.forEach { p ->
            keeperItems[p.keeperId]?.let { result.putIfAbsent(p.dupId, it) }
        }
        return result
    }

    private fun reload(d: DetailState) = viewModelScope.launch {
        val (from, to) = d.time.range(ZonedDateTime.now())
        val g = d.spec
        val stat = dao.stat(buildStatQuery(g, from, to))
        val items = dao.items(buildItemsQuery(g, from, to, d.sort, d.ascending, d.batch))
        val keepers = loadKeepers(
            items.map { it.id },
            loadExact = g.id == "duplicates",
            loadNear = g.id == "near_dup",
        )
        _state.update {
            it.copy(detail = d.copy(items = items, matchCount = stat.count, matchSize = stat.totalSize, keeperById = keepers))
        }
    }
}
