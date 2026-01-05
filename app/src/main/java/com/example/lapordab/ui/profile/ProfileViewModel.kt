package com.lapordab.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lapordab.app.data.model.ReportWithDetails
import com.lapordab.app.data.model.User
import com.lapordab.app.data.repository.AuthRepository
import com.lapordab.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val myReports: List<ReportWithDetails> = emptyList(),
    val isLoggingOut: Boolean = false,
    val logoutSuccess: Boolean = false,
    val error: String? = null
)

class ProfileViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val reportRepository = ReportRepository()

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            // Load user profile
            authRepository.getCurrentUserProfile()
                .onSuccess { user ->
                    _state.value = _state.value.copy(user = user)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }

            // Load my reports
            reportRepository.getMyReports()
                .onSuccess { reports ->
                    _state.value = _state.value.copy(myReports = reports)
                }

            _state.value = _state.value.copy(isLoading = false)
        }
    }

    fun logout() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoggingOut = true)

            authRepository.signOut()
                .onSuccess {
                    _state.value = _state.value.copy(
                        isLoggingOut = false,
                        logoutSuccess = true
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoggingOut = false,
                        error = e.message
                    )
                }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}