// 📁 ui/home/HomeViewModel.kt
package com.lapordab.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lapordab.app.data.model.Category
import com.lapordab.app.data.model.ReportWithDetails
import com.lapordab.app.data.model.User
import com.lapordab.app.data.repository.AuthRepository
import com.lapordab.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeState(
    val isLoading: Boolean = false,
    val reports: List<ReportWithDetails> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val selectedStatus: String? = null,
    val currentUser: User? = null,
    val reportStats: Map<String, Int> = emptyMap(),
    val error: String? = null
)

class HomeViewModel : ViewModel() {

    private val reportRepository = ReportRepository()
    private val authRepository = AuthRepository()

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        loadCurrentUser()
        loadCategories()
        loadReports()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            authRepository.getCurrentUserProfile()
                .onSuccess { user ->
                    _state.value = _state.value.copy(currentUser = user)

                    // Jika Pemda, load statistik
                    if (user.role == "pemda" || user.role == "admin") {
                        loadReportStats()
                    }
                }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            reportRepository.getCategories()
                .onSuccess { categories ->
                    _state.value = _state.value.copy(categories = categories)
                }
        }
    }

    fun loadReports(categoryId: Long? = null, status: String? = null) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            reportRepository.getReports(
                categoryId = categoryId,
                status = status
            )
                .onSuccess { reports ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        reports = reports,
                        selectedCategoryId = categoryId,
                        selectedStatus = status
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

    private fun loadReportStats() {
        viewModelScope.launch {
            reportRepository.getReportStats()
                .onSuccess { stats ->
                    _state.value = _state.value.copy(reportStats = stats)
                }
        }
    }

    fun selectCategory(categoryId: Long?) {
        loadReports(categoryId = categoryId, status = _state.value.selectedStatus)
    }

    fun selectStatus(status: String?) {
        loadReports(categoryId = _state.value.selectedCategoryId, status = status)
    }

    fun isPemdaOrAdmin(): Boolean {
        val role = _state.value.currentUser?.role ?: return false
        return role == "pemda" || role == "admin"
    }

    fun refresh() {
        loadReports(_state.value.selectedCategoryId, _state.value.selectedStatus)
        if (isPemdaOrAdmin()) {
            loadReportStats()
        }
    }
}