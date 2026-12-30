package com.example.threatlens.ui.screens.reports

import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.threatlens.data.remote.RetrofitClient
import com.example.threatlens.model.ReportDetail
import com.example.threatlens.model.ReportNote
import com.example.threatlens.model.ThreatCategory
import com.example.threatlens.ui.components.ConfirmActionDialog
import com.example.threatlens.ui.components.StatusBadge
import com.example.threatlens.ui.theme.*
import com.example.threatlens.viewmodel.MasterViewModel
import com.example.threatlens.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    reportId: Int,
    isAdmin: Boolean,
    reportViewModel: ReportViewModel,
    masterViewModel: MasterViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by reportViewModel.uiState.collectAsState()
    val masterState by masterViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showModerateDialog by remember { mutableStateOf<String?>(null) } // "approved" or "rejected"
    var showEditReportDialog by remember { mutableStateOf(false) }
    var showDeleteReportDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<ReportNote?>(null) }
    var deletingNote by remember { mutableStateOf<ReportNote?>(null) }

    LaunchedEffect(reportId) {
        reportViewModel.loadReportDetail(reportId)
        if (isAdmin) masterViewModel.loadCategories()
    }

    LaunchedEffect(uiState.reportDeleted) {
        if (uiState.reportDeleted) {
            reportViewModel.clearMessages()
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            reportViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            reportViewModel.clearMessages()
        }
    }

    val report = uiState.selectedReport

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Laporan #$reportId", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (isAdmin && report != null) {
                        IconButton(onClick = { showEditReportDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Laporan")
                        }
                        IconButton(onClick = { showDeleteReportDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus Laporan", tint = StatusRejected)
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.isLoading && report == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (report == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Laporan tidak ditemukan.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header card
                Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = report.namaKategori ?: "Kategori",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberNavyPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(label = report.status)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = report.judul,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Target Ancaman:",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = report.targetAncaman,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Pelapor: ${report.pelaporNama ?: "-"} (${report.pelaporEmail ?: "-"})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Deskripsi & Kronologi",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = report.deskripsi, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // Evidence Image
                val mediaUrl = RetrofitClient.buildMediaUrl(report.buktiFilePath)
                if (mediaUrl != null) {
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Lampiran Bukti",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            AsyncImage(
                                model = mediaUrl,
                                contentDescription = "Bukti Laporan",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        }
                    }
                }

                // Save Local Summary (SRS REQ-LAP-07)
                OutlinedButton(
                    onClick = { reportViewModel.saveReportLocally(report) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan Ringkasan Lokal")
                }

                // Admin Moderation Actions (SRS REQ-LAP-05)
                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showModerateDialog = "approved" },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusApproved),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Approve")
                        }
                        Button(
                            onClick = { showModerateDialog = "rejected" },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusRejected),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reject")
                        }
                    }
                }

                // Admin Notes Section (SRS 3.3)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Keterangan & Verifikasi Admin (${report.notes.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (isAdmin) {
                        TextButton(onClick = { showAddNoteDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah")
                        }
                    }
                }

                if (report.notes.isEmpty()) {
                    Text(
                        text = "Belum ada keterangan verifikasi dari Admin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                } else {
                    report.notes.forEach { note ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = note.adminNama ?: "Admin",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusBadge(label = note.keputusan)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = note.keterangan, style = MaterialTheme.typography.bodyMedium)
                                if (isAdmin) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = { editingNote = note }) {
                                            Text("Edit")
                                        }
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

    // Dialogs
    if (showModerateDialog != null && report != null) {
        ModerateReportDialog(
            targetStatus = showModerateDialog!!,
            onDismiss = { showModerateDialog = null },
            onSubmit = { keterangan, addToWatchlist, jenis, bahaya ->
                reportViewModel.moderateReport(
                    reportId = report.idReport,
                    status = showModerateDialog!!,
                    keterangan = keterangan,
                    addToWatchlist = addToWatchlist,
                    jenisIndikator = jenis,
                    tingkatBahaya = bahaya
                )
                showModerateDialog = null
            }
        )
    }

    if (showEditReportDialog && report != null) {
        EditReportDialog(
            report = report,
            categories = masterState.categories,
            onDismiss = { showEditReportDialog = false },
            onSave = { catId, judul, target, deskripsi, note ->
                reportViewModel.updateReport(report.idReport, catId, judul, target, deskripsi, note)
                showEditReportDialog = false
            }
        )
    }

    if (showDeleteReportDialog && report != null) {
        ConfirmActionDialog(
            title = "Hapus Laporan",
            message = "Apakah Anda yakin ingin menghapus laporan ini secara permanen?",
            confirmText = "Ya, Hapus",
            onConfirm = {
                reportViewModel.deleteReport(report.idReport)
                showDeleteReportDialog = false
            },
            onDismiss = { showDeleteReportDialog = false }
        )
    }

    if (showAddNoteDialog && report != null) {
        NoteFormDialog(
            title = "Tambah Keterangan Admin",
            initialKeterangan = "",
            initialKeputusan = if (report.status == "rejected") "rejected" else "approved",
            onDismiss = { showAddNoteDialog = false },
            onSave = { ket, kep ->
                reportViewModel.addReportNote(report.idReport, ket, kep)
                showAddNoteDialog = false
            }
        )
    }

    if (editingNote != null && report != null) {
        NoteFormDialog(
            title = "Edit Keterangan Admin",
            initialKeterangan = editingNote!!.keterangan,
            initialKeputusan = editingNote!!.keputusan,
            onDismiss = { editingNote = null },
            onSave = { ket, kep ->
                reportViewModel.updateReportNote(editingNote!!.idNote, report.idReport, ket, kep)
                editingNote = null
            }
        )
    }

    if (deletingNote != null && report != null) {
        ConfirmActionDialog(
            title = "Hapus Keterangan",
            message = "Apakah Anda yakin ingin menghapus keterangan verifikasi ini?",
            confirmText = "Hapus",
            onConfirm = {
                reportViewModel.deleteReportNote(deletingNote!!.idNote, report.idReport)
                deletingNote = null
            },
            onDismiss = { deletingNote = null }
        )
    }
}

