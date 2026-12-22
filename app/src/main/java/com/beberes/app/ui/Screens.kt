package com.beberes.app.ui

import android.net.Uri
import android.util.Size
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.beberes.app.data.MediaItemEntity
import com.beberes.app.domain.BatchOptions
import com.beberes.app.domain.SortField
import com.beberes.app.domain.TimeFilter
import com.beberes.app.domain.formatSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeContent(state: HomeState, granted: Boolean, onScan: () -> Unit, onOpen: (GroupCard) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Beberes", style = MaterialTheme.typography.headlineMedium) }
        item {
            Button(onClick = onScan, enabled = !state.scanning) {
                Text(if (state.scanning) "Scanning..." else if (granted) "Scan ulang" else "Beri izin & scan")
            }
        }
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

@Composable
fun DetailContent(
    d: DetailState,
    onBack: () -> Unit,
    onTime: (TimeFilter) -> Unit,
    onBatch: (Int?) -> Unit,
    onSort: (SortField) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onBack) { Text("< Kembali") }
                Text(d.spec.title, style = MaterialTheme.typography.headlineSmall)
                Text("Menampilkan ${d.items.size} dari ${d.matchCount} item (${formatSize(d.matchSize)})")
                ChipRow(TimeFilter.entries, d.time, { it.label }, onTime)
                ChipRow(BatchOptions, d.batch, { it?.let { n -> "Top $n" } ?: "Semua" }, onBatch)
                ChipRow(
                    SortField.entries, d.sort,
                    { s -> s.label + if (s == d.sort) (if (d.ascending) " ↑" else " ↓") else "" },
                    onSort,
                )
            }
        }
        items(d.items, key = { it.id }) { Thumb(it) }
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

@Composable
private fun Thumb(item: MediaItemEntity) {
    val context = LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, item.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.loadThumbnail(Uri.parse(item.uri), Size(256, 256), null).asImageBitmap()
            }.getOrNull()
        }
    }
    Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
        bmp?.let {
            Image(it, item.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } ?: Text(item.type, style = MaterialTheme.typography.labelSmall)
        Text(
            formatSize(item.size),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
    }
}
