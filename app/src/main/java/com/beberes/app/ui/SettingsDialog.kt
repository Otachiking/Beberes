package com.beberes.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.beberes.app.domain.BLUR_THRESHOLD
import com.beberes.app.domain.DARK_THRESHOLD
import com.beberes.app.domain.DupScope
import com.beberes.app.domain.NEAR_DUP_MAX_DISTANCE
import kotlin.math.roundToInt

@Composable
fun SettingsDialog(
    initialBlur: Float,
    initialDark: Float,
    initialNearDup: Int,
    initialDupScope: DupScope,
    initialPalette: AppPalette,
    initialThemeMode: ThemeMode,
    onPreviewTheme: (AppPalette, ThemeMode) -> Unit,
    onDismiss: () -> Unit,
    onSave: (blur: Float, dark: Float, nearDup: Int, dupScope: DupScope, palette: AppPalette, themeMode: ThemeMode) -> Unit,
) {
    var blur by remember { mutableFloatStateOf(initialBlur) }
    var dark by remember { mutableFloatStateOf(initialDark) }
    var nearDup by remember { mutableIntStateOf(initialNearDup) }
    var dupScope by remember { mutableStateOf(initialDupScope) }
    var palette by remember { mutableStateOf(initialPalette) }
    var themeMode by remember { mutableStateOf(initialThemeMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Preferensi & Deteksi") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Palet warna:", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppPalette.entries.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { p ->
                                val selected = p == palette
                                Surface(
                                    onClick = {
                                        palette = p
                                        onPreviewTheme(p, themeMode)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(p.previewPrimary)
                                                .border(2.dp, p.previewSurface, CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = p.light.onPrimary,
                                                    modifier = Modifier.size(12.dp),
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            p.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text("Mode tampilan:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = mode == themeMode,
                            onClick = {
                                themeMode = mode
                                onPreviewTheme(palette, mode)
                            },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(10.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text("Scan duplikat untuk:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DupScope.entries) { scope ->
                        FilterChip(
                            selected = scope == dupScope,
                            onClick = { dupScope = scope },
                            label = { Text(scope.label, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(10.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text("Buram (Laplacian < ${blur.roundToInt()})", style = MaterialTheme.typography.labelLarge)
                Text("Makin besar = makin banyak foto terdeteksi buram.", style = MaterialTheme.typography.bodySmall)
                Slider(value = blur, onValueChange = { blur = it }, valueRange = 10f..100f)

                Text("Gelap (kecerahan < ${dark.roundToInt()})", style = MaterialTheme.typography.labelLarge)
                Text("Skala 0 (hitam) – 255 (putih).", style = MaterialTheme.typography.bodySmall)
                Slider(value = dark, onValueChange = { dark = it }, valueRange = 10f..80f)

                Text("Foto mirip (jarak dHash ≤ $nearDup)", style = MaterialTheme.typography.labelLarge)
                Text("Makin besar = makin longgar (lebih banyak dianggap mirip).", style = MaterialTheme.typography.bodySmall)
                Slider(
                    value = nearDup.toFloat(),
                    onValueChange = { nearDup = it.roundToInt() },
                    valueRange = 2f..12f,
                    steps = 9,
                )

                Row(Modifier.fillMaxWidth()) {
                    TextButton(onClick = {
                        blur = BLUR_THRESHOLD.toFloat()
                        dark = DARK_THRESHOLD.toFloat()
                        nearDup = NEAR_DUP_MAX_DISTANCE
                        dupScope = DupScope.ALL
                        palette = AppPalette.OCEAN_INDIGO
                        themeMode = ThemeMode.SYSTEM
                        onPreviewTheme(palette, themeMode)
                    }) { Text("Reset default") }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(blur, dark, nearDup, dupScope, palette, themeMode) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