@Composable
private fun ModerateReportDialog(
    targetStatus: String,
    onDismiss: () -> Unit,
    onSubmit: (String, Boolean, String, String) -> Unit
) {
    var keterangan by remember { mutableStateOf("") }
    var addToWatchlist by remember { mutableStateOf(targetStatus == "approved") }
    var jenisIndikator by remember { mutableStateOf("URL") }
    var tingkatBahaya by remember { mutableStateOf("tinggi") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (targetStatus == "approved") "Approve Laporan" else "Reject Laporan",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { keterangan = it },
                    label = { Text("Keterangan Verifikasi Admin *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (targetStatus == "approved") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = addToWatchlist,
                            onCheckedChange = { addToWatchlist = it }
                        )
                        Text("Tambahkan ke Threat Watchlist", style = MaterialTheme.typography.bodyMedium)
                    }

                    if (addToWatchlist) {
                        OutlinedTextField(
                            value = jenisIndikator,
                            onValueChange = { jenisIndikator = it },
                            label = { Text("Jenis Indikator (URL/Domain/Telepon/Aplikasi)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("rendah", "sedang", "tinggi", "kritis").forEach { level ->
                                FilterChip(
                                    selected = tingkatBahaya == level,
                                    onClick = { tingkatBahaya = level },
                                    label = { Text(level, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(keterangan, addToWatchlist, jenisIndikator, tingkatBahaya) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (targetStatus == "approved") StatusApproved else StatusRejected
                )
            ) {
                Text(if (targetStatus == "approved") "Approve" else "Reject")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditReportDialog(
    report: ReportDetail,
    categories: List<ThreatCategory>,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, String?) -> Unit
) {
    var selectedCatId by remember { mutableIntStateOf(report.idCategory) }
    var expanded by remember { mutableStateOf(false) }
    var judul by remember { mutableStateOf(report.judul) }
    var target by remember { mutableStateOf(report.targetAncaman) }
    var deskripsi by remember { mutableStateOf(report.deskripsi) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Laporan", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (categories.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        val currentName = categories.firstOrNull { it.idCategory == selectedCatId }?.namaKategori
                            ?: report.namaKategori ?: "Kategori"
                        OutlinedTextField(
                            value = currentName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.namaKategori) },
                                    onClick = {
                                        selectedCatId = cat.idCategory
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul") }, singleLine = true)
                OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target Ancaman") }, singleLine = true)
                OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi") }, minLines = 3)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan Edit (opsional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedCatId, judul, target, deskripsi, note.ifBlank { null }) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun NoteFormDialog(
    title: String,
    initialKeterangan: String,
    initialKeputusan: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var keterangan by remember { mutableStateOf(initialKeterangan) }
    var keputusan by remember { mutableStateOf(initialKeputusan) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { keterangan = it },
                    label = { Text("Keterangan *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("approved", "rejected", "edited").forEach { opt ->
                        FilterChip(
                            selected = keputusan == opt,
                            onClick = { keputusan = opt },
                            label = { Text(opt) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(keterangan, keputusan) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
