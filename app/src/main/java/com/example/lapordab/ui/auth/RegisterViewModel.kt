// 📁 ui/auth/RegisterViewModel.kt
package com.lapordab.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lapordab.app.core.utils.Constants
import com.lapordab.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val successMessage: String? = null,  // ✅ Tambah pesan sukses
    val error: String? = null
)

class RegisterViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        isPemda: Boolean = false
    ) {
        // Validasi
        when {
            fullName.isBlank() -> {
                _state.value = RegisterState(error = "Nama lengkap harus diisi")
                return
            }
            fullName.length < 3 -> {
                _state.value = RegisterState(error = "Nama minimal 3 karakter")
                return
            }
            email.isBlank() -> {
                _state.value = RegisterState(error = "Email harus diisi")
                return
            }
            !email.contains("@") -> {
                _state.value = RegisterState(error = "Format email tidak valid")
                return
            }
            password.isBlank() -> {
                _state.value = RegisterState(error = "Password harus diisi")
                return
            }
            password.length < 6 -> {
                _state.value = RegisterState(error = "Password minimal 6 karakter")
                return
            }
            password != confirmPassword -> {
                _state.value = RegisterState(error = "Password tidak sama")
                return
            }
        }

        val role = if (isPemda) Constants.UserRole.PEMDA else Constants.UserRole.WARGA

        viewModelScope.launch {
            _state.value = RegisterState(isLoading = true)

            authRepository.signUp(
                email = email.trim(),
                password = password,
                fullName = fullName.trim(),
                role = role
            )
                .onSuccess {
                    _state.value = RegisterState(
                        isSuccess = true,
                        successMessage = "Registrasi berhasil! Silakan login dengan akun Anda."
                    )
                }
                .onFailure { e ->
                    _state.value = RegisterState(error = e.message ?: "Registrasi gagal")
                }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearSuccess() {
        _state.value = _state.value.copy(isSuccess = false, successMessage = null)
    }
}