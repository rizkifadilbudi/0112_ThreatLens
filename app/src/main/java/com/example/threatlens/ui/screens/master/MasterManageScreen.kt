package com.example.threatlens.ui.screens.master

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.threatlens.model.ReportNote
import com.example.threatlens.model.ThreatCategory
import com.example.threatlens.model.User
import com.example.threatlens.ui.components.ConfirmActionDialog
import com.example.threatlens.ui.components.EmptyStateView
import com.example.threatlens.ui.components.SearchBarField
import com.example.threatlens.ui.components.StatusBadge
import com.example.threatlens.ui.screens.reports.NoteFormDialog
import com.example.threatlens.ui.theme.CyberNavyPrimary
import com.example.threatlens.ui.theme.StatusRejected
import com.example.threatlens.ui.theme.TextSecondary
import com.example.threatlens.viewmodel.MasterViewModel
import com.example.threatlens.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterManageScreen(
    masterViewModel: MasterViewModel,
    reportViewModel: ReportViewModel
) {
    val masterState by masterViewModel.uiState.collectAsState()
    val reportState by reportViewModel.uiState.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Kategori", "Pengguna", "Verifikasi")

    var catSearch by remember { mutableStateOf("") }
    var userSearch by remember { mutableStateOf("") }
    var noteSearch by remember { mutableStateOf("") }

    var showAddCategory by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<ThreatCategory?>(null) }
    var deletingCategory by remember { mutableStateOf<ThreatCategory?>(null) }

    var showAddUser by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<User?>(null) }
    var deletingUser by remember { mutableStateOf<User?>(null) }

    var editingNote by remember { mutableStateOf<ReportNote?>(null) }
    var deletingNote by remember { mutableStateOf<ReportNote?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(selectedTab) {
        when (selectedTab) {
            0 -> masterViewModel.loadCategories(catSearch)
            1 -> masterViewModel.loadUsers(userSearch)
            2 -> reportViewModel.loadNotesHistory(noteSearch)
        }
    }

    LaunchedEffect(masterState.errorMessage, masterState.successMessage, reportState.errorMessage, reportState.successMessage) {
        masterState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            masterViewModel.clearMessages()
        }
        masterState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            masterViewModel.clearMessages()
        }
        reportState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            reportViewModel.clearMessages()
        }
        reportState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            reportViewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Kelola Master Data", fontWeight = FontWeight.Bold) })
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) showAddCategory = true else showAddUser = true
                    },
                    containerColor = CyberNavyPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = MaterialTheme.colorScheme.onPrimary)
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
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                0 -> {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SearchBarField(
                            query = catSearch,
                            onQueryChange = {
                                catSearch = it
                                masterViewModel.loadCategories(it)
                            },
                            placeholder = "Cari kategori ancaman..."
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (masterState.categories.isEmpty()) {
                            EmptyStateView(message = "Kategori tidak ditemukan.")
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 80.dp)
                            ) {
                                items(masterState.categories, key = { it.idCategory }) { cat ->
                                    Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(cat.namaKategori, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                                StatusBadge(label = cat.tingkatRisiko)
                                            }
                                            if (!cat.deskripsi.isNullOrBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(cat.deskripsi, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                TextButton(onClick = { editingCategory = cat }) { Text("Edit") }
                                                TextButton(onClick = { deletingCategory = cat }) {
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
                1 -> {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SearchBarField(
                            query = userSearch,
                            onQueryChange = {
                                userSearch = it
                                masterViewModel.loadUsers(it)
                            },
                            placeholder = "Cari nama atau email pengguna..."
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (masterState.users.isEmpty()) {
                            EmptyStateView(message = "Pengguna tidak ditemukan.")
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 80.dp)
                            ) {
                                items(masterState.users, key = { it.idUser }) { user ->
                                    Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(user.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                                StatusBadge(label = user.role)
                                            }
                                            Text(user.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                TextButton(onClick = { editingUser = user }) { Text("Edit") }
                                                TextButton(onClick = { deletingUser = user }) {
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
                2 -> {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SearchBarField(
                            query = noteSearch,
                            onQueryChange = {
                                noteSearch = it
                                reportViewModel.loadNotesHistory(it)
                            },
                            placeholder = "Cari keterangan, judul, atau target..."
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (reportState.notesHistory.isEmpty()) {
                            EmptyStateView(message = "Riwayat keterangan tidak ditemukan.")
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(reportState.notesHistory, key = { it.idNote }) { note ->
                                    Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = note.reportJudul ?: "Laporan #${note.idReport}",
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                StatusBadge(label = note.keputusan)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(note.keterangan, style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                text = "Admin: ${note.adminNama ?: "-"}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                TextButton(onClick = { editingNote = note }) { Text("Edit") }
                                                TextButton(onClick = { deletingNote = note }) {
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
        }
    }

    // Category Dialogs
    if (showAddCategory) {
        CategoryFormDialog(
            title = "Tambah Kategori Ancaman",
            initial = null,
            onDismiss = { showAddCategory = false },
            onSave = { nama, desc, risk ->
                masterViewModel.createCategory(nama, desc, risk)
                showAddCategory = false
            }
        )
    }
    if (editingCategory != null) {
        CategoryFormDialog(
            title = "Edit Kategori Ancaman",
            initial = editingCategory,
            onDismiss = { editingCategory = null },
            onSave = { nama, desc, risk ->
                masterViewModel.updateCategory(editingCategory!!.idCategory, nama, desc, risk)
                editingCategory = null
            }
        )
    }
    if (deletingCategory != null) {
        ConfirmActionDialog(
            title = "Hapus Kategori",
            message = "Apakah Anda yakin ingin menghapus kategori '${deletingCategory!!.namaKategori}'?",
            confirmText = "Hapus",
            onConfirm = {
                masterViewModel.deleteCategory(deletingCategory!!.idCategory)
                deletingCategory = null
            },
            onDismiss = { deletingCategory = null }
        )
    }

    // User Dialogs
    if (showAddUser) {
        UserFormDialog(
            title = "Tambah Pengguna",
            initial = null,
            onDismiss = { showAddUser = false },
            onSave = { nama, email, pass, role ->
                masterViewModel.createUser(nama, email, pass, role)
                showAddUser = false
            }
        )
    }
    if (editingUser != null) {
        UserFormDialog(
            title = "Edit Pengguna",
            initial = editingUser,
            onDismiss = { editingUser = null },
            onSave = { nama, email, pass, role ->
                masterViewModel.updateUser(editingUser!!.idUser, nama, email, role, pass)
                editingUser = null
            }
        )
    }
    if (deletingUser != null) {
        ConfirmActionDialog(
            title = "Hapus Pengguna",
            message = "Apakah Anda yakin ingin menghapus akun '${deletingUser!!.nama}'?",
            confirmText = "Hapus",
            onConfirm = {
                masterViewModel.deleteUser(deletingUser!!.idUser)
                deletingUser = null
            },
            onDismiss = { deletingUser = null }
        )
    }

    // Note Dialogs
    if (editingNote != null) {
        NoteFormDialog(
            title = "Edit Keterangan Admin",
            initialKeterangan = editingNote!!.keterangan,
            initialKeputusan = editingNote!!.keputusan,
            onDismiss = { editingNote = null },
            onSave = { ket, kep ->
                reportViewModel.updateReportNote(editingNote!!.idNote, null, ket, kep)
                editingNote = null
            }
        )
    }
    if (deletingNote != null) {
        ConfirmActionDialog(
            title = "Hapus Keterangan",
            message = "Apakah Anda yakin ingin menghapus keterangan verifikasi ini?",
            confirmText = "Hapus",
            onConfirm = {
                reportViewModel.deleteReportNote(deletingNote!!.idNote, null)
                deletingNote = null
            },
            onDismiss = { deletingNote = null }
        )
    }
}

@Composable
private fun CategoryFormDialog(
    title: String,
    initial: ThreatCategory?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var nama by remember { mutableStateOf(initial?.namaKategori ?: "") }
    var deskripsi by remember { mutableStateOf(initial?.deskripsi ?: "") }
    var risiko by remember { mutableStateOf(initial?.tingkatRisiko ?: "sedang") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Kategori *") }, singleLine = true)
                OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi") }, minLines = 2)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("rendah", "sedang", "tinggi").forEach { r ->
                        FilterChip(selected = risiko == r, onClick = { risiko = r }, label = { Text(r) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nama, deskripsi, risiko) }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun UserFormDialog(
    title: String,
    initial: User?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var nama by remember { mutableStateOf(initial?.nama ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(initial?.role ?: "user") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama *") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email *") }, singleLine = true)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(if (initial == null) "Password (min. 8) *" else "Password Baru (opsional)") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("user", "admin").forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.uppercase()) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nama, email, password, role) }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesHistoryScreen(
    reportViewModel: ReportViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by reportViewModel.uiState.collectAsState()
    var searchText by remember { mutableStateOf("") }
    var decisionFilter by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        reportViewModel.loadNotesHistory()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Keterangan Verifikasi", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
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
                    reportViewModel.loadNotesHistory(it, decisionFilter)
                },
                placeholder = "Cari keterangan, judul laporan, atau target..."
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(null to "Semua", "approved" to "Approved", "rejected" to "Rejected", "edited" to "Edited").forEach { (v, l) ->
                    FilterChip(
                        selected = decisionFilter == v,
                        onClick = {
                            decisionFilter = v
                            reportViewModel.loadNotesHistory(searchText, v)
                        },
                        label = { Text(l) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.notesHistory.isEmpty()) {
                EmptyStateView(message = "Belum ada riwayat keterangan verifikasi.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(uiState.notesHistory, key = { it.idNote }) { note ->
                        Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = note.reportJudul ?: "Laporan #${note.idReport}",
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusBadge(label = note.keputusan)
                                }
                                if (!note.reportTarget.isNullOrBlank()) {
                                    Text(
                                        text = "Target: ${note.reportTarget}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberNavyPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(note.keterangan, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Diverifikasi oleh: ${note.adminNama ?: "Admin"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
