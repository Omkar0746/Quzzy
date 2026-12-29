package com.practice.quzzy.presentation.admin.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.model.ReportStatus
import com.practice.quzzy.domain.usecase.attempt.ObserveAdminAttemptsUseCase
import com.practice.quzzy.domain.usecase.quiz.DeleteQuizUseCase
import com.practice.quzzy.domain.usecase.quiz.EnsureQuizCodeUseCase
import com.practice.quzzy.domain.usecase.quiz.ObserveAdminQuizzesUseCase
import com.practice.quzzy.domain.usecase.quiz.UpdateQuizUseCase
import com.practice.quzzy.domain.usecase.report.ObserveAdminReportsUseCase
import com.practice.quzzy.domain.usecase.report.UpdateReportStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AdminTab { QUIZZES, RESULTS, REPORTS, PROFILE }

enum class QuizStatusFilter(val label: String) {
    ALL("All"),
    PUBLISHED("Published"),
    DRAFT("Draft")
}

enum class ReportFilter(val label: String) {
    ALL("All"),
    OPEN("Open"),
    RESOLVED("Resolved")
}

data class AdminDashboardUiState(
    val selectedTab: AdminTab = AdminTab.QUIZZES,
    val quizzes: List<Quiz> = emptyList(),
    val attempts: List<QuizAttempt> = emptyList(),
    val reports: List<QuestionReport> = emptyList(),
    val quizSearchQuery: String = "",
    val resultsSearchQuery: String = "",
    val quizStatusFilter: QuizStatusFilter = QuizStatusFilter.ALL,
    val reportFilter: ReportFilter = ReportFilter.ALL,
    val isLoadingQuizzes: Boolean = false,
    val isLoadingAttempts: Boolean = false,
    val isLoadingReports: Boolean = false,
    val quizToDelete: Quiz? = null,
    val message: String? = null,
    val errorMessage: String? = null
) {
    val openReportCount: Int get() = reports.count { it.status == ReportStatus.OPEN }

    /** Excludes orphaned attempts left behind by quizzes deleted before cascade delete was added. */
    val activeAttempts: List<QuizAttempt>
        get() {
            if (quizzes.isEmpty()) return emptyList()
            val validQuizIds = quizzes.map { it.id }.toSet()
            return attempts.filter { it.quizId in validQuizIds }
        }

    val filteredResultsQuizzes: List<Quiz>
        get() {
            val q = resultsSearchQuery.trim()
            return quizzes.filter { quiz ->
                q.isBlank() ||
                    quiz.title.contains(q, ignoreCase = true) ||
                    quiz.category.contains(q, ignoreCase = true) ||
                    quiz.quizCode.contains(q, ignoreCase = true)
            }
        }

    val filteredQuizzes: List<Quiz>
        get() {
            val q = quizSearchQuery.trim()
            return quizzes.filter { quiz ->
                val matchesStatus = when (quizStatusFilter) {
                    QuizStatusFilter.ALL -> true
                    QuizStatusFilter.PUBLISHED -> quiz.isPublished
                    QuizStatusFilter.DRAFT -> !quiz.isPublished
                }
                val matchesQuery = q.isBlank() ||
                    quiz.title.contains(q, ignoreCase = true) ||
                    quiz.category.contains(q, ignoreCase = true) ||
                    quiz.quizCode.contains(q, ignoreCase = true)
                matchesStatus && matchesQuery
            }
        }

    val filteredReports: List<QuestionReport>
        get() = when (reportFilter) {
            ReportFilter.ALL -> reports
            ReportFilter.OPEN -> reports.filter { it.status == ReportStatus.OPEN }
            ReportFilter.RESOLVED -> reports.filter { it.status == ReportStatus.RESOLVED }
        }
}

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val observeAdminQuizzesUseCase: ObserveAdminQuizzesUseCase,
    private val observeAdminAttemptsUseCase: ObserveAdminAttemptsUseCase,
    private val observeAdminReportsUseCase: ObserveAdminReportsUseCase,
    private val updateReportStatusUseCase: UpdateReportStatusUseCase,
    private val ensureQuizCodeUseCase: EnsureQuizCodeUseCase,
    private val updateQuizUseCase: UpdateQuizUseCase,
    private val deleteQuizUseCase: DeleteQuizUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    private var quizzesJob: Job? = null
    private var attemptsJob: Job? = null
    private var reportsJob: Job? = null
    private var boundCreatorUid: String? = null
    private var boundAdminId: String? = null

    fun bindAdmin(creatorUid: String, adminId: String) {
        if (creatorUid.isNotBlank() && creatorUid != boundCreatorUid) {
            boundCreatorUid = creatorUid
            quizzesJob?.cancel()
            quizzesJob = viewModelScope.launch {
                observeAdminQuizzesUseCase(creatorUid).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> _uiState.update {
                            it.copy(isLoadingQuizzes = true, errorMessage = null)
                        }

                        is Resource.Success -> _uiState.update {
                            it.copy(
                                isLoadingQuizzes = false,
                                quizzes = resource.data,
                                errorMessage = null
                            )
                        }

                        is Resource.Error -> _uiState.update {
                            it.copy(isLoadingQuizzes = false, errorMessage = resource.message)
                        }
                    }
                }
            }
        }

        if (adminId.isNotBlank() && adminId != boundAdminId) {
            boundAdminId = adminId
            attemptsJob?.cancel()
            attemptsJob = viewModelScope.launch {
                observeAdminAttemptsUseCase(adminId).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> _uiState.update {
                            it.copy(isLoadingAttempts = true)
                        }

                        is Resource.Success -> _uiState.update {
                            it.copy(isLoadingAttempts = false, attempts = resource.data)
                        }

                        is Resource.Error -> _uiState.update {
                            it.copy(isLoadingAttempts = false, errorMessage = resource.message)
                        }
                    }
                }
            }

            reportsJob?.cancel()
            reportsJob = viewModelScope.launch {
                observeAdminReportsUseCase(adminId).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> _uiState.update {
                            it.copy(isLoadingReports = true)
                        }

                        is Resource.Success -> _uiState.update {
                            it.copy(isLoadingReports = false, reports = resource.data)
                        }

                        is Resource.Error -> _uiState.update {
                            it.copy(isLoadingReports = false, errorMessage = resource.message)
                        }
                    }
                }
            }
        }
    }

    fun onTabSelected(tab: AdminTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onQuizSearchQueryChanged(query: String) {
        _uiState.update { it.copy(quizSearchQuery = query) }
    }

    fun onResultsSearchQueryChanged(query: String) {
        _uiState.update { it.copy(resultsSearchQuery = query) }
    }

    fun onQuizStatusFilterSelected(filter: QuizStatusFilter) {
        _uiState.update { it.copy(quizStatusFilter = filter) }
    }

    fun onReportFilterSelected(filter: ReportFilter) {
        _uiState.update { it.copy(reportFilter = filter) }
    }

    fun toggleReportStatus(report: QuestionReport) {
        val nextStatus = if (report.status == ReportStatus.OPEN) {
            ReportStatus.RESOLVED
        } else {
            ReportStatus.OPEN
        }
        viewModelScope.launch {
            when (val result = updateReportStatusUseCase(report.id, nextStatus)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        message = if (nextStatus == ReportStatus.RESOLVED) {
                            "Report marked as resolved."
                        } else {
                            "Report reopened."
                        },
                        errorMessage = null
                    )
                }

                is Resource.Error -> _uiState.update {
                    it.copy(errorMessage = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun generateQuizCode(quiz: Quiz) {
        viewModelScope.launch {
            when (val result = ensureQuizCodeUseCase(quiz.id)) {
                is Resource.Success -> _uiState.update {
                    it.copy(message = "Quiz ID generated: ${result.data}", errorMessage = null)
                }

                is Resource.Error -> _uiState.update {
                    it.copy(errorMessage = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun togglePublishQuiz(quiz: Quiz) {
        if (!quiz.isPublished && quiz.questionCount <= 0) {
            _uiState.update {
                it.copy(errorMessage = "Add at least one question before publishing \"${quiz.title}\".")
            }
            return
        }
        viewModelScope.launch {
            when (val result = updateQuizUseCase(quiz.copy(isPublished = !quiz.isPublished))) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        message = if (!quiz.isPublished) "Quiz published." else "Quiz moved to draft.",
                        errorMessage = null
                    )
                }

                is Resource.Error -> _uiState.update {
                    it.copy(errorMessage = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun requestDeleteQuiz(quiz: Quiz) {
        _uiState.update { it.copy(quizToDelete = quiz) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(quizToDelete = null) }
    }

    fun confirmDeleteQuiz() {
        val quiz = _uiState.value.quizToDelete ?: return
        _uiState.update { it.copy(quizToDelete = null) }
        viewModelScope.launch {
            when (val result = deleteQuizUseCase(quiz.id)) {
                is Resource.Success -> _uiState.update {
                    it.copy(message = "Deleted \"${quiz.title}\".", errorMessage = null)
                }

                is Resource.Error -> _uiState.update {
                    it.copy(errorMessage = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(message = null, errorMessage = null) }
    }
}
