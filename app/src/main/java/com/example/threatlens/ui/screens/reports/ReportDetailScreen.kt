package com.example.threatlens.ui.screens.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.threatlens.ui.components.*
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

    var showModerateDialog by remember { mutableStateOf<String?>(null) }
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
        containerColor = SurfaceCanvas,
        topBar = {
            Column(modifier = Modifier.background(SurfacePaper)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfacePaper),
                    title = {
                        Text(
                            text = "Detail Laporan #$reportId",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                        }
                    },
                    actions = {
                        if (isAdmin && report != null) {
                            IconButton(onClick = { showEditReportDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Laporan", tint = TextPrimary)
                            }
                            IconButton(onClick = { showDeleteReportDialog = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus Laporan", tint = StatusRejected)
                            }
                        }
                    }
                )
                HairlineDivider()
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.isLoading && report == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(strokeWidth = 2.dp, color = BrandIndigo)
            }
        } else if (report == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyStateView(code = "CASE_NOT_FOUND", message = "Laporan tidak ditemukan.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Incident Dossier Header (flat paper surface)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfacePaper)
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionEyebrow(text = report.namaKategori ?: "KATEGORI", color = CyberNavyPrimary)
                        StatusBadge(label = report.status)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = report.judul,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SectionEyebrow(text = "TARGET ANCAMAN")
                    Spacer(modifier = Modifier.height(4.dp))
                    IndicatorCodeLine(text = report.targetAncaman)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Pelapor: ${report.pelaporNama ?: "-"} (${report.pelaporEmail ?: "-"})",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                HairlineDivider()

                // Description Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfacePaper)
                        .padding(20.dp)
                ) {
                    SectionEyebrow(text = "KRONOLOGI & DESKRIPSI")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = report.deskripsi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }

                HairlineDivider()

                // Evidence Image
                val mediaUrl = RetrofitClient.buildMediaUrl(report.buktiFilePath)
                if (mediaUrl != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfacePaper)
                            .padding(20.dp)
                    ) {
                        SectionEyebrow(text = "LAMPIRAN BUKTI")
                        Spacer(modifier = Modifier.height(10.dp))
                        AsyncImage(
                            model = mediaUrl,
                            contentDescription = "Bukti Laporan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                        )
                    }
                    HairlineDivider()
                }

                // Actions Bar (Local Export + Admin Moderation)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isAdmin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showModerateDialog = "approved" },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StatusApproved),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Text("Approve", fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { showModerateDialog = "rejected" },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StatusRejected),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Text("Reject", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { reportViewModel.saveReportLocally(report) },
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, OutlineSlate),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Text("Simpan Ringkasan Lokal", color = TextPrimary, fontWeight = FontWeight.Medium)
                    }
                }

                HairlineDivider()

                // Verification Notes Timeline
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        SectionEyebrow(text = "VERIFIKASI // ${report.notes.size} CATATAN")
                        Text(
                            text = "Keterangan Admin",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    if (isAdmin) {
                        TextButton(onClick = { showAddNoteDialog = true }) {
                            Text("+ Tambah", color = CyberNavyPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (report.notes.isEmpty()) {
                    EmptyStateView(
                        code = "NO_NOTES",
                        message = "Belum ada keterangan verifikasi dari Admin."
                    )
                } else {
                    report.notes.forEach { note ->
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
                                    text = note.adminNama ?: "Admin",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                StatusBadge(label = note.keputusan)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = note.keterangan,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            if (isAdmin) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { editingNote = note }) {
                                        Text("Edit", color = CyberNavyPrimary)
                                    }
                                    TextButton(onClick = { deletingNote = note }) {
                                        Text("Hapus", color = StatusRejected)
                                    }
                                }
                            }
                        }
                        HairlineDivider()
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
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
        shape = RoundedCornerShape(8.dp),
        containerColor = SurfacePaper,
        title = {
            Text(
                if (targetStatus == "approved") "Approve Laporan" else "Reject Laporan",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { if (it.length <= InputLimits.MAX_NOTE) keterangan = it },
                    label = { Text("Keterangan Verifikasi Admin *") },
                    supportingText = { FieldCounterText(current = keterangan.length, max = InputLimits.MAX_NOTE) },
                    minLines = 3,
                    shape = RoundedCornerShape(6.dp),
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
                            onValueChange = { if (it.length <= InputLimits.MAX_INDICATOR_TYPE) jenisIndikator = it },
                            label = { Text("Jenis (URL/Domain/Telepon/Aplikasi)") },
                            supportingText = { FieldCounterText(current = jenisIndikator.length, max = InputLimits.MAX_INDICATOR_TYPE) },
                            singleLine = true,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("rendah", "sedang", "tinggi", "kritis").forEach { level ->
                                SharpFilterTab(
                                    label = level.uppercase(),
                                    selected = tingkatBahaya == level,
                                    onClick = { tingkatBahaya = level }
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
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (targetStatus == "approved") StatusApproved else StatusRejected
                )
            ) {
                Text(if (targetStatus == "approved") "Approve" else "Reject")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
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
        shape = RoundedCornerShape(8.dp),
        containerColor = SurfacePaper,
        title = { Text("Edit Laporan", style = MaterialTheme.typography.titleLarge) },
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
                            shape = RoundedCornerShape(6.dp),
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
                OutlinedTextField(value = judul, onValueChange = { if (it.length <= InputLimits.MAX_REPORT_TITLE) judul = it }, label = { Text("Judul (5–150)") }, supportingText = { FieldCounterText(judul.length, InputLimits.MAX_REPORT_TITLE) }, singleLine = true, shape = RoundedCornerShape(6.dp))
                OutlinedTextField(value = target, onValueChange = { if (it.length <= InputLimits.MAX_TARGET) target = it }, label = { Text("Target Ancaman (3–255)") }, supportingText = { FieldCounterText(target.length, InputLimits.MAX_TARGET) }, singleLine = true, shape = RoundedCornerShape(6.dp))
                OutlinedTextField(value = deskripsi, onValueChange = { if (it.length <= InputLimits.MAX_DESCRIPTION) deskripsi = it }, label = { Text("Deskripsi (10–2000)") }, supportingText = { FieldCounterText(deskripsi.length, InputLimits.MAX_DESCRIPTION) }, minLines = 3, shape = RoundedCornerShape(6.dp))
                OutlinedTextField(value = note, onValueChange = { if (it.length <= InputLimits.MAX_NOTE) note = it }, label = { Text("Catatan Edit (opsional)") }, singleLine = true, shape = RoundedCornerShape(6.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedCatId, judul, target, deskripsi, note.ifBlank { null }) },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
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
        shape = RoundedCornerShape(8.dp),
        containerColor = SurfacePaper,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { if (it.length <= InputLimits.MAX_NOTE) keterangan = it },
                    label = { Text("Keterangan *") },
                    supportingText = { FieldCounterText(current = keterangan.length, max = InputLimits.MAX_NOTE) },
                    minLines = 3,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("approved", "rejected", "edited").forEach { opt ->
                        SharpFilterTab(
                            label = opt.uppercase(),
                            selected = keputusan == opt,
                            onClick = { keputusan = opt }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(keterangan, keputusan) },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}
