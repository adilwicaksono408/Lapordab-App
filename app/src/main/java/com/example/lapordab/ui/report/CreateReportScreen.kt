package com.lapordab.app.ui.report

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.lapordab.app.ui.components.LocationPickerDialog
import com.lapordab.app.ui.components.MapDisplayCard
import com.lapordab.app.ui.theme.GrayLight
import com.lapordab.app.ui.theme.GrayText
import com.lapordab.app.ui.theme.GreenPrimary
import com.lapordab.app.ui.theme.White
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    viewModel: CreateReportViewModel = viewModel(),
    onNavigateBack: () -> Unit,
    onReportCreated: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showLocationPicker by remember { mutableStateOf(false) }
    var showImagePickerDialog by remember { mutableStateOf(false) }

    // Temporary file untuk kamera
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    // Permission launcher untuk lokasi
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) {
            showLocationPicker = true
        } else {
            Toast.makeText(context, "Izin lokasi diperlukan", Toast.LENGTH_SHORT).show()
        }
    }

    // Permission launcher untuk kamera
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Buat temp file dan launch kamera
            val tempFile = File.createTempFile("photo_", ".jpg", context.cacheDir)
            tempImageUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                tempFile
            )
            // Launch camera setelah permission granted
        }
    }

    // Launcher untuk galeri
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.updatePhotoUri(it)
        }
    }

    // Launcher untuk kamera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempImageUri != null) {
            viewModel.updatePhotoUri(tempImageUri)
        }
    }

    // Fungsi untuk membuka kamera
    fun openCamera() {
        val cameraPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        )
        if (cameraPermission == PackageManager.PERMISSION_GRANTED) {
            val tempFile = File.createTempFile("photo_", ".jpg", context.cacheDir)
            tempImageUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                tempFile
            )
            tempImageUri?.let { cameraLauncher.launch(it) }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Check permission function untuk lokasi
    fun checkAndRequestLocationPermission() {
        val fineLocation = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarseLocation = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (fineLocation == PackageManager.PERMISSION_GRANTED ||
            coarseLocation == PackageManager.PERMISSION_GRANTED
        ) {
            showLocationPicker = true
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Location Picker Dialog
    LocationPickerDialog(
        isVisible = showLocationPicker,
        initialLatitude = uiState.latitude ?: -7.7956,
        initialLongitude = uiState.longitude ?: 110.3695,
        onDismiss = { showLocationPicker = false },
        onLocationSelected = { lat, lng ->
            viewModel.updateLocation(lat, lng)
            showLocationPicker = false
        }
    )

    // Image Picker Dialog
    if (showImagePickerDialog) {
        AlertDialog(
            onDismissRequest = { showImagePickerDialog = false },
            title = { Text("Pilih Foto") },
            text = { Text("Ambil foto dari kamera atau pilih dari galeri") },
            confirmButton = {
                TextButton(onClick = {
                    showImagePickerDialog = false
                    openCamera()
                }) {
                    Icon(Icons.Default.CameraAlt, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Kamera")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImagePickerDialog = false
                    galleryLauncher.launch("image/*")
                }) {
                    Icon(Icons.Default.PhotoLibrary, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Galeri")
                }
            }
        )
    }

    // Handle success
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "Laporan berhasil dibuat!", Toast.LENGTH_SHORT).show()
            onReportCreated()
        }
    }

    // Handle error
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Laporan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ==================== FOTO ====================
                Text(
                    text = "Foto Laporan *",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                if (uiState.photoUri != null) {
                    // Tampilkan foto yang dipilih
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = uiState.photoUri,
                            contentDescription = "Foto Laporan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Tombol ganti foto
                        IconButton(
                            onClick = { showImagePickerDialog = true },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = White.copy(alpha = 0.9f)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Ganti Foto",
                                    modifier = Modifier.padding(8.dp),
                                    tint = GreenPrimary
                                )
                            }
                        }
                    }
                } else {
                    // Placeholder pilih foto
                    OutlinedCard(
                        onClick = { showImagePickerDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = if (uiState.photoError != null) {
                                androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)
                            } else {
                                androidx.compose.ui.graphics.SolidColor(GrayLight)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = if (uiState.photoError != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    GreenPrimary
                                },
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Tambah Foto",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.photoError != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    GrayText
                                }
                            )
                        }
                    }

                    // Error message untuk foto
                    uiState.photoError?.let { error ->
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // ==================== JUDUL ====================
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = { viewModel.updateTitle(it) },
                    label = { Text("Judul Laporan *") },
                    placeholder = { Text("Contoh: Jalan Berlubang di Jl. Malioboro") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Default.Title, null)
                    },
                    isError = uiState.titleError != null,
                    supportingText = uiState.titleError?.let { { Text(it) } },
                    shape = RoundedCornerShape(12.dp)
                )

                // ==================== KATEGORI ====================
                ExposedDropdownMenuBox(
                    expanded = uiState.categoryExpanded,
                    onExpandedChange = { viewModel.toggleCategoryDropdown() }
                ) {
                    OutlinedTextField(
                        value = uiState.selectedCategory?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori *") },
                        placeholder = { Text("Pilih kategori") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        leadingIcon = {
                            Icon(Icons.Default.Category, null)
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = uiState.categoryExpanded)
                        },
                        shape = RoundedCornerShape(12.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = uiState.categoryExpanded,
                        onDismissRequest = { viewModel.toggleCategoryDropdown() }
                    ) {
                        uiState.categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    viewModel.selectCategory(category)
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Label,
                                        null,
                                        tint = category.getComposeColor()
                                    )
                                }
                            )
                        }
                    }
                }

                // ==================== DESKRIPSI ====================
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = { viewModel.updateDescription(it) },
                    label = { Text("Deskripsi *") },
                    placeholder = { Text("Jelaskan detail masalah yang ingin dilaporkan...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    maxLines = 6,
                    leadingIcon = {
                        Icon(Icons.Default.Description, null)
                    },
                    isError = uiState.descriptionError != null,
                    supportingText = uiState.descriptionError?.let { { Text(it) } },
                    shape = RoundedCornerShape(12.dp)
                )

                // ==================== LOKASI ====================
                Text(
                    text = "Lokasi Kejadian *",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                if (uiState.latitude != null && uiState.longitude != null) {
                    // Tampilkan map dengan lokasi terpilih
                    MapDisplayCard(
                        latitude = uiState.latitude!!,
                        longitude = uiState.longitude!!,
                        title = "Lokasi Terpilih",
                        address = uiState.address
                    )

                    // Tombol ganti lokasi
                    OutlinedButton(
                        onClick = { checkAndRequestLocationPermission() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.EditLocation, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ubah Lokasi")
                    }
                } else {
                    // Tombol pilih lokasi
                    OutlinedCard(
                        onClick = { checkAndRequestLocationPermission() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = if (uiState.locationError != null) {
                                androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)
                            } else {
                                androidx.compose.ui.graphics.SolidColor(GrayLight)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.AddLocation,
                                contentDescription = null,
                                tint = if (uiState.locationError != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    GreenPrimary
                                },
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Pilih Lokasi di Peta",
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (uiState.locationError != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    GrayText
                                }
                            )
                        }
                    }

                    // Error message untuk lokasi
                    uiState.locationError?.let { error ->
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ==================== TOMBOL SUBMIT ====================
                Button(
                    onClick = { viewModel.submitReport(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !uiState.isLoading && viewModel.isFormValid(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenPrimary
                    )
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = if (uiState.isUploadingPhoto) "Mengupload foto..." else "Mengirim...",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(Icons.Default.Send, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Kirim Laporan",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Bottom spacing
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}