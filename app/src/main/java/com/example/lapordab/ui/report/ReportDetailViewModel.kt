// 📁 ui/report/ReportDetailViewModel.kt
package com.lapordab.app.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lapordab.app.data.model.Comment
import com.lapordab.app.data.model.ReportWithDetails
import com.lapordab.app.data.model.User
import com.lapordab.app.data.repository.AuthRepository
import com.lapordab.app.data.repository.CommentRepository
import com.lapordab.app.data.repository.ReportRepository
import com.lapordab.app.data.repository.UpvoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReportDetailState(
    val isLoading: Boolean = false,
    val report: ReportWithDetails? = null,
    val comments: List<Comment> = emptyList(),
    val isUpvoted: Boolean = false,
    val upvoteCount: Int = 0,
    val isSendingComment: Boolean = false,
    val currentUserId: String? = null,
    val currentUser: User? = null,
    val isUpdatingStatus: Boolean = false,
    val statusUpdateSuccess: Boolean = false,
    val error: String? = null
)

class ReportDetailViewModel : ViewModel() {

    private val reportRepository = ReportRepository()
    private val commentRepository = CommentRepository()
    private val upvoteRepository = UpvoteRepository()
    private val authRepository = AuthRepository()

    private val _state = MutableStateFlow(ReportDetailState())
    val state: StateFlow<ReportDetailState> = _state.asStateFlow()

    fun loadReport(reportId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                currentUserId = authRepository.getCurrentUserId()
            )

            // Load current user profile untuk cek role
            authRepository.getCurrentUserProfile()
                .onSuccess { user ->
                    _state.value = _state.value.copy(currentUser = user)
                }

            // Load report
            reportRepository.getReportById(reportId)
                .onSuccess { report ->
                    _state.value = _state.value.copy(
                        report = report,
                        upvoteCount = report.upvoteCount
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }

            // Load comments
            commentRepository.getComments(reportId)
                .onSuccess { comments ->
                    _state.value = _state.value.copy(comments = comments)
                }

            // Check upvote status
            upvoteRepository.hasUpvoted(reportId)
                .onSuccess { isUpvoted ->
                    _state.value = _state.value.copy(isUpvoted = isUpvoted)
                }

            _state.value = _state.value.copy(isLoading = false)
        }
    }

    fun toggleUpvote(reportId: String) {
        viewModelScope.launch {
            val currentUpvoted = _state.value.isUpvoted
            val currentCount = _state.value.upvoteCount

            // Optimistic update
            _state.value = _state.value.copy(
                isUpvoted = !currentUpvoted,
                upvoteCount = if (currentUpvoted) currentCount - 1 else currentCount + 1
            )

            upvoteRepository.toggleUpvote(reportId)
                .onFailure {
                    // Rollback on failure
                    _state.value = _state.value.copy(
                        isUpvoted = currentUpvoted,
                        upvoteCount = currentCount
                    )
                }
        }
    }

    fun sendComment(reportId: String, content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isSendingComment = true)

            commentRepository.addComment(reportId, content)
                .onSuccess { newComment ->
                    val updatedComments = _state.value.comments + newComment
                    _state.value = _state.value.copy(
                        comments = updatedComments,
                        isSendingComment = false
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isSendingComment = false,
                        error = e.message
                    )
                }
        }
    }

    // ==================== FUNGSI PEMDA ====================

    fun isPemdaOrAdmin(): Boolean {
        val role = _state.value.currentUser?.role ?: return false
        return role == "pemda" || role == "admin"
    }

    fun updateReportStatus(reportId: String, newStatus: String) {
        if (!isPemdaOrAdmin()) {
            _state.value = _state.value.copy(error = "Anda tidak memiliki akses")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isUpdatingStatus = true, error = null)

            reportRepository.updateReportStatus(reportId, newStatus)
                .onSuccess {
                    val updatedReport = _state.value.report?.copy(status = newStatus)
                    _state.value = _state.value.copy(
                        isUpdatingStatus = false,
                        report = updatedReport,
                        statusUpdateSuccess = true
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isUpdatingStatus = false,
                        error = e.message ?: "Gagal mengubah status"
                    )
                }
        }
    }

    fun clearStatusUpdateSuccess() {
        _state.value = _state.value.copy(statusUpdateSuccess = false)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}