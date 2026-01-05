// 📁 ui/report/ReportDetailScreen.kt
package com.lapordab.app.ui.report

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.lapordab.app.core.utils.toRelativeTime
import com.lapordab.app.ui.components.*
import com.lapordab.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    reportId: String,
    onNavigateBack: () -> Unit,
    viewModel: ReportDetailViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    var commentText by remember { mutableStateOf("") }
    var showStatusDialog by remember { mutableStateOf(false) }

    // Load report on first composition
    LaunchedEffect(reportId) {
        viewModel.loadReport(reportId)
    }

    // Handle error
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    // Handle status update success
    LaunchedEffect(state.statusUpdateSuccess) {
        if (state.statusUpdateSuccess) {
            Toast.makeText(context, "Status berhasil diubah!", Toast.LENGTH_SHORT).show()
            viewModel.clearStatusUpdateSuccess()
        }
    }

    // Status Update Dialog
    if (showStatusDialog && state.report != null) {
        StatusUpdateDialog(
            currentStatus = state.report!!.status,
            isLoading = state.isUpdatingStatus,
            onDismiss = { showStatusDialog = false },
            onStatusSelected = { newStatus ->
                viewModel.updateReportStatus(reportId, newStatus)
                showStatusDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Laporan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                // Tombol admin untuk Pemda
                actions = {
                    if (viewModel.isPemdaOrAdmin()) {
                        IconButton(onClick = { showStatusDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Kelola Status",
                                tint = PemdaOrange
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White,
                    titleContentColor = if (viewModel.isPemdaOrAdmin()) PemdaOrange else GreenPrimary
                )
            )
        },
        bottomBar = {
            // Comment Input
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = {
                            Text(
                                if (viewModel.isPemdaOrAdmin())
                                    "Tulis tanggapan resmi..."
                                else
                                    "Tulis komentar..."
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (viewModel.isPemdaOrAdmin()) PemdaOrange else GreenPrimary,
                            unfocusedBorderColor = GrayMedium
                        ),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                viewModel.sendComment(reportId, commentText)
                                commentText = ""
                            }
                        },
                        enabled = !state.isSendingComment && commentText.isNotBlank()
                    ) {
                        if (state.isSendingComment) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Kirim",
                                tint = if (commentText.isNotBlank()) {
                                    if (viewModel.isPemdaOrAdmin()) PemdaOrange else GreenPrimary
                                } else GrayText
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (state.isLoading) {
            LoadingIndicator()
        } else if (state.report == null) {
            EmptyState(
                icon = "❌",
                title = "Laporan tidak ditemukan",
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            val report = state.report!!

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(White)
                    .padding(paddingValues)
            ) {
                // Foto
                item {
                    AsyncImage(
                        model = report.photoUrl,
                        contentDescription = "Foto Laporan",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    )
                }

                // Content
                item {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // Status & Category
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(status = report.status)

                            report.categories?.let { category ->
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GreenPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Title
                        Text(
                            text = report.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Location
                        report.address?.let { address ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = GrayText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = address,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GrayText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // User & Time
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(GreenLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = report.profiles?.getInitials() ?: "?",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPrimary
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column {
                                Text(
                                    text = report.profiles?.getDisplayName() ?: "Anonim",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = report.createdAt.toRelativeTime(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GrayText
                                )
                            }
                        }

                        // Description
                        report.description?.let { description ->
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = GrayDark
                            )
                        }

                        // ==================== PANEL PEMDA ====================
                        if (viewModel.isPemdaOrAdmin()) {
                            Spacer(modifier = Modifier.height(20.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = PemdaLightOrange
                                ),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(PemdaOrange)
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
                                            tint = PemdaOrange,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Panel Verifikasi Pemda",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = PemdaDarkOrange
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "Status saat ini: ${report.status.replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GrayDark
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = { showStatusDialog = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PemdaOrange
                                        ),
                                        enabled = !state.isUpdatingStatus
                                    ) {
                                        if (state.isUpdatingStatus) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = White,
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Icon(Icons.Default.Edit, null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Ubah Status Laporan", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Map
                        if (report.latitude != null && report.longitude != null) {
                            Spacer(modifier = Modifier.height(20.dp))
                            HorizontalDivider(color = GrayLight)
                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = GreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Lokasi Kejadian",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            MapDisplayCard(
                                latitude = report.latitude,
                                longitude = report.longitude,
                                title = report.title,
                                address = report.address,
                                mapHeight = 200
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Upvote Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (state.isUpvoted) GreenLight else GrayLight)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { viewModel.toggleUpvote(reportId) }
                            ) {
                                Icon(
                                    imageVector = if (state.isUpvoted) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                    contentDescription = "Upvote",
                                    tint = if (state.isUpvoted) GreenPrimary else GrayText
                                )
                            }
                            Text(
                                text = "${state.upvoteCount} Bantu UP",
                                fontWeight = FontWeight.Medium,
                                color = if (state.isUpvoted) GreenPrimary else GrayDark
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        HorizontalDivider(color = GrayLight)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Comments Header
                        Text(
                            text = "Komentar (${state.comments.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // Comments List
                if (state.comments.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada komentar. Jadilah yang pertama!",
                                color = GrayText
                            )
                        }
                    }
                } else {
                    items(
                        items = state.comments,
                        key = { it.id ?: 0 }
                    ) { comment ->
                        CommentItem(
                            comment = comment,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Bottom spacing
                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

// ==================== STATUS UPDATE DIALOG ====================

@Composable
fun StatusUpdateDialog(
    currentStatus: String,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onStatusSelected: (String) -> Unit
) {
    val statusOptions = listOf(
        StatusOption("menunggu", "Menunggu", Icons.Default.HourglassEmpty, StatusMenunggu),
        StatusOption("terverifikasi", "Terverifikasi", Icons.Default.Verified, StatusTerverifikasi),
        StatusOption("diproses", "Diproses", Icons.Default.PlayArrow, StatusDiproses),
        StatusOption("selesai", "Selesai", Icons.Default.CheckCircle, StatusSelesai),
        StatusOption("ditolak", "Ditolak", Icons.Default.Close, StatusDitolak)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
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
                    text = "Ubah Status Laporan",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Pilih status baru untuk laporan ini:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrayText
                )

                Spacer(modifier = Modifier.height(8.dp))

                statusOptions.forEach { option ->
                    val isCurrentStatus = option.value == currentStatus

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isCurrentStatus && !isLoading) {
                                onStatusSelected(option.value)
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrentStatus) option.color.copy(alpha = 0.2f) else White
                        ),
                        border = if (isCurrentStatus) {
                            CardDefaults.outlinedCardBorder().copy(
                                brush = androidx.compose.ui.graphics.SolidColor(option.color)
                            )
                        } else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = option.color,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = option.label,
                                fontWeight = if (isCurrentStatus) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrentStatus) option.color else GrayDark
                            )
                            if (isCurrentStatus) {
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "Saat ini",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = option.color
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

data class StatusOption(
    val value: String,
    val label: String,
    val icon: ImageVector,
    val color: Color
)