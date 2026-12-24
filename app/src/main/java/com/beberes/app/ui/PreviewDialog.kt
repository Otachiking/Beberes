package com.beberes.app.ui

import android.graphics.ImageDecoder
import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.beberes.app.data.MediaItemEntity
import com.beberes.app.domain.formatSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date
import kotlin.math.max

/**
 * Preview bawaan ringan (foto, video, audio) memakai API framework Android saja
 * — nol library tambahan. Kontrol video & audio selalu selebar dialog (nyaman di portrait & landscape).
 */
@Composable
fun PreviewDialog(
    item: MediaItemEntity,
    onDismiss: () -> Unit,
    onOpenExternal: (MediaItemEntity) -> Unit,
    badge: String? = null,
    keeper: MediaItemEntity? = null,
    onViewKeeper: (MediaItemEntity) -> Unit = {},
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                badge?.let {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                when (item.type) {
                    "image" -> ImagePreview(item)
                    "video" -> VideoPreview(item)
                    "audio" -> AudioPreview(item)
                    "file" -> Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                item.name.substringAfterLast('.', "FILE").uppercase().take(6),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                "Tekan 'Buka di app lain' untuk membuka file ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    else -> Text("Format tidak didukung untuk preview bawaan.")
                }
                Text(
                    "${formatSize(item.size)} · ${DateFormat.getDateInstance().format(Date(item.dateTaken))}\n${item.folder}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                keeper?.let { k ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                "Asli: ${k.name} (${formatSize(k.size)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                            )
                        }
                        TextButton(onClick = { onViewKeeper(k) }) { Text("Lihat asli") }
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { onOpenExternal(item) }) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Buka di app lain")
                    }
                    Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Tutup") }
                }
            }
        }
    }
}

@Composable
private fun ImagePreview(item: MediaItemEntity) {
    val context = LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, item.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val src = ImageDecoder.createSource(context.contentResolver, Uri.parse(item.uri))
                ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                    val maxDim = max(info.size.width, info.size.height)
                    if (maxDim > 1600) {
                        val scale = 1600f / maxDim
                        decoder.setTargetSize(
                            (info.size.width * scale).toInt().coerceAtLeast(1),
                            (info.size.height * scale).toInt().coerceAtLeast(1),
                        )
                    }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }.asImageBitmap()
            }.getOrNull()
        }
    }
    Box(
        Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF0B1120)),
        contentAlignment = Alignment.Center,
    ) {
        bmp?.let {
            Image(it, item.name, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } ?: Text("Memuat foto...", color = Color.White, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun VideoPreview(item: MediaItemEntity) {
    val uri = remember(item.uri) { Uri.parse(item.uri) }
    var videoView by remember { mutableStateOf<VideoView?>(null) }
    var playing by remember { mutableStateOf(false) }
    var posMs by remember { mutableIntStateOf(0) }
    var durMs by remember { mutableIntStateOf(item.durationMs.toInt().coerceAtLeast(1)) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(videoView, playing) {
        while (playing) {
            videoView?.let { v ->
                posMs = runCatching { v.currentPosition }.getOrDefault(posMs)
                if (v.duration > 0) durMs = v.duration
            }
            delay(200)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF0B1120)),
            contentAlignment = Alignment.Center,
        ) {
            if (failed) {
                Text("Video tidak bisa diputar. Coba 'Buka di app lain'.", color = Color.White, style = MaterialTheme.typography.bodySmall)
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(uri)
                            setOnPreparedListener { mp ->
                                mp.isLooping = false
                                durMs = duration.coerceAtLeast(1)
                                start()
                                playing = true
                            }
                            setOnCompletionListener {
                                playing = false
                                posMs = durMs
                            }
                            setOnErrorListener { _, _, _ ->
                                failed = true
                                playing = false
                                true
                            }
                            videoView = this
                        }
                    },
                    onRelease = { view ->
                        view.stopPlayback()
                        videoView = null
                    },
                )
            }
        }
        if (!failed) {
            Slider(
                value = posMs.coerceIn(0, durMs).toFloat(),
                onValueChange = { v ->
                    posMs = v.toInt()
                    runCatching { videoView?.seekTo(posMs) }
                },
                valueRange = 0f..durMs.toFloat(),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${formatMs(posMs)} / ${formatMs(durMs)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            val target = (posMs - 5000).coerceAtLeast(0)
                            posMs = target
                            runCatching { videoView?.seekTo(target) }
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) { Icon(Icons.Rounded.Replay5, contentDescription = "-5d", modifier = Modifier.size(18.dp)) }
                    Button(
                        onClick = {
                            videoView?.let { v ->
                                if (playing) {
                                    runCatching { v.pause() }
                                    playing = false
                                } else {
                                    if (posMs >= durMs - 100) { posMs = 0; runCatching { v.seekTo(0) } }
                                    runCatching { v.start() }
                                    playing = true
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playing) "Jeda" else "Putar",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val target = (posMs + 5000).coerceAtMost(durMs)
                            posMs = target
                            runCatching { videoView?.seekTo(target) }
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) { Icon(Icons.Rounded.Forward5, contentDescription = "+5d", modifier = Modifier.size(18.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AudioPreview(item: MediaItemEntity) {
    val context = LocalContext.current
    var playing by remember { mutableStateOf(false) }
    var posMs by remember { mutableIntStateOf(0) }
    var durMs by remember { mutableIntStateOf(item.durationMs.toInt().coerceAtLeast(1)) }
    var failed by remember { mutableStateOf(false) }

    val player = remember(item.uri) {
        runCatching {
            MediaPlayer().apply {
                setDataSource(context, Uri.parse(item.uri))
                prepare()
            }
        }.getOrNull()
    }

    DisposableEffect(player) {
        if (player == null) {
            failed = true
        } else {
            durMs = player.duration.coerceAtLeast(1)
            player.setOnCompletionListener {
                playing = false
                posMs = 0
                runCatching { player.seekTo(0) }
            }
            runCatching { player.start(); playing = true }
        }
        onDispose {
            runCatching {
                if (player?.isPlaying == true) player.stop()
                player?.release()
            }
        }
    }

    LaunchedEffect(player, playing) {
        while (playing && player != null) {
            posMs = runCatching { player.currentPosition }.getOrDefault(posMs)
            delay(200)
        }
    }

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (failed) {
            Text("Audio tidak bisa diputar. Coba 'Buka di app lain'.", style = MaterialTheme.typography.bodySmall)
        } else {
            Slider(
                value = posMs.coerceIn(0, durMs).toFloat(),
                onValueChange = { v ->
                    posMs = v.toInt()
                    runCatching { player?.seekTo(posMs) }
                },
                valueRange = 0f..durMs.toFloat(),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${formatMs(posMs)} / ${formatMs(durMs)}", style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        if (player != null) {
                            if (playing) {
                                runCatching { player.pause() }
                                playing = false
                            } else {
                                runCatching { player.start() }
                                playing = true
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (playing) "Jeda" else "Putar")
                }
            }
        }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val m = totalSec / 60
    val s = totalSec % 60
    return "%d:%02d".format(m, s)
}
