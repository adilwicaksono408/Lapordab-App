// 📁 ui/home/HomeScreen.kt
package com.lapordab.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lapordab.app.ui.components.*
import com.lapordab.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreateReport: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val pullToRefreshState = rememberPullToRefreshState()

    // Handle pull to refresh
    if (pullToRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            viewModel.refresh()
            pullToRefreshState.endRefresh()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "LAPORDAB",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (viewModel.isPemdaOrAdmin()) PemdaOrange else GreenPrimary
                            )
                            // Badge Pemda
                            if (viewModel.isPemdaOrAdmin()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PemdaOrange
                                ) {
                                    Text(
                                        text = "PEMDA",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (viewModel.isPemdaOrAdmin()) "Panel Verifikasi" else "Kota Yogyakarta",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Notifications */ }) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifikasi",
                            tint = if (viewModel.isPemdaOrAdmin()) PemdaOrange else GreenPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White
                )
            )
        },
        floatingActionButton = {
            // FAB hanya untuk Warga (bukan Pemda)
            if (!viewModel.isPemdaOrAdmin()) {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToCreateReport,
                    containerColor = GreenPrimary,
                    contentColor = White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Lapor",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(White)
                .padding(paddingValues)
                .nestedScroll(pullToRefreshState.nestedScrollConnection)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // ==================== DASHBOARD STATISTIK PEMDA ====================
                if (viewModel.isPemdaOrAdmin() && state.reportStats.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = PemdaLightOrange
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = PemdaOrange
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Dashboard Statistik",
                                        fontWeight = FontWeight.Bold,
                                        color = PemdaDarkOrange
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    StatItem(
                                        count = state.reportStats["menunggu"] ?: 0,
                                        label = "Menunggu",
                                        color = StatusMenunggu
                                    )
                                    StatItem(
                                        count = state.reportStats["diproses"] ?: 0,
                                        label = "Diproses",
                                        color = StatusDiproses
                                    )
                                    StatItem(
                                        count = state.reportStats["selesai"] ?: 0,
                                        label = "Selesai",
                                        color = StatusSelesai
                                    )
                                    StatItem(
                                        count = state.reportStats["total"] ?: 0,
                                        label = "Total",
                                        color = PemdaOrange
                                    )
                                }
                            }
                        }
                    }
                }

                // ==================== FILTER STATUS (PEMDA ONLY) ====================
                if (viewModel.isPemdaOrAdmin()) {
                    item {
                        Column {
                            Text(
                                text = "Filter Status",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = GrayDark,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusFilterChip(
                                    label = "Semua",
                                    isSelected = state.selectedStatus == null,
                                    color = PemdaOrange,
                                    onClick = { viewModel.selectStatus(null) }
                                )
                                StatusFilterChip(
                                    label = "Menunggu",
                                    isSelected = state.selectedStatus == "menunggu",
                                    color = StatusMenunggu,
                                    onClick = { viewModel.selectStatus("menunggu") }
                                )
                                StatusFilterChip(
                                    label = "Terverifikasi",
                                    isSelected = state.selectedStatus == "terverifikasi",
                                    color = StatusTerverifikasi,
                                    onClick = { viewModel.selectStatus("terverifikasi") }
                                )
                                StatusFilterChip(
                                    label = "Diproses",
                                    isSelected = state.selectedStatus == "diproses",
                                    color = StatusDiproses,
                                    onClick = { viewModel.selectStatus("diproses") }
                                )
                                StatusFilterChip(
                                    label = "Selesai",
                                    isSelected = state.selectedStatus == "selesai",
                                    color = StatusSelesai,
                                    onClick = { viewModel.selectStatus("selesai") }
                                )
                                StatusFilterChip(
                                    label = "Ditolak",
                                    isSelected = state.selectedStatus == "ditolak",
                                    color = StatusDitolak,
                                    onClick = { viewModel.selectStatus("ditolak") }
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }

                // ==================== FILTER KATEGORI ====================
                item {
                    Column {
                        if (!viewModel.isPemdaOrAdmin()) {
                            // Hanya tampilkan label untuk warga
                        }
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // "Semua" chip
                            CategoryChip(
                                name = "Semua",
                                isSelected = state.selectedCategoryId == null,
                                onClick = { viewModel.selectCategory(null) }
                            )

                            // Category chips
                            state.categories.forEach { category ->
                                CategoryChip(
                                    name = category.name,
                                    isSelected = state.selectedCategoryId == category.id,
                                    onClick = { viewModel.selectCategory(category.id) }
                                )
                            }
                        }
                    }
                }

                // ==================== CONTENT ====================
                when {
                    state.isLoading && state.reports.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                LoadingIndicator()
                            }
                        }
                    }

                    state.error != null && state.reports.isEmpty() -> {
                        item {
                            ErrorState(
                                message = state.error ?: "Terjadi kesalahan",
                                onRetry = { viewModel.refresh() },
                                modifier = Modifier.height(300.dp)
                            )
                        }
                    }

                    state.reports.isEmpty() -> {
                        item {
                            EmptyState(
                                icon = "📭",
                                title = "Belum ada laporan",
                                subtitle = if (viewModel.isPemdaOrAdmin())
                                    "Tidak ada laporan dengan filter ini"
                                else
                                    "Jadilah yang pertama melapor!",
                                modifier = Modifier.height(300.dp)
                            )
                        }
                    }

                    else -> {
                        items(
                            items = state.reports,
                            key = { it.id }
                        ) { report ->
                            ReportCard(
                                report = report,
                                onClick = { onNavigateToDetail(report.id) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Pull to refresh indicator
            PullToRefreshContainer(
                state = pullToRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

// ==================== COMPOSABLE HELPERS ====================

@Composable
fun StatItem(
    count: Int,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count.toString(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = GrayText
        )
    }
}

@Composable
fun StatusFilterChip(
    label: String,
    isSelected: Boolean,
    color: Color = GreenPrimary,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) color else White
    val textColor = if (isSelected) White else color
    val borderColor = if (isSelected) color else GrayMedium

    Text(
        text = label,
        color = textColor,
        fontSize = 13.sp,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}