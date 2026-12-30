package com.example.threatlens.ui.screens.master

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.threatlens.model.ReportNote
import com.example.threatlens.model.ThreatCategory
import com.example.threatlens.model.User
import com.example.threatlens.ui.components.*
import com.example.threatlens.ui.screens.reports.NoteFormDialog
import com.example.threatlens.ui.theme.*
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
        containerColor = SurfaceCanvas,
        topBar = {
            Column(modifier = Modifier.background(SurfacePaper)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfacePaper),
                    title = {
                        Text(
                            text = "Kelola Master Data",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SurfacePaper,
                    contentColor = TextPrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            height = 2.dp,
                            color = BrandIndigo
                        )
                    },
                    divider = { HairlineDivider() }
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            selectedContentColor = TextPrimary,
                            unselectedContentColor = TextMuted,
                            text = {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selectedTab == idx) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) showAddCategory = true else showAddUser = true
                    },
                    shape = RoundedCornerShape(8.dp),
                    containerColor = BrandIndigo,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah")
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
            when (selectedTab) {
                0 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfacePaper)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        SearchBarField(
                            query = catSearch,
                            onQueryChange = {
                                catSearch = it
                                masterViewModel.loadCategories(it)
                            },
                            placeholder = "Cari kategori ancaman..."
                        )
                    }
                    HairlineDivider()
                    if (masterState.categories.isEmpty()) {
                        EmptyStateView(code = "NO_CATEGORIES", message = "Kategori tidak ditemukan.")
                    } else {
                        LazyColumn(contentPadding = PaddingValues(bottom = 84.dp)) {
                            items(masterState.categories, key = { it.idCategory }) { cat ->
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
                                        Text(cat.namaKategori, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        StatusBadge(label = cat.tingkatRisiko)
                                    }
                                    if (!cat.deskripsi.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(cat.deskripsi, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        TextButton(onClick = { editingCategory = cat }) { Text("Edit", color = CyberNavyPrimary) }
                                        TextButton(onClick = { deletingCategory = cat }) { Text("Hapus", color = StatusRejected) }
                                    }
                                }
                                HairlineDivider()
                            }
                        }
                    }
                }
                1 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfacePaper)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        SearchBarField(
                            query = userSearch,
                            onQueryChange = {
                                userSearch = it
                                masterViewModel.loadUsers(it)
                            },
                            placeholder = "Cari nama atau email pengguna..."
                        )
                    }
                    HairlineDivider()
                    if (masterState.users.isEmpty()) {
                        EmptyStateView(code = "NO_USERS", message = "Pengguna tidak ditemukan.")
                    } else {
                        LazyColumn(contentPadding = PaddingValues(bottom = 84.dp)) {
                            items(masterState.users, key = { it.idUser }) { user ->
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
                                        Text(user.nama, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        StatusBadge(label = user.role)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        user.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = MonoFontFamily,
                                        color = TextSecondary
                                    )
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        TextButton(onClick = { editingUser = user }) { Text("Edit", color = CyberNavyPrimary) }
                                        TextButton(onClick = { deletingUser = user }) { Text("Hapus", color = StatusRejected) }
                                    }
                                }
                                HairlineDivider()
                            }
                        }
                    }
                }
                2 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfacePaper)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        SearchBarField(
                            query = noteSearch,
                            onQueryChange = {
                                noteSearch = it
                                reportViewModel.loadNotesHistory(it)
                            },
                            placeholder = "Cari keterangan, judul, atau target..."
                        )
                    }
                    HairlineDivider()
                    if (reportState.notesHistory.isEmpty()) {
                        EmptyStateView(code = "NO_NOTES", message = "Riwayat keterangan tidak ditemukan.")
                    } else {
                        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                            items(reportState.notesHistory, key = { it.idNote }) { note ->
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
                                        Text(
                                            text = note.reportJudul ?: "CASE #${note.idReport}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusBadge(label = note.keputusan)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(note.keterangan, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Admin: ${note.adminNama ?: "-"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        TextButton(onClick = { editingNote = note }) { Text("Edit", color = CyberNavyPrimary) }
                                        TextButton(onClick = { deletingNote = note }) { Text("Hapus", color = StatusRejected) }
                                    }
                                }
                                HairlineDivider()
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
        shape = RoundedCornerShape(8.dp),
        containerColor = SurfacePaper,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nama, onValueChange = { if (it.length <= InputLimits.MAX_CATEGORY_NAME) nama = it }, label = { Text("Nama Kategori *") }, supportingText = { FieldCounterText(nama.length, InputLimits.MAX_CATEGORY_NAME) }, singleLine = true, shape = RoundedCornerShape(6.dp))
                OutlinedTextField(value = deskripsi, onValueChange = { if (it.length <= InputLimits.MAX_CATEGORY_DESC) deskripsi = it }, label = { Text("Deskripsi") }, supportingText = { FieldCounterText(deskripsi.length, InputLimits.MAX_CATEGORY_DESC) }, minLines = 2, shape = RoundedCornerShape(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("rendah", "sedang", "tinggi").forEach { r ->
                        SharpFilterTab(label = r.uppercase(), selected = risiko == r, onClick = { risiko = r })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nama, deskripsi, risiko) },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) } }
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
        shape = RoundedCornerShape(8.dp),
        containerColor = SurfacePaper,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nama, onValueChange = { if (it.length <= InputLimits.MAX_NAME) nama = it }, label = { Text("Nama *") }, supportingText = { FieldCounterText(nama.length, InputLimits.MAX_NAME) }, singleLine = true, shape = RoundedCornerShape(6.dp))
                OutlinedTextField(value = email, onValueChange = { if (it.length <= InputLimits.MAX_EMAIL) email = it }, label = { Text("Email *") }, supportingText = { FieldCounterText(email.length, InputLimits.MAX_EMAIL) }, singleLine = true, shape = RoundedCornerShape(6.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { if (it.length <= InputLimits.MAX_PASSWORD) password = it },
                    label = { Text(if (initial == null) "Password (8–64) *" else "Password Baru (opsional)") },
                    supportingText = { FieldCounterText(password.length, InputLimits.MAX_PASSWORD) },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("user", "admin").forEach { r ->
                        SharpFilterTab(label = r.uppercase(), selected = role == r, onClick = { role = r })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nama, email, password, role) },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) } }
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
        containerColor = SurfaceCanvas,
        topBar = {
            Column(modifier = Modifier.background(SurfacePaper)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfacePaper),
                    title = {
                        Text(
                            text = "Riwayat Keterangan",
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
        }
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
                        reportViewModel.loadNotesHistory(it, decisionFilter)
                    },
                    placeholder = "Cari keterangan, judul laporan, atau target..."
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        null to "Semua",
                        "approved" to "Approved",
                        "rejected" to "Rejected",
                        "edited" to "Edited"
                    ).forEach { (v, l) ->
                        SharpFilterTab(
                            label = l,
                            selected = decisionFilter == v,
                            onClick = {
                                decisionFilter = v
                                reportViewModel.loadNotesHistory(searchText, v)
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
            } else if (uiState.notesHistory.isEmpty()) {
                EmptyStateView(code = "NO_AUDIT_LOG", message = "Belum ada riwayat keterangan verifikasi.")
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(uiState.notesHistory, key = { it.idNote }) { note ->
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
                                Text(
                                    text = note.reportJudul ?: "CASE #${note.idReport}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(label = note.keputusan)
                            }
                            if (!note.reportTarget.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                IndicatorCodeLine(text = note.reportTarget)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(note.keterangan, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Diverifikasi oleh: ${note.adminNama ?: "Admin"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        HairlineDivider()
                    }
                }
            }
        }
    }
}
