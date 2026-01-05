package com.lapordab.app.ui.report

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lapordab.app.data.model.Category
import com.lapordab.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateReportUiState(
    // Form fields
    val title: String = "",
    val description: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String? = null,
    val photoUri: Uri? = null,

    // Category
    val categories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val categoryExpanded: Boolean = false,

    // Loading & Status
    val isLoading: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,

    // Validation errors
    val titleError: String? = null,
    val descriptionError: String? = null,
    val locationError: String? = null,
    val photoError: String? = null
)

class CreateReportViewModel(
    private val reportRepository: ReportRepository = ReportRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val result = reportRepository.getCategories()
            result.onSuccess { categories ->
                _uiState.update { it.copy(categories = categories) }
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update {
            it.copy(
                title = title,
                titleError = null
            )
        }
    }

    fun updateDescription(description: String) {
        _uiState.update {
            it.copy(
                description = description,
                descriptionError = null
            )
        }
    }

    fun updateLocation(latitude: Double, longitude: Double, address: String? = null) {
        _uiState.update {
            it.copy(
                latitude = latitude,
                longitude = longitude,
                address = address,
                locationError = null
            )
        }
    }

    fun updatePhotoUri(uri: Uri?) {
        _uiState.update {
            it.copy(
                photoUri = uri,
                photoError = null
            )
        }
    }

    fun selectCategory(category: Category) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                categoryExpanded = false
            )
        }
    }

    fun toggleCategoryDropdown() {
        _uiState.update { it.copy(categoryExpanded = !it.categoryExpanded) }
    }

    fun isFormValid(): Boolean {
        val state = _uiState.value
        return state.title.isNotBlank() &&
                state.description.isNotBlank() &&
                state.latitude != null &&
                state.longitude != null &&
                state.selectedCategory != null &&
                state.photoUri != null
    }

    private fun validateForm(): Boolean {
        var isValid = true
        val state = _uiState.value

        if (state.title.isBlank()) {
            _uiState.update { it.copy(titleError = "Judul tidak boleh kosong") }
            isValid = false
        }

        if (state.description.isBlank()) {
            _uiState.update { it.copy(descriptionError = "Deskripsi tidak boleh kosong") }
            isValid = false
        }

        if (state.latitude == null || state.longitude == null) {
            _uiState.update { it.copy(locationError = "Pilih lokasi terlebih dahulu") }
            isValid = false
        }

        if (state.selectedCategory == null) {
            _uiState.update { it.copy(error = "Pilih kategori terlebih dahulu") }
            isValid = false
        }

        if (state.photoUri == null) {
            _uiState.update { it.copy(photoError = "Tambahkan foto terlebih dahulu") }
            isValid = false
        }

        return isValid
    }

    fun submitReport(context: Context) {
        if (!validateForm()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val state = _uiState.value

                // 1. Upload foto dulu
                _uiState.update { it.copy(isUploadingPhoto = true) }

                val imageBytes = getImageBytes(context, state.photoUri!!)
                val uploadResult = reportRepository.uploadPhoto(imageBytes)

                val photoUrl = uploadResult.getOrElse {
                    throw Exception("Gagal upload foto: ${it.message}")
                }

                _uiState.update { it.copy(isUploadingPhoto = false) }

                // 2. Buat laporan
                val createResult = reportRepository.createReport(
                    categoryId = state.selectedCategory!!.id,
                    title = state.title,
                    description = state.description,
                    photoUrl = photoUrl,
                    latitude = state.latitude!!,
                    longitude = state.longitude!!,
                    address = state.address
                )

                createResult.onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true
                        )
                    }
                }.onFailure { e ->
                    throw e
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isUploadingPhoto = false,
                        error = e.message ?: "Gagal membuat laporan"
                    )
                }
            }
        }
    }

    private fun getImageBytes(context: Context, uri: Uri): ByteArray {
        return context.contentResolver.openInputStream(uri)?.use {
            it.readBytes()
        } ?: throw Exception("Gagal membaca file gambar")
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}