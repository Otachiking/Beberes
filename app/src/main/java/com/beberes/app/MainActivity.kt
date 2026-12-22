package com.beberes.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.beberes.app.domain.formatSize
import com.beberes.app.ui.HomeViewModel

class MainActivity : ComponentActivity() {
    private val vm: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) { HomeScreen() }
            }
        }
    }

    private val permissions = arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_AUDIO,
    )

    @Composable
    private fun HomeScreen() {
        val state by vm.state.collectAsState()
        var granted by remember { mutableStateOf(hasPermission()) }
        val launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { granted = hasPermission(); if (granted) vm.scan() }

        LazyColumn(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Beberes", style = MaterialTheme.typography.headlineMedium) }
            item {
                Button(
                    onClick = { if (granted) vm.scan() else launcher.launch(permissions) },
                    enabled = !state.scanning,
                ) { Text(if (state.scanning) "Scanning..." else if (granted) "Scan media" else "Beri izin & scan") }
            }
            item { Text("Per tipe", style = MaterialTheme.typography.titleMedium) }
            items(state.types) { t ->
                StatCard(t.type.replaceFirstChar { it.uppercase() }, t.count, t.totalSize)
            }
            item { Text("Folder terbesar", style = MaterialTheme.typography.titleMedium) }
            items(state.folders) { f -> StatCard(f.folder, f.count, f.totalSize) }
        }
    }

    @Composable
    private fun StatCard(title: String, count: Int, size: Long) {
        Card(Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(12.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, Modifier.weight(1f))
                Column { Text("$count item"); Text(formatSize(size)) }
            }
        }
    }

    private fun hasPermission() = permissions.all {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }
}
