package com.example.threatlens.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.threatlens.ui.components.*
import com.example.threatlens.ui.theme.*
import com.example.threatlens.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportListScreen(
    isAdmin: Boolean,
    reportViewModel: ReportViewModel,
    onOpenDetail: (Int) -> Unit
) {
    val uiState by reportViewModel.uiState.collectAsState()
    var searchText by remember { mutableStateOf(uiState.searchQuery) }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var onlyMine by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        reportViewModel.loadReports(query = searchText, status = selectedStatus, onlyMine = onlyMine)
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

    Scaffold(
        containerColor = SurfaceCanvas,
        topBar = {
            Column(modifier = Modifier.background(SurfacePaper)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfacePaper),
                    title = {
                        Text(
                            text = if (isAdmin) "Laporan Masuk" else "Daftar Laporan",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        IconButton(onClick = {
                            reportViewModel.loadReports(searchText, selectedStatus, onlyMine)
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = TextPrimary)
                        }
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
        ) {
            // Search & Sharp Filter Bar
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
                        reportViewModel.loadReports(it, selectedStatus, onlyMine)
                    },
                    placeholder = "Cari judul, target ancaman, atau kategori..."
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val statuses = listOf(
                        null to "Semua",
                        "pending" to "Pending",
                        "approved" to "Approved",
                        "rejected" to "Rejected"
                    )
                    statuses.forEach { (value, label) ->
                        SharpFilterTab(
                            label = label,
                            selected = selectedStatus == value,
                            onClick = {
                                selectedStatus = value
                                reportViewModel.loadReports(searchText, value, onlyMine)
                            }
                        )
                    }

                    if (!isAdmin) {
                        SharpFilterTab(
                            label = "Laporan Saya",
                            selected = onlyMine,
                            onClick = {
                                onlyMine = !onlyMine
                                reportViewModel.loadReports(searchText, selectedStatus, onlyMine)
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
            } else if (uiState.reports.isEmpty()) {
                EmptyStateView(code = "REPORT_NOT_FOUND", message = "Laporan tidak ditemukan.")
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(uiState.reports, key = { it.idReport }) { report ->
                        val railColor = when (report.status.lowercase()) {
                            "approved" -> StatusApproved
                            "rejected" -> StatusRejected
                            else -> StatusPending
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfacePaper)
                                .clickable { onOpenDetail(report.idReport) }
                                .height(IntrinsicSize.Min)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight()
                                    .background(railColor)
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SectionEyebrow(
                                        text = "#${report.idReport} · ${report.namaKategori ?: "KATEGORI"}",
                                        color = CyberNavyPrimary
                                    )
                                    StatusBadge(label = report.status)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = report.judul,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                IndicatorCodeLine(text = report.targetAncaman)

                                if (!report.latestNote.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .fillMaxHeight()
                                                .background(OutlineSlate)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Catatan Admin: ${report.latestNote}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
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
}
