package com.example.threatlens.ui.screens.reports

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.threatlens.model.ThreatCategory
import com.example.threatlens.ui.components.FieldCounterText
import com.example.threatlens.ui.components.HairlineDivider
import com.example.threatlens.ui.components.InputLimits
import com.example.threatlens.ui.components.SectionEyebrow
import com.example.threatlens.ui.theme.*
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

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedContainerColor = SurfaceSubtle,
        unfocusedContainerColor = SurfaceSubtle,
        focusedBorderColor = BrandIndigo,
        unfocusedBorderColor = OutlineSlate,
        cursorColor = BrandIndigo
    )

    Scaffold(
        containerColor = SurfaceCanvas,
        topBar = {
            Column(modifier = Modifier.background(SurfacePaper)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfacePaper),
                    title = {
                        Text(
                            text = "Buat Laporan Ancaman",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                )
                HairlineDivider()
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Sertakan indikator ancaman dan kronologi yang akurat agar Admin dapat memverifikasi laporan secara cepat.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            // 01 // KLASIFIKASI
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionEyebrow(text = "01 // KATEGORI ANCAMAN *")
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.namaKategori ?: "Pilih Kategori Ancaman",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        shape = RoundedCornerShape(6.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        containerColor = SurfacePaper
                    ) {
                        masterState.categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text("${cat.namaKategori} (${cat.tingkatRisiko.uppercase()})") },
                                onClick = {
                                    selectedCategory = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // 02 // DETAIL TEMUAN
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionEyebrow(text = "02 // JUDUL LAPORAN *")
                OutlinedTextField(
                    value = judul,
                    onValueChange = { if (it.length <= InputLimits.MAX_REPORT_TITLE) judul = it },
                    placeholder = { Text("Contoh: Situs Phishing Mengatasnamakan Bank", color = TextMuted) },
                    isError = judul.isNotEmpty() && judul.trim().length < InputLimits.MIN_REPORT_TITLE,
                    supportingText = {
                        FieldCounterText(
                            current = judul.length,
                            max = InputLimits.MAX_REPORT_TITLE,
                            error = if (judul.isNotEmpty() && judul.trim().length < InputLimits.MIN_REPORT_TITLE) "Minimal ${InputLimits.MIN_REPORT_TITLE} karakter" else null
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionEyebrow(text = "03 // TARGET ANCAMAN (URL / NOMOR / FILE) *")
                OutlinedTextField(
                    value = targetAncaman,
                    onValueChange = { if (it.length <= InputLimits.MAX_TARGET) targetAncaman = it },
                    placeholder = { Text("https://login-palsu.xyz atau 0812xxx", color = TextMuted) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    isError = targetAncaman.isNotEmpty() && targetAncaman.trim().length < InputLimits.MIN_TARGET,
                    supportingText = {
                        FieldCounterText(
                            current = targetAncaman.length,
                            max = InputLimits.MAX_TARGET,
                            error = if (targetAncaman.isNotEmpty() && targetAncaman.trim().length < InputLimits.MIN_TARGET) "Minimal ${InputLimits.MIN_TARGET} karakter" else null
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionEyebrow(text = "04 // DESKRIPSI & KRONOLOGI *")
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { if (it.length <= InputLimits.MAX_DESCRIPTION) deskripsi = it },
                    placeholder = { Text("Jelaskan kronologi kejadian atau ciri mencurigakan...", color = TextMuted) },
                    isError = deskripsi.isNotEmpty() && deskripsi.trim().length < InputLimits.MIN_DESCRIPTION,
                    supportingText = {
                        FieldCounterText(
                            current = deskripsi.length,
                            max = InputLimits.MAX_DESCRIPTION,
                            error = if (deskripsi.isNotEmpty() && deskripsi.trim().length < InputLimits.MIN_DESCRIPTION) "Minimal ${InputLimits.MIN_DESCRIPTION} karakter" else null
                        )
                    },
                    minLines = 4,
                    shape = RoundedCornerShape(6.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 05 // LAMPIRAN BUKTI
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionEyebrow(text = "05 // LAMPIRAN BUKTI GAMBAR (OPSIONAL)")
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, OutlineSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (evidenceUri == null) "Pilih Gambar Bukti dari Perangkat" else "Ganti Gambar Bukti",
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (evidenceUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                    ) {
                        AsyncImage(
                            model = evidenceUri,
                            contentDescription = "Preview Bukti",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        IconButton(
                            onClick = { evidenceUri = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(InkPrimary.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                .size(32.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus gambar", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            HairlineDivider()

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
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (reportState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Kirim Laporan", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
