package com.example.threatlens.ui.screens.watchlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.threatlens.model.SavedLocalFile
import com.example.threatlens.model.WatchlistItem
import com.example.threatlens.ui.components.*
import com.example.threatlens.ui.theme.*
import com.example.threatlens.viewmodel.WatchlistViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    isAdmin: Boolean,
    showBackButton: Boolean = false,
    watchlistViewModel: WatchlistViewModel,
    onOpenSavedFiles: () -> Unit,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by watchlistViewModel.uiState.collectAsState()
    var searchText by remember { mutableStateOf("") }
    var dangerFilter by remember { mutableStateOf<String?>(null) }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WatchlistItem?>(null) }
    var deletingItem by remember { mutableStateOf<WatchlistItem?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        watchlistViewModel.loadWatchlist()
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            watchlistViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            watchlistViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = SurfaceCanvas,
        topBar = {
            Column(modifier = Modifier.background(SurfacePaper)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfacePaper),
                    title = {
                        Text(
                            text = "Threat Watchlist",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    },
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(onClick = onNavigateBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = onOpenSavedFiles) {
                            Icon(Icons.Default.Folder, contentDescription = "File Tersimpan", tint = TextPrimary)
                        }
                        IconButton(onClick = { watchlistViewModel.saveWatchlistLocally() }) {
                            Icon(Icons.Default.Download, contentDescription = "Simpan Watchlist Lokal", tint = TextPrimary)
                        }
                    }
                )
                HairlineDivider()
            }
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    containerColor = BrandIndigo,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Watchlist")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfacePaper)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SearchBarField(
                    query = searchText,
                    onQueryChange = {
                        searchText = it
                        watchlistViewModel.loadWatchlist(it, dangerFilter)
                    },
                    placeholder = "Cek URL, domain, nomor HP, atau file..."
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        null to "Semua",
                        "kritis" to "Kritis",
                        "tinggi" to "Tinggi",
                        "sedang" to "Sedang",
                        "rendah" to "Rendah"
                    ).forEach { (value, label) ->
                        SharpFilterTab(
                            label = label,
                            selected = dangerFilter == value,
                            onClick = {
                                dangerFilter = value
                                watchlistViewModel.loadWatchlist(searchText, value)
                            }
                        )
                    }
                }
            }

            HairlineDivider()

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = BrandIndigo)
                }
            } else if (uiState.items.isEmpty()) {
                EmptyStateView(
                    code = "INDICATOR_NOT_FOUND",
                    message = "Indikator ancaman tidak ditemukan di Threat Watchlist."
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 84.dp)) {
                    items(uiState.items, key = { it.idWatchlist }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfacePaper)
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionEyebrow(text = item.jenisIndikator, color = TextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(label = item.tingkatBahaya)
                                    StatusBadge(label = if (item.statusAktif) "aktif" else "nonaktif")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            IndicatorCodeLine(text = item.indikatorAncaman)
                            if (!item.reportJudul.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Sumber: ${item.reportJudul}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            if (isAdmin) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { editingItem = item }) {
                                        Text("Edit", color = CyberNavyPrimary)
                                    }
                                    TextButton(onClick = { deletingItem = item }) {
                                        Text("Hapus", color = StatusRejected)
                                    }
                                }
                            }
                        }
                        HairlineDivider()
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        WatchlistFormDialog(
            title = "Tambah Threat Watchlist",
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { ind, jenis, bahaya, aktif ->
                watchlistViewModel.createWatchlist(ind, jenis, bahaya, aktif)
                showAddDialog = false
            }
        )
    }

    if (editingItem != null) {
        WatchlistFormDialog(
            title = "Edit Threat Watchlist",
            initial = editingItem,
            onDismiss = { editingItem = null },
            onSave = { ind, jenis, bahaya, aktif ->
                watchlistViewModel.updateWatchlist(editingItem!!.idWatchlist, ind, jenis, bahaya, aktif)
                editingItem = null
            }
        )
    }

    if (deletingItem != null) {
        ConfirmActionDialog(
            title = "Hapus Entri Watchlist",
            message = "Apakah Anda yakin ingin menghapus '${deletingItem!!.indikatorAncaman}' dari Threat Watchlist?",
            confirmText = "Hapus",
            onConfirm = {
                watchlistViewModel.deleteWatchlist(deletingItem!!.idWatchlist)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@Composable
private fun WatchlistFormDialog(
    title: String,
    initial: WatchlistItem?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean) -> Unit
) {
    var indikator by remember { mutableStateOf(initial?.indikatorAncaman ?: "") }
    var jenis by remember { mutableStateOf(initial?.jenisIndikator ?: "URL") }
    var bahaya by remember { mutableStateOf(initial?.tingkatBahaya ?: "tinggi") }
    var aktif by remember { mutableStateOf(initial?.statusAktif ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(8.dp),
        containerColor = SurfacePaper,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = indikator,
                    onValueChange = { if (it.length <= InputLimits.MAX_INDICATOR) indikator = it },
                    label = { Text("Indikator Ancaman *") },
                    supportingText = { FieldCounterText(current = indikator.length, max = InputLimits.MAX_INDICATOR) },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp)
                )
                OutlinedTextField(
                    value = jenis,
                    onValueChange = { if (it.length <= InputLimits.MAX_INDICATOR_TYPE) jenis = it },
                    label = { Text("Jenis (URL / Domain / Telepon / Aplikasi) *") },
                    supportingText = { FieldCounterText(current = jenis.length, max = InputLimits.MAX_INDICATOR_TYPE) },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp)
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("rendah", "sedang", "tinggi", "kritis").forEach { lvl ->
                        SharpFilterTab(
                            label = lvl.uppercase(),
                            selected = bahaya == lvl,
                            onClick = { bahaya = lvl }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = aktif, onCheckedChange = { aktif = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (aktif) "Status: Aktif" else "Status: Nonaktif")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(indikator, jenis, bahaya, aktif) },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedFilesScreen(
    watchlistViewModel: WatchlistViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by watchlistViewModel.uiState.collectAsState()
    var previewFile by remember { mutableStateOf<SavedLocalFile?>(null) }
    var deletingFile by remember { mutableStateOf<SavedLocalFile?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        watchlistViewModel.loadSavedFiles()
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            watchlistViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            watchlistViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = SurfaceCanvas,
        topBar = {
            Column(modifier = Modifier.background(SurfacePaper)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfacePaper),
                    title = {
                        Text(
                            text = "File Tersimpan Lokal",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                        }
                    }
                )
                HairlineDivider()
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.savedFiles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyStateView(
                    code = "STORAGE_EMPTY",
                    message = "Belum ada ringkasan laporan atau Threat Watchlist yang disimpan di perangkat."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(uiState.savedFiles, key = { it.fileName }) { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfacePaper)
                            .clickable { previewFile = file }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = file.fileName,
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = MonoFontFamily,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${file.sizeBytes} bytes · Ketuk untuk membaca offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        IconButton(onClick = { deletingFile = file }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusRejected)
                        }
                    }
                    HairlineDivider()
                }
            }
        }
    }

    if (previewFile != null) {
        AlertDialog(
            onDismissRequest = { previewFile = null },
            shape = RoundedCornerShape(8.dp),
            containerColor = SurfacePaper,
            title = {
                Text(
                    previewFile!!.fileName,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = MonoFontFamily
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        previewFile!!.content,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MonoFontFamily,
                        color = TextPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { previewFile = null }) { Text("Tutup", color = BrandIndigo) }
            }
        )
    }

    if (deletingFile != null) {
        ConfirmActionDialog(
            title = "Hapus File Lokal",
            message = "Apakah Anda yakin ingin menghapus file '${deletingFile!!.fileName}'?",
            confirmText = "Hapus",
            onConfirm = {
                watchlistViewModel.deleteSavedFile(deletingFile!!.fileName)
                deletingFile = null
            },
            onDismiss = { deletingFile = null }
        )
    }
}
