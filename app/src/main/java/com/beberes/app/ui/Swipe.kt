package com.beberes.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import android.net.Uri
import android.util.Size
import com.beberes.app.data.MediaItemEntity
import com.beberes.app.domain.formatSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date
import kotlin.math.abs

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

/**
 * Swipe kiri = Trash, kanan = Simpan. Kartu mengikuti jari, terbang keluar dengan animasi saat lewat
 * ambang (atau saat tombol ditekan), kembali dengan pegas bila dilepas sebelum ambang.
 * Kartu berikutnya muncul dengan efek membesar. Keputusan dieksekusi saat Selesai (satu dialog Trash).
 */
@Composable
fun SwipeContent(
    items: List<MediaItemEntity>,
    onDone: (trash: List<MediaItemEntity>, keptIds: List<Long>) -> Unit,
    onPreview: (MediaItemEntity) -> Unit,
    reasonOf: (MediaItemEntity) -> String,
    keeperOf: (MediaItemEntity) -> MediaItemEntity? = { null },
    onPreviewKeeper: (MediaItemEntity) -> Unit = {},
) {
    var index by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    val trash = remember { mutableStateListOf<MediaItemEntity>() }
    val kept = remember { mutableStateListOf<Long>() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    if (index >= items.size) {
        LaunchedEffect(Unit) { onDone(trash.toList(), kept.toList()) }
        return
    }
    val item = items[index]
    val offsetX = remember(index) { Animatable(0f) }
    val enter = remember(index) { Animatable(if (index == 0) 1f else 0.88f) }
    LaunchedEffect(index) { enter.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)) }

    val threshold = 280f
    val fling = 1400f

    fun decide(toTrash: Boolean) {
        if (busy) return
        busy = true
        scope.launch {
            haptic.performHapticFeedback(if (toTrash) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
            offsetX.animateTo(if (toTrash) -fling else fling, tween(durationMillis = 220))
            if (toTrash) trash += item else kept += item.id
            index++
            busy = false
        }
    }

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
                .graphicsLayer {
                    translationX = offsetX.value
                    rotationZ = offsetX.value / 40f
                    scaleX = enter.value
                    scaleY = enter.value
                    alpha = (1f - (abs(offsetX.value) - fling / 2).coerceAtLeast(0f) / (fling / 2)).coerceIn(0f, 1f)
                }
                .pointerInput(index) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val x = offsetX.value
                            when {
                                x > threshold -> decide(false)
                                x < -threshold -> decide(true)
                                else -> scope.launch { offsetX.animateTo(0f, spring(dampingRatio = 0.6f)) }
                            }
                        },
                        onDragCancel = { scope.launch { offsetX.animateTo(0f, spring()) } },
                    ) { change, amount ->
                        change.consume()
                        if (!busy) scope.launch { offsetX.snapTo(offsetX.value + amount) }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            val bmp = rememberThumb(item, 1024)
            bmp?.let { Image(it, item.name, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
                ?: Text(item.type)
            val progress = (abs(offsetX.value) / threshold).coerceIn(0f, 1f)
            if (progress > 0.02f) {
                val c = if (offsetX.value < 0) Color(0xD32F2F) else Color(0x2E7D32)
                Box(
                    Modifier.fillMaxSize().background(c.copy(alpha = 0.55f * progress)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (offsetX.value < 0) "TRASH" else "SIMPAN",
                        color = Color.White.copy(alpha = progress),
                        style = MaterialTheme.typography.headlineLarge,
                    )
                }
            }
        }
        Text(item.name, style = MaterialTheme.typography.titleSmall)
        reasonOf(item).takeIf { it.isNotEmpty() }?.let {
            Text("Alasan: $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
        keeperOf(item)?.let { keeper ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Pembanding: ${keeper.name} (${formatSize(keeper.size)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { onPreviewKeeper(keeper) }) { Text("Lihat asli") }
            }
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
