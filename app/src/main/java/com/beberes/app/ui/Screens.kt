package com.beberes.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import com.beberes.app.data.TypeStat
import android.net.Uri
import android.util.Size
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.beberes.app.data.MediaItemEntity
import com.beberes.app.domain.BatchOptions
import com.beberes.app.domain.DupScope
import com.beberes.app.domain.SortField
import com.beberes.app.domain.TimeFilter
import com.beberes.app.domain.formatSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MessageBanner(message: String?, canUndo: Boolean, onUndo: () -> Unit, onDismiss: () -> Unit) {
    if (message == null) return
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.inverseSurface).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(message, color = MaterialTheme.colorScheme.inverseOnSurface, modifier = Modifier.weight(1f))
        if (canUndo) TextButton(onClick = onUndo) { Text("UNDO") }
        TextButton(onClick = onDismiss) { Text("OK") }
    }
}

@Composable
fun HomeContent(
    state: HomeState, granted: Boolean, onScan: () -> Unit, onOpen: (GroupCard) -> Unit,
    onFindDup: () -> Unit, onResetKept: () -> Unit,
    onQuick: () -> Unit, onQuality: () -> Unit, onDupScope: (DupScope) -> Unit, onOpenTrash: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Beberes", style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = onOpenSettings) { Text("Atur ambang") }
            }
        }
        item {
            var showHistory by remember { mutableStateOf(false) }
            Card(onClick = { showHistory = !showHistory }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Hari ini: ${state.todayCount} item dibereskan", style = MaterialTheme.typography.titleMedium)
                        Text(if (showHistory) "Tutup ▲" else "Histori ▼", style = MaterialTheme.typography.labelMedium)
                    }
                    Text("Total: ${state.totalItems} item dibereskan")
                    Text("Dibebaskan permanen: ${formatSize(state.freedBytes)}")
                    if (showHistory) {
                        if (state.dayHistory.isEmpty()) {
                            Text("Belum ada histori harian.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            state.dayHistory.take(14).forEach { h ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(h.date, style = MaterialTheme.typography.bodySmall)
                                    Text("${h.count} item", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(onClick = onOpenTrash, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Trash", style = MaterialTheme.typography.titleMedium)
                        Text("${state.trashCount} item, ${formatSize(state.trashSize)}")
                    }
                    Text("Buka >")
                }
            }
        }
        item { StoragePie(state.typeStats) }
        item {
            Button(onClick = onQuick, enabled = granted, modifier = Modifier.fillMaxWidth()) {
                Text("Beresin 5 menit")
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onScan, enabled = !state.scanning) {
                    Text(if (state.scanning) "Scanning..." else if (granted) "Scan ulang" else "Beri izin & scan")
                }
                OutlinedButton(onClick = onQuality, enabled = granted && state.qualityProgress == null) {
                    Text("Analisis foto")
                }
            }
        }
        item {
            Column {
                Text("Scan duplikat untuk:", style = MaterialTheme.typography.labelLarge)
                ChipRow(DupScope.entries, state.dupScope, { it.label }, onDupScope)
                OutlinedButton(onClick = onFindDup, enabled = granted && state.dupProgress == null) {
                    Text("Cari duplikat")
                }
            }
        }
        state.qualityProgress?.let { item { Text(it) } }
        state.dupProgress?.let { item { Text(it) } }
        item { TextButton(onClick = onResetKept) { Text("Reset keputusan Simpan") } }
        if (state.cards.isEmpty() && !state.scanning) {
            item { Text("Belum ada data. Tekan scan.") }
        }
        items(state.cards, key = { it.spec.id }) { c ->
            Card(onClick = { onOpen(c) }, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(c.spec.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${c.count} item")
                        Text(formatSize(c.totalSize), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

class DetailActions(
    val onBack: () -> Unit,
    val onTime: (TimeFilter) -> Unit,
    val onBatch: (Int?) -> Unit,
    val onSort: (SortField) -> Unit,
    val onPreview: (MediaItemEntity) -> Unit,
    val onToggle: (Long) -> Unit,
    val onSelectAll: () -> Unit,
    val onClear: () -> Unit,
    val onTrash: () -> Unit,
    val onSwipe: () -> Unit,
)

@Composable
fun DetailContent(d: DetailState, a: DetailActions) {
    Column(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = a.onBack) { Text("< Kembali") }
                    Text(d.spec.title, style = MaterialTheme.typography.headlineSmall)
                    Text("Menampilkan ${d.items.size} dari ${d.matchCount} item (${formatSize(d.matchSize)})")
                    Text("Ketuk = preview, tahan = pilih", style = MaterialTheme.typography.bodySmall)
                    if (d.items.isNotEmpty()) {
                        Button(onClick = a.onSwipe) { Text("Mode swipe (${d.items.size} item)") }
                    }
                    ChipRow(TimeFilter.entries, d.time, { it.label }, a.onTime)
                    ChipRow(BatchOptions, d.batch, { it?.let { n -> "Top $n" } ?: "Semua" }, a.onBatch)
                    ChipRow(
                        SortField.entries, d.sort,
                        { s -> s.label + if (s == d.sort) (if (d.ascending) " ↑" else " ↓") else "" },
                        a.onSort,
                    )
                }
            }
            items(d.items, key = { it.id }) { item ->
                Thumb(item, item.id in d.selected, d.selected.isNotEmpty(), a.onPreview, a.onToggle, Modifier.animateItem())
            }
        }
        if (d.selected.isNotEmpty()) {
            val sel = d.selectedItems
            Row(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = a.onClear) { Text("Batal") }
                TextButton(onClick = a.onSelectAll) { Text("Pilih semua") }
                Button(
                    onClick = a.onTrash,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f),
                ) { Text("Trash ${sel.size} (${formatSize(sel.sumOf { it.size })})") }
            }
        }
    }
}

@Composable
private fun <T> ChipRow(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { o ->
            FilterChip(selected = o == selected, onClick = { onSelect(o) }, label = { Text(label(o)) })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Thumb(
    item: MediaItemEntity,
    selected: Boolean,
    selectionMode: Boolean,
    onPreview: (MediaItemEntity) -> Unit,
    onToggle: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scale by animateFloatAsState(if (selected) 0.88f else 1f, label = "thumbScale")
    val bmp by produceState<ImageBitmap?>(null, item.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.loadThumbnail(Uri.parse(item.uri), Size(256, 256), null).asImageBitmap()
            }.getOrNull()
        }
    }
    Box(
        modifier.fillMaxWidth().aspectRatio(1f).graphicsLayer { scaleX = scale; scaleY = scale }.combinedClickable(
            onClick = { if (selectionMode) onToggle(item.id) else onPreview(item) },
            onLongClick = { onToggle(item.id) },
        ),
        contentAlignment = Alignment.Center,
    ) {
        bmp?.let {
            Image(it, item.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } ?: Text(item.type, style = MaterialTheme.typography.labelSmall)
        if (selected) Box(Modifier.fillMaxSize().background(Color(0x886650A4)))
        if (selected) Text("✓", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Text(
            formatSize(item.size),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).background(Color(0x99000000)).padding(horizontal = 2.dp),
        )
    }
}
