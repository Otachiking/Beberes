package com.beberes.app.ui

import android.net.Uri
import android.util.Size
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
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
    val enter = remember(index) { Animatable(if (index == 0) 1f else 0.90f) }
    LaunchedEffect(index) {
        enter.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }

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

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header + progress
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${index + 1} / ${items.size}  ·  Trash ${trash.size} (${formatSize(trash.sumOf { it.size })})  ·  Simpan ${kept.size}",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { onDone(trash.toList(), kept.toList()) }) { Text("Selesai") }
            }
            LinearProgressIndicator(
                progress = { (index.toFloat() / items.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
            )
        }

        // Swipe Card
        OutlinedCard(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.outlinedCardColors(containerColor = Color(0xFF0B1120)),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = offsetX.value
                    rotationZ = offsetX.value / 42f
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
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val bmp = rememberThumb(item, 1024)
                bmp?.let { Image(it, item.name, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
                    ?: Text(item.type.uppercase(), color = Color.White)
                val progress = (abs(offsetX.value) / threshold).coerceIn(0f, 1f)
                if (progress > 0.02f) {
                    val c = if (offsetX.value < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    Box(
                        Modifier.fillMaxSize().background(c.copy(alpha = 0.50f * progress)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                if (offsetX.value < 0) Icons.Rounded.DeleteOutline else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = progress),
                                modifier = Modifier.size(56.dp),
                            )
                            Text(
                                if (offsetX.value < 0) "TRASH" else "SIMPAN",
                                color = Color.White.copy(alpha = progress),
                                style = MaterialTheme.typography.headlineMedium,
                            )
                        }
                    }
                }
            }
        }

        // Info panel
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    "${formatSize(item.size)} · ${DateFormat.getDateInstance().format(Date(item.dateTaken))} · ${item.folder}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                reasonOf(item).takeIf { it.isNotEmpty() }?.let { reason ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(15.dp))
                        Text(reason, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
                keeperOf(item)?.let { keeper ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                            Text(
                                "Asli: ${keeper.name} (${formatSize(keeper.size)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                            )
                        }
                        TextButton(onClick = { onPreviewKeeper(keeper) }) { Text("Lihat asli") }
                    }
                }
            }
        }

        // Action buttons
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { decide(true) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Trash")
            }
            OutlinedButton(
                onClick = { onPreview(item) },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.height(48.dp),
            ) {
                Icon(Icons.Rounded.Visibility, contentDescription = "Preview", modifier = Modifier.size(20.dp))
            }
            Button(
                onClick = { decide(false) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Simpan")
            }
        }
    }
}
