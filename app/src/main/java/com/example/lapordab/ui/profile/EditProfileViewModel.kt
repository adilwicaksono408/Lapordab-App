// 📁 ui/profile/EditProfileViewModel.kt
package com.lapordab.app.ui.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lapordab.app.data.model.User
import com.lapordab.app.data.repository.AuthRepository
import io.github.jan.supabase.storage.storage
import com.lapordab.app.core.network.SupabaseClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class EditProfileState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val user: User? = null,
    val fullName: String = "",
    val username: String = "",
    val phone: String = "",
    val avatarUrl: String? = null,
    val newAvatarUri: Uri? = null,
    val isSuccess: Boolean = false,
    val error: String? = null
)

class EditProfileViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val supabase = SupabaseClient.client

    private val _state = MutableStateFlow(EditProfileState())
    val state: StateFlow<EditProfileState> = _state.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            authRepository.getCurrentUserProfile()
                .onSuccess { user ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        user = user,
                        fullName = user.fullName ?: "",
                        username = user.username ?: "",
                        phone = user.phone ?: "",
                        avatarUrl = user.avatarUrl
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
        }
    }

    fun updateFullName(value: String) {
        _state.value = _state.value.copy(fullName = value)
    }

    fun updateUsername(value: String) {
        _state.value = _state.value.copy(username = value.lowercase().replace(" ", "_"))
    }

    fun updatePhone(value: String) {
        _state.value = _state.value.copy(phone = value.filter { it.isDigit() || it == '+' })
    }

    fun setNewAvatarUri(uri: Uri?) {
        _state.value = _state.value.copy(newAvatarUri = uri)
    }

    fun saveProfile(context: Context) {
        val currentState = _state.value

        // Validasi
        if (currentState.fullName.isBlank()) {
            _state.value = currentState.copy(error = "Nama lengkap tidak boleh kosong")
            return
        }

        if (currentState.fullName.length < 3) {
            _state.value = currentState.copy(error = "Nama minimal 3 karakter")
            return
        }

        viewModelScope.launch {
            _state.value = currentState.copy(isSaving = true, error = null)

            try {
                var finalAvatarUrl = currentState.avatarUrl

                // Upload foto baru jika ada
                if (currentState.newAvatarUri != null) {
                    _state.value = _state.value.copy(isUploadingPhoto = true)

                    val userId = authRepository.getCurrentUserId() ?: throw Exception("User tidak login")
                    val fileName = "avatars/${userId}/${UUID.randomUUID()}.jpg"

                    val imageBytes = context.contentResolver.openInputStream(currentState.newAvatarUri)
                        ?.use { it.readBytes() }
                        ?: throw Exception("Gagal membaca foto")

                    supabase.storage
                        .from("laporan-images")
                        .upload(fileName, imageBytes, upsert = true)

                    finalAvatarUrl = supabase.storage
                        .from("laporan-images")
                        .publicUrl(fileName)

                    _state.value = _state.value.copy(isUploadingPhoto = false)
                }

                // Update profile
                authRepository.updateProfile(
                    fullName = currentState.fullName.trim(),
                    username = currentState.username.trim().ifBlank { null },
                    phone = currentState.phone.trim().ifBlank { null },
                    avatarUrl = finalAvatarUrl
                ).onSuccess {
                    _state.value = _state.value.copy(
                        isSaving = false,
                        isSuccess = true,
                        avatarUrl = finalAvatarUrl
                    )
                }.onFailure { e ->
                    throw e
                }

            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSaving = false,
                    isUploadingPhoto = false,
                    error = e.message ?: "Gagal menyimpan profil"
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearSuccess() {
        _state.value = _state.value.copy(isSuccess = false)
    }
}