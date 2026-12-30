package com.example.threatlens.ui.screens.reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.threatlens.ui.components.EmptyStateView
import com.example.threatlens.ui.components.SearchBarField
import com.example.threatlens.ui.components.StatusBadge
import com.example.threatlens.ui.theme.CyberNavyPrimary
import com.example.threatlens.ui.theme.TextSecondary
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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isAdmin) "Laporan Masuk" else "Daftar Laporan Ancaman",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = {
                        reportViewModel.loadReports(searchText, selectedStatus, onlyMine)
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                    }
                }
            )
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
                    reportViewModel.loadReports(it, selectedStatus, onlyMine)
                },
                placeholder = "Cari judul, target ancaman, atau kategori..."
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val statuses = listOf(null to "Semua", "pending" to "Pending", "approved" to "Approved", "rejected" to "Rejected")
                statuses.forEach { (value, label) ->
                    FilterChip(
                        selected = selectedStatus == value,
                        onClick = {
                            selectedStatus = value
                            reportViewModel.loadReports(searchText, value, onlyMine)
                        },
                        label = { Text(label) }
                    )
                }

                if (!isAdmin) {
                    FilterChip(
                        selected = onlyMine,
                        onClick = {
                            onlyMine = !onlyMine
                            reportViewModel.loadReports(searchText, selectedStatus, onlyMine)
                        },
                        label = { Text("Laporan Saya") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.reports.isEmpty()) {
                EmptyStateView(message = "Laporan tidak ditemukan.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(uiState.reports, key = { it.idReport }) { report ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDetail(report.idReport) },
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = report.namaKategori ?: "Kategori",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyberNavyPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusBadge(label = report.status)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = report.judul,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Target: ${report.targetAncaman}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!report.latestNote.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    ) {
                                        Text(
                                            text = "Catatan Admin: ${report.latestNote}",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(8.dp),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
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
