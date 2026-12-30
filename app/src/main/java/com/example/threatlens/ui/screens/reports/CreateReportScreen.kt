package com.example.threatlens.ui.screens.reports

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.threatlens.model.ThreatCategory
import com.example.threatlens.viewmodel.MasterViewModel
import com.example.threatlens.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    reportViewModel: ReportViewModel,
    masterViewModel: MasterViewModel,
    onReportSubmitted: () -> Unit
) {
    val reportState by reportViewModel.uiState.collectAsState()
    val masterState by masterViewModel.uiState.collectAsState()

    var selectedCategory by remember { mutableStateOf<ThreatCategory?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var judul by remember { mutableStateOf("") }
    var targetAncaman by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var evidenceUri by remember { mutableStateOf<Uri?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        evidenceUri = uri
    }

    LaunchedEffect(Unit) {
        masterViewModel.loadCategories()
    }

    LaunchedEffect(masterState.categories) {
        if (selectedCategory == null && masterState.categories.isNotEmpty()) {
            selectedCategory = masterState.categories.first()
        }
    }

    LaunchedEffect(reportState.reportCreated) {
        if (reportState.reportCreated) {
            judul = ""
            targetAncaman = ""
            deskripsi = ""
            evidenceUri = null
            reportViewModel.clearMessages()
            onReportSubmitted()
        }
    }

    LaunchedEffect(reportState.errorMessage) {
        reportState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            reportViewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Buat Laporan Ancaman", fontWeight = FontWeight.Bold) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Laporkan temuan phishing, malware, situs berbahaya, atau penipuan online untuk diverifikasi oleh Admin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = selectedCategory?.namaKategori ?: "Pilih Kategori Ancaman",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kategori Ancaman *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    masterState.categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text("${cat.namaKategori} (${cat.tingkatRisiko})") },
                            onClick = {
                                selectedCategory = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = judul,
                onValueChange = { judul = it },
                label = { Text("Judul Laporan *") },
                placeholder = { Text("Contoh: Situs Phishing Mengatasnamakan Bank") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = targetAncaman,
                onValueChange = { targetAncaman = it },
                label = { Text("Target Ancaman (URL / Nomor / Aplikasi) *") },
                placeholder = { Text("Contoh: https://login-palsu.xyz atau 0812xxx") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = { Text("Deskripsi / Kronologi *") },
                placeholder = { Text("Jelaskan kronologi ancaman secara singkat dan jelas...") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            // Evidence Attachment from Local File Storage
            OutlinedButton(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.AttachFile, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (evidenceUri == null) "Pilih Gambar Bukti dari Perangkat" else "Ganti Gambar Bukti")
            }

            if (evidenceUri != null) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = evidenceUri,
                        contentDescription = "Preview Bukti",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    FilledIconButton(
                        onClick = { evidenceUri = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Hapus gambar")
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    reportViewModel.createReport(
                        idCategory = selectedCategory?.idCategory,
                        judul = judul,
                        targetAncaman = targetAncaman,
                        deskripsi = deskripsi,
                        evidenceUri = evidenceUri
                    )
                },
                enabled = !reportState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (reportState.isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kirim Laporan", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
