package com.example.threatlens.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.threatlens.model.UserSession
import com.example.threatlens.ui.components.*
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
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCanvas),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Editorial dark ink telemetry header (flat, no gradient)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InkPrimary)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Halo, ${session.nama}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    ThreatLensBrandMark(size = 24.dp, tint = Color.White, accent = Color(0xFF38BDF8))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Pantau indikator ancaman terverifikasi dan kirim laporan insiden keamanan siber.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
            }
        }

        // Compact action bar (sharp 6dp buttons, no card wrappers)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfacePaper)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Button(
                    onClick = onOpenCreateReport,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Buat Laporan Ancaman Baru", fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenNotesHistory,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, OutlineSlate),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Riwayat Verifikasi", color = TextPrimary, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenSavedFiles,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, OutlineSlate),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("File Lokal", color = TextPrimary, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
            HairlineDivider()
        }

        // Section Header: Threat Watchlist Ledger
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 22.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    SectionEyebrow(text = "KATALOG TERVERIFIKASI")
                    Text(
                        text = "Threat Watchlist Terbaru",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
                TextButton(onClick = onOpenWatchlist) {
                    Text("Semua", color = CyberNavyPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = CyberNavyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (watchlistState.items.isEmpty() && !watchlistState.isLoading) {
            item {
                EmptyStateView(
                    code = "WATCHLIST_EMPTY",
                    message = "Belum ada entri Threat Watchlist terverifikasi."
                )
            }
        } else {
            items(watchlistState.items.take(6), key = { it.idWatchlist }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfacePaper)
                        .clickable { onOpenWatchlist() }
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionEyebrow(text = item.jenisIndikator, color = TextSecondary)
                        StatusBadge(label = item.tingkatBahaya)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    IndicatorCodeLine(text = item.indikatorAncaman)
                }
                HairlineDivider()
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
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCanvas),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Admin Moderation Console Header (flat dark ink)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InkPrimary)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dashboard Moderasi",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    StatusBadge(label = "ADMIN")
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = session.nama,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
            }
        }

        // Quick Audit Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfacePaper)
                    .clickable { onOpenNotesHistory() }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    SectionEyebrow(text = "AUDIT LOG")
                    Text(
                        text = "Riwayat Keterangan Verifikasi",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                }
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            HairlineDivider()
        }

        // Pending Queue Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 22.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    SectionEyebrow(text = "ANTREAN TRIAGE")
                    Text(
                        text = "Laporan Menunggu Verifikasi",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
                TextButton(onClick = onOpenAllReports) {
                    Text("Semua", color = CyberNavyPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (reportState.isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = BrandIndigo)
                }
            }
        } else if (reportState.reports.isEmpty()) {
            item {
                EmptyStateView(
                    code = "QUEUE_CLEAR",
                    message = "Tidak ada laporan pending yang menunggu moderasi."
                )
            }
        } else {
            items(reportState.reports.take(8), key = { it.idReport }) { report ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfacePaper)
                        .clickable { onOpenReportDetail(report.idReport) }
                        .height(IntrinsicSize.Min)
                ) {
                    // 3dp left status rail
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(StatusPending)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 17.dp, vertical = 14.dp)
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
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Pelapor: ${report.pelaporNama ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
                HairlineDivider()
            }
        }
    }
}
