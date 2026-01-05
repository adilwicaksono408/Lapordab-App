// 📁 ui/auth/LoginViewModel.kt
package com.lapordab.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lapordab.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val userRole: String? = null,  // ✅ Role untuk navigasi
    val error: String? = null
)

class LoginViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank()) {
            _state.value = LoginState(error = "Email harus diisi")
            return
        }

        if (!email.contains("@")) {
            _state.value = LoginState(error = "Format email tidak valid")
            return
        }

        if (password.isBlank()) {
            _state.value = LoginState(error = "Password harus diisi")
            return
        }

        if (password.length < 6) {
            _state.value = LoginState(error = "Password minimal 6 karakter")
            return
        }

        viewModelScope.launch {
            _state.value = LoginState(isLoading = true)

            authRepository.signIn(email.trim(), password)
                .onSuccess {
                    // ✅ Setelah login berhasil, ambil profile untuk dapat role
                    authRepository.getCurrentUserProfile()
                        .onSuccess { user ->
                            _state.value = LoginState(
                                isSuccess = true,
                                userRole = user.role  // ✅ Simpan role
                            )
                        }
                        .onFailure {
                            // Jika gagal ambil profile, default ke warga
                            _state.value = LoginState(
                                isSuccess = true,
                                userRole = "warga"
                            )
                        }
                }
                .onFailure { e ->
                    _state.value = LoginState(error = e.message ?: "Login gagal")
                }
        }
    }

    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun resetState() {
        _state.value = LoginState()
    }
}