package com.example.threatlens.ui.screens.watchlist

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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.threatlens.model.SavedLocalFile
import com.example.threatlens.model.WatchlistItem
import com.example.threatlens.ui.components.ConfirmActionDialog
import com.example.threatlens.ui.components.EmptyStateView
import com.example.threatlens.ui.components.SearchBarField
import com.example.threatlens.ui.components.StatusBadge
import com.example.threatlens.ui.theme.CyberNavyPrimary
import com.example.threatlens.ui.theme.StatusRejected
import com.example.threatlens.ui.theme.TextSecondary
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
        topBar = {
            TopAppBar(
                title = { Text("Threat Watchlist", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSavedFiles) {
                        Icon(Icons.Default.Folder, contentDescription = "File Tersimpan")
                    }
                    IconButton(onClick = { watchlistViewModel.saveWatchlistLocally() }) {
                        Icon(Icons.Default.Download, contentDescription = "Simpan Watchlist Lokal")
                    }
                }
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = CyberNavyPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Watchlist", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            SearchBarField(
                query = searchText,
                onQueryChange = {
                    searchText = it
                    watchlistViewModel.loadWatchlist(it, dangerFilter)
                },
                placeholder = "Cek URL, domain, nomor HP, atau file..."
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(null to "Semua", "kritis" to "Kritis", "tinggi" to "Tinggi", "sedang" to "Sedang", "rendah" to "Rendah").forEach { (value, label) ->
                    FilterChip(
                        selected = dangerFilter == value,
                        onClick = {
                            dangerFilter = value
                            watchlistViewModel.loadWatchlist(searchText, value)
                        },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.items.isEmpty()) {
                EmptyStateView(message = "Indikator ancaman tidak ditemukan di Threat Watchlist.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.items, key = { it.idWatchlist }) { item ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.jenisIndikator,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyberNavyPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusBadge(label = item.tingkatBahaya)
                                        StatusBadge(label = if (item.statusAktif) "aktif" else "nonaktif")
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.indikatorAncaman,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!item.reportJudul.isNullOrBlank()) {
                                    Text(
                                        text = "Sumber Laporan: ${item.reportJudul}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (isAdmin) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = { editingItem = item }) { Text("Edit") }
                                        TextButton(onClick = { deletingItem = item }) {
                                            Text("Hapus", color = StatusRejected)
                                        }
                                    }
                                }
                            }
                        }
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
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = indikator,
                    onValueChange = { indikator = it },
                    label = { Text("Indikator Ancaman *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it },
                    label = { Text("Jenis (URL / Domain / Telepon / Aplikasi) *") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("rendah", "sedang", "tinggi", "kritis").forEach { lvl ->
                        FilterChip(
                            selected = bahaya == lvl,
                            onClick = { bahaya = lvl },
                            label = { Text(lvl) }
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
            Button(onClick = { onSave(indikator, jenis, bahaya, aktif) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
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
        topBar = {
            TopAppBar(
                title = { Text("File Tersimpan Lokal", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.savedFiles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    message = "Belum ada ringkasan laporan atau Threat Watchlist yang disimpan di perangkat.",
                    icon = Icons.Default.FolderOpen
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(uiState.savedFiles, key = { it.fileName }) { file ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { previewFile = file },
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = CyberNavyPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.fileName, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${file.sizeBytes} bytes • Ketuk untuk membaca offline",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            IconButton(onClick = { deletingFile = file }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusRejected)
                            }
                        }
                    }
                }
            }
        }
    }

    if (previewFile != null) {
        AlertDialog(
            onDismissRequest = { previewFile = null },
            title = { Text(previewFile!!.fileName, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(previewFile!!.content, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = { previewFile = null }) { Text("Tutup") }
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
