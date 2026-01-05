package com.lapordab.app.ui.map

import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.lapordab.app.R
import com.lapordab.app.core.utils.toRelativeTime
import com.lapordab.app.data.model.ReportWithDetails
import com.lapordab.app.ui.components.LoadingIndicator
import com.lapordab.app.ui.components.StatusBadge
import com.lapordab.app.ui.theme.*
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: MapViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Konfigurasi OSMDroid
    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidTileCache = context.cacheDir
        }
    }

    var mapView by remember { mutableStateOf<MapView?>(null) }

    // Handle lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView?.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView?.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView?.onDetach()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Peta Laporan") },
                actions = {
                    // Refresh button
                    IconButton(onClick = { viewModel.loadReports() }) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White,
                    titleContentColor = GreenPrimary
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Map View
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    MapView(ctx).apply {
                        mapView = this
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)

                        // Set posisi awal (Yogyakarta)
                        controller.setZoom(13.0)
                        controller.setCenter(GeoPoint(-7.7956, 110.3695))
                    }
                },
                update = { map ->
                    // Hapus marker lama
                    map.overlays.removeAll { it is Marker }

                    // Tambah marker untuk setiap report
                    state.reports.forEach { report ->
                        if (report.latitude != null && report.longitude != null) {
                            val marker = Marker(map).apply {
                                position = GeoPoint(report.latitude, report.longitude)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                title = report.title
                                snippet = report.status

                                // Warna marker berdasarkan status
                                val markerColor = when (report.status) {
                                    "selesai" -> GreenPrimary
                                    "diproses" -> Color(0xFF2196F3) // Blue
                                    "terverifikasi" -> Color(0xFFFF9800) // Orange
                                    "ditolak" -> ErrorColor
                                    else -> GrayText // pending
                                }

                                // Set custom icon (opsional - bisa pakai default)
                                try {
                                    val drawable = ContextCompat.getDrawable(
                                        context,
                                        android.R.drawable.ic_menu_mylocation
                                    )?.mutate()
                                    drawable?.let {
                                        DrawableCompat.setTint(it, markerColor.toArgb())
                                        icon = it
                                    }
                                } catch (e: Exception) {
                                    // Gunakan default marker jika gagal
                                }

                                // Handle marker click - tampilkan info window dan navigasi
                                setOnMarkerClickListener { clickedMarker, _ ->
                                    viewModel.selectReport(report)
                                    clickedMarker.showInfoWindow()
                                    map.controller.animateTo(clickedMarker.position)
                                    true
                                }
                            }
                            map.overlays.add(marker)
                        }
                    }

                    map.invalidate()
                }
            )

            // Loading Indicator
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            }

            // Legend Card
            Card(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Keterangan",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = GrayDark
                    )
                    LegendItem(color = GrayText, label = "Menunggu")
                    LegendItem(color = Color(0xFFFF9800), label = "Terverifikasi")
                    LegendItem(color = Color(0xFF2196F3), label = "Diproses")
                    LegendItem(color = GreenPrimary, label = "Selesai")
                    LegendItem(color = ErrorColor, label = "Ditolak")
                }
            }

            // Info Card di bawah
            Card(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Place,
                        contentDescription = null,
                        tint = GreenPrimary
                    )
                    Text(
                        text = "${state.reports.size} laporan ditemukan",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = GreenPrimary
                    )
                }
            }

            // Selected Report Card (Bottom Sheet style)
            state.selectedReport?.let { report ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // Header dengan close button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(status = report.status)
                            IconButton(
                                onClick = { viewModel.selectReport(null) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = GrayText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Content
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Thumbnail
                            AsyncImage(
                                model = report.photoUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                // Kategori
                                report.categories?.let { category ->
                                    Text(
                                        text = category.name.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GreenPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Judul
                                Text(
                                    text = report.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // Waktu
                                Text(
                                    text = report.createdAt.toRelativeTime(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GrayText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Button lihat detail
                        Button(
                            onClick = { onNavigateToDetail(report.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                        ) {
                            Icon(Icons.Default.Visibility, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lihat Detail")
                        }
                    }
                }
            }

            // Error Snackbar
            state.error?.let { error ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    action = {
                        TextButton(onClick = { viewModel.clearError() }) {
                            Text("OK", color = White)
                        }
                    }
                ) {
                    Text(error)
                }
            }
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = GrayDark
        )
    }
}