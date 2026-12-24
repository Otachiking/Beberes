package com.beberes.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.beberes.app.domain.formatSize
import java.io.File
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.beberes.app.data.MediaItemEntity
import com.beberes.app.ui.AppPalette
import com.beberes.app.ui.BeberesTheme
import com.beberes.app.ui.DetailActions
import com.beberes.app.ui.ThemeMode
import com.beberes.app.ui.DetailContent
import com.beberes.app.ui.HomeContent
import com.beberes.app.ui.HomeViewModel
import com.beberes.app.ui.MessageBanner
import com.beberes.app.ui.PreviewDialog
import com.beberes.app.ui.SettingsDialog
import com.beberes.app.ui.SwipeContent
import com.beberes.app.ui.TrashActions
import com.beberes.app.ui.TrashContent

class MainActivity : ComponentActivity() {
    private val vm: HomeViewModel by viewModels()
    private var pending: List<MediaItemEntity> = emptyList()

    private val permissions = arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_AUDIO,
    )

    private val trashLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        if (it.resultCode == Activity.RESULT_OK) vm.onTrashed(pending)
    }
    private val restoreLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        if (it.resultCode == Activity.RESULT_OK) vm.onRestored()
    }
    private var pendingTrashScreen: List<MediaItemEntity> = emptyList()
    private var pendingDeleteFiles = mutableStateOf<List<MediaItemEntity>>(emptyList())
    private val trashRestoreLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        if (it.resultCode == Activity.RESULT_OK) vm.onTrashRestored(pendingTrashScreen)
    }
    private val deleteLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        if (it.resultCode == Activity.RESULT_OK) vm.onPermanentlyDeleted(pendingTrashScreen)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by vm.state.collectAsState()
            var previewPalette by remember { mutableStateOf<AppPalette?>(null) }
            var previewThemeMode by remember { mutableStateOf<ThemeMode?>(null) }
            BeberesTheme(
                palette = previewPalette ?: state.palette,
                themeMode = previewThemeMode ?: state.themeMode,
            ) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    var granted by remember { mutableStateOf(hasPermission()) }
                    var previewItem by remember { mutableStateOf<MediaItemEntity?>(null) }
                    var previewBadge by remember { mutableStateOf<String?>(null) }
                    var showSettings by remember { mutableStateOf(false) }
                    val permLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestMultiplePermissions()
                    ) { granted = hasPermission(); if (granted) vm.scan() }

                    val detail = state.detail
                    val trashScreen = state.trash
                    BackHandler(enabled = trashScreen != null) {
                        if (trashScreen!!.selected.isNotEmpty()) vm.trashClearSelection() else vm.closeTrash()
                    }
                    BackHandler(enabled = detail != null && trashScreen == null) {
                        if (detail!!.selected.isNotEmpty()) vm.clearSelection() else vm.close()
                    }
                    Column(Modifier.fillMaxSize().statusBarsPadding()) {
                        MessageBanner(state.message, state.canUndo, ::undo, vm::dismissMessage)
                        Column(Modifier.weight(1f)) {
                            if (trashScreen != null) {
                                TrashContent(
                                    trashScreen,
                                    TrashActions(
                                        onBack = vm::closeTrash,
                                        onPreview = { previewBadge = "DI TRASH"; previewItem = it },
                                        onToggle = vm::toggleTrashSelect,
                                        onSelectAll = vm::trashSelectAll, onClear = vm::trashClearSelection,
                                        onRestore = { restoreFromTrash(trashScreen.selectedItems) },
                                        onDelete = { deletePermanently(trashScreen.selectedItems) },
                                        onSort = vm::setTrashSort,
                                    ),
                                )
                            } else if (detail == null) {
                                HomeContent(
                                    state, granted,
                                    onScan = { if (granted) vm.scan() else permLauncher.launch(permissions) },
                                    onOpen = { vm.open(it.spec) },
                                    onFindDup = vm::findDuplicates,
                                    onResetKept = vm::resetKept,
                                    onQuick = vm::quickSession,
                                    onQuality = vm::analyzeQuality,
                                    onOpenTrash = vm::openTrash,
                                    onOpenSettings = { showSettings = true },
                                    onRequestAllFiles = ::requestAllFilesAccess,
                                )
                            } else if (detail.swipe) {
                                BackHandler { vm.finishSwipe(emptyList()) }
                                SwipeContent(
                                    detail.items,
                                    onDone = { toTrash, kept ->
                                        vm.finishSwipe(kept)
                                        if (toTrash.isNotEmpty()) trash(toTrash)
                                    },
                                    onPreview = { previewBadge = null; previewItem = it },
                                    reasonOf = { detail.reasonById[it.id] ?: detail.spec.reason },
                                    keeperOf = { detail.keeperById[it.id] },
                                    onPreviewKeeper = { previewBadge = "PEMBANDING (DIPERTAHANKAN)"; previewItem = it },
                                )
                            } else {
                                DetailContent(
                                    detail,
                                    DetailActions(
                                        onBack = vm::close, onTime = vm::setTime, onBatch = vm::setBatch,
                                        onSort = vm::setSort, onPreview = { previewBadge = null; previewItem = it }, onToggle = vm::toggleSelect,
                                        onSelectAll = vm::selectAllShown, onClear = vm::clearSelection,
                                        onTrash = { trash(detail.selectedItems) },
                                        onSwipe = vm::startSwipe,
                                    ),
                                )
                            }
                        }
                    }
                    previewItem?.let { item ->
                        val keeper = if (previewBadge == null) detail?.keeperById?.get(item.id) else null
                        PreviewDialog(
                            item = item,
                            badge = previewBadge,
                            keeper = keeper,
                            onViewKeeper = { k ->
                                previewBadge = "PEMBANDING (DIPERTAHANKAN)"
                                previewItem = k
                            },
                            onDismiss = { previewItem = null; previewBadge = null },
                            onOpenExternal = {
                                previewItem = null
                                previewBadge = null
                                previewExternal(it)
                            },
                        )
                    }
                    if (showSettings) {
                        SettingsDialog(
                            initialBlur = state.blurThreshold,
                            initialDark = state.darkThreshold,
                            initialNearDup = state.nearDupDistance,
                            initialDupScope = state.dupScope,
                            initialPalette = state.palette,
                            initialThemeMode = state.themeMode,
                            onPreviewTheme = { p, m ->
                                previewPalette = p
                                previewThemeMode = m
                            },
                            onDismiss = {
                                previewPalette = null
                                previewThemeMode = null
                                showSettings = false
                            },
                            onSave = { b, d, n, scope, p, m ->
                                previewPalette = null
                                previewThemeMode = null
                                showSettings = false
                                vm.updateThresholds(b, d, n, scope, p, m)
                            },
                        )
                    }
                    val filesToDelete = pendingDeleteFiles.value
                    if (filesToDelete.isNotEmpty()) {
                        AlertDialog(
                            onDismissRequest = { pendingDeleteFiles.value = emptyList() },
                            title = { Text("Hapus ${filesToDelete.size} file?") },
                            text = {
                                Text(
                                    "File dokumen/arsip (${formatSize(filesToDelete.sumOf { it.size })}) tidak memakai Trash sistem dan akan dihapus permanen."
                                )
                            },
                            confirmButton = {
                                Button(onClick = {
                                    pendingDeleteFiles.value = emptyList()
                                    vm.deleteFiles(filesToDelete)
                                }) { Text("Hapus") }
                            },
                            dismissButton = {
                                TextButton(onClick = { pendingDeleteFiles.value = emptyList() }) { Text("Batal") }
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshAccess()
    }

    private fun requestAllFilesAccess() {
        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            .setData(Uri.parse("package:$packageName"))
        runCatching { startActivity(intent) }
            .onFailure {
                runCatching { startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
            }
    }

    private fun previewExternal(item: MediaItemEntity) {
        val contentUri = if (item.type == "file") {
            runCatching {
                FileProvider.getUriForFile(this, "$packageName.fileprovider", File(item.uri))
            }.getOrElse {
                Toast.makeText(this, "Tidak bisa membuka file ini", Toast.LENGTH_SHORT).show()
                return
            }
        } else {
            Uri.parse(item.uri)
        }
        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(contentUri, item.mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { startActivity(intent) }
            .onFailure { Toast.makeText(this, "Tidak ada aplikasi untuk membuka file ini", Toast.LENGTH_SHORT).show() }
    }

    /** Dialog konfirmasi sistem muncul sekali untuk seluruh batch media; file non-media lewat dialog konfirmasi. */
    private fun trash(items: List<MediaItemEntity>) {
        if (items.isEmpty()) return
        val mediaItems = items.filter { it.type != "file" }
        val fileItems = items.filter { it.type == "file" }
        if (fileItems.isNotEmpty()) pendingDeleteFiles.value = fileItems
        if (mediaItems.isNotEmpty()) {
            pending = mediaItems
            val pi = MediaStore.createTrashRequest(contentResolver, mediaItems.map { Uri.parse(it.uri) }, true)
            trashLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
        }
    }

    private fun restoreFromTrash(items: List<MediaItemEntity>) {
        if (items.isEmpty()) return
        pendingTrashScreen = items
        val pi = MediaStore.createTrashRequest(contentResolver, items.map { Uri.parse(it.uri) }, false)
        trashRestoreLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
    }

    /** Hapus permanen: dialog konfirmasi sistem, tidak bisa di-undo. */
    private fun deletePermanently(items: List<MediaItemEntity>) {
        if (items.isEmpty()) return
        pendingTrashScreen = items
        val pi = MediaStore.createDeleteRequest(contentResolver, items.map { Uri.parse(it.uri) })
        deleteLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
    }

    private fun undo() {
        val items = vm.lastTrashedItems()
        if (items.isEmpty()) return
        val pi = MediaStore.createTrashRequest(contentResolver, items.map { Uri.parse(it.uri) }, false)
        restoreLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
    }

    private fun hasPermission() = permissions.all {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }
}
