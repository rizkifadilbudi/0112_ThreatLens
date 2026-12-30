package com.example.threatlens.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.threatlens.model.UserSession
import com.example.threatlens.ui.components.EmptyStateView
import com.example.threatlens.ui.components.StatCard
import com.example.threatlens.ui.components.StatusBadge
import com.example.threatlens.ui.theme.*
import com.example.threatlens.viewmodel.MasterViewModel
import com.example.threatlens.viewmodel.ReportViewModel
import com.example.threatlens.viewmodel.WatchlistViewModel

@Composable
fun UserHomeScreen(
    session: UserSession,
    masterViewModel: MasterViewModel,
    watchlistViewModel: WatchlistViewModel,
    onOpenWatchlist: () -> Unit,
    onOpenCreateReport: () -> Unit,
    onOpenNotesHistory: () -> Unit,
    onOpenSavedFiles: () -> Unit
) {
    val masterState by masterViewModel.uiState.collectAsState()
    val watchlistState by watchlistViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        masterViewModel.loadDashboardStats()
        watchlistViewModel.loadWatchlist()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CyberNavyDark, CyberNavyPrimary)))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Halo, ${session.nama}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pantau ancaman siber terverifikasi dan laporkan temuan Anda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Ringkasan Pemantauan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Total Laporan",
                        value = masterState.stats.totalReports.toString(),
                        accentColor = CyberNavyPrimary,
                        icon = Icons.Default.Description,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Terverifikasi",
                        value = masterState.stats.approvedReports.toString(),
                        accentColor = StatusApproved,
                        icon = Icons.Default.Verified,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Menunggu",
                        value = masterState.stats.pendingReports.toString(),
                        accentColor = StatusPending,
                        icon = Icons.Default.HourglassTop,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Watchlist Aktif",
                        value = masterState.stats.activeWatchlist.toString(),
                        accentColor = StatusRejected,
                        icon = Icons.Default.Warning,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Akses Cepat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ElevatedButton(
                        onClick = onOpenCreateReport,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AddAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lapor", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenNotesHistory,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Verifikasi", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenSavedFiles,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lokal", maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Threat Watchlist Terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onOpenWatchlist) {
                        Text("Lihat Semua")
                    }
                }
            }
        }

        if (watchlistState.items.isEmpty() && !watchlistState.isLoading) {
            item {
                EmptyStateView(message = "Belum ada entri Threat Watchlist terverifikasi.")
            }
        } else {
            items(watchlistState.items.take(5), key = { it.idWatchlist }) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .clickable { onOpenWatchlist() },
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                                fontWeight = FontWeight.SemiBold
                            )
                            StatusBadge(label = item.tingkatBahaya)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.indikatorAncaman,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    session: UserSession,
    masterViewModel: MasterViewModel,
    reportViewModel: ReportViewModel,
    onOpenReportDetail: (Int) -> Unit,
    onOpenAllReports: () -> Unit,
    onOpenNotesHistory: () -> Unit
) {
    val masterState by masterViewModel.uiState.collectAsState()
    val reportState by reportViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        masterViewModel.loadDashboardStats()
        reportViewModel.loadReports(query = "", status = "pending", onlyMine = false)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CyberNavyDark, CyberNavyPrimary)))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Dashboard Moderasi",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(label = "ADMIN")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Selamat datang, ${session.nama}. Kelola verifikasi ancaman siber.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Perlu Moderasi",
                        value = masterState.stats.pendingReports.toString(),
                        accentColor = StatusPending,
                        icon = Icons.Default.PendingActions,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Disetujui",
                        value = masterState.stats.approvedReports.toString(),
                        accentColor = StatusApproved,
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Watchlist Aktif",
                        value = masterState.stats.activeWatchlist.toString(),
                        accentColor = StatusRejected,
                        icon = Icons.Default.GppMaybe,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Total Pengguna",
                        value = masterState.stats.totalUsers.toString(),
                        accentColor = CyberNavyPrimary,
                        icon = Icons.Default.Group,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onOpenNotesHistory,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.History, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lihat & Kelola Riwayat Keterangan Verifikasi")
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Antrean Laporan Pending",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onOpenAllReports) {
                        Text("Semua Laporan")
                    }
                }
            }
        }

        if (reportState.isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (reportState.reports.isEmpty()) {
            item {
                EmptyStateView(message = "Tidak ada laporan pending saat ini.")
            }
        } else {
            items(reportState.reports.take(6), key = { it.idReport }) { report ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .clickable { onOpenReportDetail(report.idReport) },
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                                fontWeight = FontWeight.SemiBold
                            )
                            StatusBadge(label = report.status)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = report.judul,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Target: ${report.targetAncaman}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Pelapor: ${report.pelaporNama ?: "-"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
