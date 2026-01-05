package com.lapordab.app.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lapordab.app.data.model.ReportWithDetails
import com.lapordab.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MapState(
    val reports: List<ReportWithDetails> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedReport: ReportWithDetails? = null
)

class MapViewModel(
    private val reportRepository: ReportRepository = ReportRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(MapState())
    val state: StateFlow<MapState> = _state.asStateFlow()

    init {
        loadReports()
    }

    fun loadReports() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                // Gunakan fungsi yang sudah ada
                val result = reportRepository.getReportsWithLocation()

                result.onSuccess { reports ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            reports = reports
                        )
                    }
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Gagal memuat laporan"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Gagal memuat laporan"
                    )
                }
            }
        }
    }

    fun selectReport(report: ReportWithDetails?) {
        _state.update { it.copy(selectedReport = report) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}