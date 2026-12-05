package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BugReportRepository
import com.example.data.OperationType
import com.example.data.handleFirestoreError
import com.example.model.BugCategory
import com.example.model.BugReport
import com.example.model.BugSeverity
import com.example.model.BugStatus
import com.example.model.DeviceDiagnostics
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface BugReportsUiState {
    data object Loading : BugReportsUiState
    data class Success(val reports: List<BugReport>) : BugReportsUiState
    data class Error(val message: String) : BugReportsUiState
}

data class PortalActionState(
    val isSubmitting: Boolean = false,
    val lastSubmittedId: String? = null,
    val feedbackMessage: String? = null,
    val isError: Boolean = false
)

class BugReportViewModel(
    private val repository: BugReportRepository,
    private val currentUserId: String,
    val isAdmin: Boolean
) : ViewModel() {

    val reportsState: StateFlow<BugReportsUiState> = repository
        .observeReports(currentUserId = currentUserId, isAdmin = isAdmin)
        .map<List<BugReport>, BugReportsUiState> { BugReportsUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = (firestoreError ?: error) as? Exception ?: Exception(error)
            handleFirestoreError(
                rootError,
                OperationType.LIST,
                BugReportRepository.COLLECTION_BUG_REPORTS
            )
            Log.w(TAG, "Error observing bug reports", rootError)
            emit(BugReportsUiState.Error(rootError.message ?: "Failed to sync bug reports."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BugReportsUiState.Loading
        )

    private val _actionState = MutableStateFlow(PortalActionState())
    val actionState: StateFlow<PortalActionState> = _actionState.asStateFlow()

    fun submitBugReport(
        title: String,
        description: String,
        stepsToReproduce: String,
        category: BugCategory,
        severity: BugSeverity,
        diagnostics: DeviceDiagnostics,
        attachmentAttached: Boolean,
        onSuccess: (String) -> Unit
    ) {
        if (_actionState.value.isSubmitting) return
        viewModelScope.launch {
            _actionState.value = PortalActionState(isSubmitting = true)
            val result = repository.submitReport(
                title = title,
                description = description,
                stepsToReproduce = stepsToReproduce,
                category = category,
                severity = severity,
                diagnostics = diagnostics,
                attachmentAttached = attachmentAttached
            )
            result.fold(
                onSuccess = { reportId ->
                    _actionState.value = PortalActionState(
                        isSubmitting = false,
                        lastSubmittedId = reportId,
                        feedbackMessage = "Ticket $reportId synced to release queue.",
                        isError = false
                    )
                    onSuccess(reportId)
                },
                onFailure = { error ->
                    _actionState.value = PortalActionState(
                        isSubmitting = false,
                        feedbackMessage = error.localizedMessage ?: "Failed to submit bug report.",
                        isError = true
                    )
                }
            )
        }
    }

    fun triageBugReport(reportId: String, status: BugStatus, note: String) {
        viewModelScope.launch {
            val result = repository.triageReport(reportId, status, note)
            result.fold(
                onSuccess = {
                    _actionState.value = PortalActionState(
                        feedbackMessage = "Ticket updated to ${status.label}.",
                        isError = false
                    )
                },
                onFailure = { error ->
                    _actionState.value = PortalActionState(
                        feedbackMessage = error.localizedMessage ?: "Could not update ticket.",
                        isError = true
                    )
                }
            )
        }
    }

    fun deleteBugReport(reportId: String) {
        viewModelScope.launch {
            val result = repository.deleteReport(reportId)
            result.fold(
                onSuccess = {
                    _actionState.value = PortalActionState(
                        feedbackMessage = "Ticket withdrawn.",
                        isError = false
                    )
                },
                onFailure = { error ->
                    _actionState.value = PortalActionState(
                        feedbackMessage = error.localizedMessage ?: "Could not withdraw ticket.",
                        isError = true
                    )
                }
            )
        }
    }

    fun clearFeedback() {
        _actionState.value = _actionState.value.copy(feedbackMessage = null, isError = false)
    }

    private companion object {
        const val TAG = "BugReportVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
