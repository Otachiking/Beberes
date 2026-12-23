package com.beberes.app.ui

import android.net.Uri
import android.util.Size
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.beberes.app.data.MediaItemEntity
import com.beberes.app.domain.formatSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

@Composable
fun rememberThumb(item: MediaItemEntity, px: Int): ImageBitmap? {
    val context = LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, item.uri, px) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.loadThumbnail(Uri.parse(item.uri), Size(px, px), null).asImageBitmap()
            }.getOrNull()
        }
    }
    return bmp
}

/** Swipe kiri = Trash, kanan = Simpan. Keputusan baru dieksekusi saat Selesai (satu dialog Trash). */
@Composable
fun SwipeContent(
    items: List<MediaItemEntity>,
    onDone: (trash: List<MediaItemEntity>, keptIds: List<Long>) -> Unit,
    onPreview: (MediaItemEntity) -> Unit,
    reasonOf: (MediaItemEntity) -> String,
) {
    var index by remember { mutableIntStateOf(0) }
    val trash = remember { mutableStateListOf<MediaItemEntity>() }
    val kept = remember { mutableStateListOf<Long>() }

    if (index >= items.size) {
        LaunchedEffect(Unit) { onDone(trash.toList(), kept.toList()) }
        return
    }
    val item = items[index]
    fun decide(toTrash: Boolean) {
        if (toTrash) trash += item else kept += item.id
        index++
    }

    var dx by remember(index) { mutableFloatStateOf(0f) }
    val threshold = 280f

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${index + 1}/${items.size}  ·  Trash ${trash.size} (${formatSize(trash.sumOf { it.size })})  ·  Simpan ${kept.size}",
                Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = { onDone(trash.toList(), kept.toList()) }) { Text("Selesai") }
        }
        Box(
            Modifier.weight(1f).fillMaxWidth()
                .offset { IntOffset(dx.roundToInt(), 0) }
                .rotate(dx / 40f)
                .pointerInput(index) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            when {
                                dx > threshold -> decide(false)
                                dx < -threshold -> decide(true)
                                else -> dx = 0f
                            }
                        },
                        onDragCancel = { dx = 0f },
                    ) { change, amount -> change.consume(); dx += amount }
                },
            contentAlignment = Alignment.Center,
        ) {
            val bmp = rememberThumb(item, 1024)
            bmp?.let { Image(it, item.name, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
                ?: Text(item.type)
            if (dx != 0f) {
                val c = if (dx < 0) Color(0x66D32F2F) else Color(0x662E7D32)
                Box(Modifier.fillMaxSize().background(c), contentAlignment = Alignment.Center) {
                    Text(if (dx < 0) "TRASH" else "SIMPAN", color = Color.White, style = MaterialTheme.typography.headlineLarge)
                }
            }
        }
        Text(item.name, style = MaterialTheme.typography.titleSmall)
        reasonOf(item).takeIf { it.isNotEmpty() }?.let {
            Text("Alasan: $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
        Text(
            "${formatSize(item.size)} · ${DateFormat.getDateInstance().format(Date(item.dateTaken))} · ${item.folder}",
            style = MaterialTheme.typography.bodySmall,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { decide(true) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f),
            ) { Text("← Trash") }
            OutlinedButton(onClick = { onPreview(item) }) { Text("Preview") }
            Button(onClick = { decide(false) }, modifier = Modifier.weight(1f)) { Text("Simpan →") }
        }
    }
}
