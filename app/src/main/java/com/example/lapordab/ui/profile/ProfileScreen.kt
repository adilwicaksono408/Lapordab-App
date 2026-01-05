// 📁 ui/profile/ProfileScreen.kt
package com.lapordab.app.ui.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lapordab.app.ui.components.EmptyState
import com.lapordab.app.ui.components.LoadingIndicator
import com.lapordab.app.ui.components.ReportCard
import com.lapordab.app.ui.theme.*



val PemdaOrange = Color(0xFFFF9800)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateToDetail: (String) -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.logoutSuccess) {
        if (state.logoutSuccess) onLogout()
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari Akun") },
            text = { Text("Apakah Anda yakin ingin keluar?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    }
                ) { Text("Keluar", color = ErrorColor) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Profil Saya", fontWeight = FontWeight.Bold)
                },
                actions = {
                    IconButton(onClick = onNavigateToEditProfile) {
                        Icon(Icons.Default.Edit, null, tint = GreenPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White,
                    titleContentColor = GreenPrimary
                )
            )
        }
    ) { paddingValues ->

        if (state.isLoading && state.user == null) {
            LoadingIndicator(modifier = Modifier.padding(paddingValues))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(White)
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ===== PROFILE HEADER =====
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = GreenLight),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(GreenPrimary, GreenLight)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = state.user?.getInitials() ?: "?",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = White
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = state.user?.getDisplayName() ?: "Pengguna",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = GreenPrimary
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            state.user?.let { user ->
                                when (user.role) {
                                    "admin" -> RoleBadge("Administrator")
                                    "pemda" -> RoleBadge("Pemerintah Daerah")
                                    else -> Text("Warga", color = GrayText)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProfileStatCard(
                                    title = "Laporan",
                                    value = state.myReports.size.toString(),
                                    modifier = Modifier.weight(1f)
                                )

                                ProfileStatCard(
                                    title = "Reputasi",
                                    value = (state.user?.reputationScore ?: 0).toString(),
                                    icon = Icons.Default.Star,
                                    modifier = Modifier.weight(1f)
                                )

                                ProfileStatCard(
                                    title = "Selesai",
                                    value = state.myReports.count { it.status == "selesai" }.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                        }
                    }
                }

                // ===== INFO CARD =====
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = GrayLight.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {

                            InfoRow(Icons.Default.Email, "Email", state.user?.email ?: "-")
                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = GrayLight)
                            Spacer(Modifier.height(16.dp))
                            //InfoRow(Icons.Default.Person, "Username", state.user?.username ?: "-")
                        }
                    }
                }

                // ===== LOGOUT =====
                item {
                    Button(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorColor),
                        enabled = !state.isLoggingOut
                    ) {
                        if (state.isLoggingOut) {
                            CircularProgressIndicator(
                                color = White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.ExitToApp, null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Keluar",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = White
                            )
                        }
                    }
                }

                // ===== MY REPORTS =====
                item {
                    Text(
                        "Laporan Saya",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                }

                if (state.myReports.isEmpty()) {
                    item {
                        EmptyState(
                            icon = "📝",
                            title = "Belum ada laporan",
                            subtitle = "Laporan yang Anda buat akan muncul di sini",
                            modifier = Modifier.height(200.dp)
                        )
                    }
                } else {
                    items(
                        items = state.myReports,
                        key = { it.id }
                    ) { report ->
                        ReportCard(
                            report = report,
                            onClick = { onNavigateToDetail(report.id) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

// ===== SMALL COMPONENTS =====

@Composable
private fun RoleBadge(text: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = PemdaOrange) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.AdminPanelSettings, null, tint = White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = White)
        }
    }
}


@Composable
private fun ProfileStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            icon?.let {
                Icon(it, null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(4.dp))
            }
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(title, fontSize = 12.sp, color = GrayText)
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 12.sp, color = GrayText)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
