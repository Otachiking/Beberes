package com.beberes.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
    onDismiss: () -> Unit,
    onSave: (blur: Float, dark: Float, nearDup: Int, dupScope: DupScope) -> Unit,
) {
    var blur by remember { mutableFloatStateOf(initialBlur) }
    var dark by remember { mutableFloatStateOf(initialDark) }
    var nearDup by remember { mutableIntStateOf(initialNearDup) }
    var dupScope by remember { mutableStateOf(initialDupScope) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur ambang deteksi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    }) { Text("Reset default") }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(blur, dark, nearDup, dupScope) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
