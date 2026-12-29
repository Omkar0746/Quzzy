package com.practice.quzzy.presentation.review.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.model.QuestionResponse
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.usecase.attempt.GetAttemptByIdUseCase
import com.practice.quzzy.domain.usecase.report.SubmitQuestionReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ReviewFilter { ALL, CORRECT, WRONG, SKIPPED }

data class AttemptReviewUiState(
    val attempt: QuizAttempt? = null,
    val selectedFilter: ReviewFilter = ReviewFilter.ALL,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val reportTarget: IndexedValue<QuestionResponse>? = null,
    val isSubmittingReport: Boolean = false,
    val reportError: String? = null,
    val reportSuccessMessage: String? = null
) {
    val correctCount: Int get() = attempt?.responses?.count { it.isCorrect } ?: 0
    val wrongCount: Int get() = attempt?.responses?.count { !it.isSkipped && !it.isCorrect } ?: 0
    val skippedCount: Int get() = attempt?.responses?.count { it.isSkipped } ?: 0

    val filteredResponses: List<IndexedValue<QuestionResponse>>
        get() {
            val all = attempt?.responses.orEmpty().withIndex().toList()
            return when (selectedFilter) {
                ReviewFilter.ALL -> all
                ReviewFilter.CORRECT -> all.filter { it.value.isCorrect }
                ReviewFilter.WRONG -> all.filter { !it.value.isSkipped && !it.value.isCorrect }
                ReviewFilter.SKIPPED -> all.filter { it.value.isSkipped }
            }
        }
}

@HiltViewModel
class AttemptReviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAttemptByIdUseCase: GetAttemptByIdUseCase,
    private val submitQuestionReportUseCase: SubmitQuestionReportUseCase
) : ViewModel() {

    private val attemptId: String = checkNotNull(savedStateHandle.get<String>("attemptId"))

    private val _uiState = MutableStateFlow(AttemptReviewUiState())
    val uiState: StateFlow<AttemptReviewUiState> = _uiState.asStateFlow()

    init {
        loadAttempt()
    }

    fun loadAttempt() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = getAttemptByIdUseCase(attemptId)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, attempt = result.data, errorMessage = null)
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun onFilterSelected(filter: ReviewFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun openReportDialog(indexedResponse: IndexedValue<QuestionResponse>) {
        _uiState.update {
            it.copy(reportTarget = indexedResponse, reportError = null)
        }
    }

    fun dismissReportDialog() {
        _uiState.update { it.copy(reportTarget = null, reportError = null) }
    }

    fun submitReport(reason: String, message: String, reporterId: String, reporterName: String) {
        val attempt = _uiState.value.attempt ?: return
        val target = _uiState.value.reportTarget ?: return
        val report = QuestionReport(
            quizId = attempt.quizId,
            quizTitle = attempt.quizTitle,
            adminId = attempt.adminId,
            questionId = target.value.questionId,
            questionText = target.value.questionText,
            userId = reporterId,
            userName = reporterName,
            reason = reason,
            message = message
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingReport = true, reportError = null) }
            when (val result = submitQuestionReportUseCase(report)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isSubmittingReport = false,
                        reportTarget = null,
                        reportError = null,
                        reportSuccessMessage = "Report sent to admin."
                    )
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isSubmittingReport = false, reportError = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun clearReportFeedback() {
        _uiState.update { it.copy(reportSuccessMessage = null) }
    }
}
