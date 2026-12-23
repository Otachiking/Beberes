package com.beberes.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.beberes.app.data.TypeStat
import com.beberes.app.domain.formatSize

private val PieColors = mapOf(
    "image" to Color(0xFF6650A4),
    "video" to Color(0xFFE57373),
    "audio" to Color(0xFF4DB6AC),
)
private val TypeLabels = mapOf("image" to "Gambar", "video" to "Video", "audio" to "Audio")

/** Storage Story: pie chart sederhana ukuran media per tipe, dengan animasi sapuan saat muncul. */
@Composable
fun StoragePie(stats: List<TypeStat>) {
    val total = stats.sumOf { it.totalSize }
    if (total <= 0) return
    val progress = remember { Animatable(0f) }
    LaunchedEffect(total) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 700))
    }
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Canvas(Modifier.size(110.dp)) {
                var start = -90f
                stats.forEach { s ->
                    val sweep = 360f * s.totalSize / total * progress.value
                    drawArc(PieColors[s.type] ?: Color.Gray, start, sweep, useCenter = true)
                    start += sweep
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Isi media: ${formatSize(total)}", style = MaterialTheme.typography.titleSmall)
                stats.sortedByDescending { it.totalSize }.forEach { s ->
                    val pct = (100.0 * s.totalSize / total).toInt()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        androidx.compose.foundation.layout.Box(
                            Modifier.size(10.dp).background(PieColors[s.type] ?: Color.Gray)
                        )
                        Text("${TypeLabels[s.type] ?: s.type}: ${formatSize(s.totalSize)} ($pct%) · ${s.count} item",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

class TrashActions(
    val onBack: () -> Unit,
    val onPreview: (com.beberes.app.data.MediaItemEntity) -> Unit,
    val onToggle: (Long) -> Unit,
    val onSelectAll: () -> Unit,
    val onClear: () -> Unit,
    val onRestore: () -> Unit,
    val onDelete: () -> Unit,
)

@Composable
fun TrashContent(t: TrashState, a: TrashActions) {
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
                    Text("Trash", style = MaterialTheme.typography.headlineSmall)
                    Text("${t.items.size} item, ${formatSize(t.items.sumOf { it.size })}")
                    Text(
                        "Item di sini belum membebaskan ruang. Android menghapusnya permanen otomatis setelah ±30 hari. " +
                            "Ketuk = preview, tahan = pilih.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = a.onSelectAll, enabled = t.items.isNotEmpty()) { Text("Pilih semua") }
                        if (t.selected.isNotEmpty()) TextButton(onClick = a.onClear) { Text("Batal pilih") }
                    }
                }
            }
            items(t.items, key = { it.id }) { item ->
                Thumb(item, item.id in t.selected, t.selected.isNotEmpty(), a.onPreview, a.onToggle, Modifier.animateItem())
            }
        }
        if (t.selected.isNotEmpty()) {
            val sel = t.selectedItems
            Row(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(onClick = a.onRestore, modifier = Modifier.weight(1f)) { Text("Kembalikan ${sel.size}") }
                Button(
                    onClick = a.onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f),
                ) { Text("Hapus permanen (${formatSize(sel.sumOf { it.size })})") }
            }
        }
    }
}

