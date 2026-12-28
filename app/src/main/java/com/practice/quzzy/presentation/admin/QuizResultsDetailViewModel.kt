package com.practice.quzzy.presentation.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.core.common.computePercentage
import com.practice.quzzy.domain.model.ExamShift
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.usecase.attempt.ObserveAdminAttemptsUseCase
import com.practice.quzzy.domain.usecase.attempt.UpdateAttemptShiftUseCase
import com.practice.quzzy.domain.usecase.quiz.GetQuizByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuestionAccuracyStat(
    val questionIndex: Int,
    val questionText: String,
    val correctCount: Int,
    val totalCount: Int
) {
    val accuracyPercent: Int get() = computePercentage(correctCount, totalCount)
}

data class ShiftAttemptGroup(
    val shift: ExamShift,
    val attempts: List<QuizAttempt>
)

data class QuizResultsDetailUiState(
    val quiz: Quiz? = null,
    val allQuizAttempts: List<QuizAttempt> = emptyList(),
    val selectedShiftFilter: ExamShift? = null,
    val searchQuery: String = "",
    val shiftEditTarget: QuizAttempt? = null,
    val isUpdatingShift: Boolean = false,
    val isLoading: Boolean = true,
    val message: String? = null,
    val errorMessage: String? = null
) {
    val passingScorePercent: Int get() = quiz?.passingScorePercent ?: 50

    val rankedAttempts: List<QuizAttempt>
        get() = allQuizAttempts.sortedWith(
            compareByDescending<QuizAttempt> { computePercentage(it.score, it.totalQuestions) }
                .thenByDescending { it.score }
                .thenBy { it.submittedAt }
        )

    val rankByAttemptId: Map<String, Int>
        get() = rankedAttempts.mapIndexed { index, attempt -> attempt.id to (index + 1) }.toMap()

    val filteredAttempts: List<QuizAttempt>
        get() {
            val q = searchQuery.trim()
            return rankedAttempts.filter { attempt ->
                val attemptShift = ExamShift.fromName(attempt.shift)
                val matchesShift = selectedShiftFilter == null || attemptShift == selectedShiftFilter
                val matchesQuery = q.isBlank() ||
                    attempt.userName.contains(q, ignoreCase = true) ||
                    attemptShift.label.contains(q, ignoreCase = true)
                matchesShift && matchesQuery
            }
        }

    val shiftGroups: List<ShiftAttemptGroup>
        get() {
            val grouped = filteredAttempts.groupBy { ExamShift.fromName(it.shift) }
            return ExamShift.entries.mapNotNull { shift ->
                val list = grouped[shift].orEmpty()
                if (list.isNotEmpty()) ShiftAttemptGroup(shift = shift, attempts = list) else null
            }
        }

    val shiftCounts: Map<ExamShift, Int>
        get() = allQuizAttempts.groupingBy { ExamShift.fromName(it.shift) }.eachCount()

    val questionStats: List<QuestionAccuracyStat>
        get() {
            val stats = mutableMapOf<String, MutableList<Pair<String, Boolean>>>()
            val order = mutableListOf<String>()
            allQuizAttempts.forEach { attempt ->
                attempt.responses.forEach { response ->
                    val key = response.questionId.ifBlank { response.questionText }
                    if (key !in stats) {
                        stats[key] = mutableListOf()
                        order.add(key)
                    }
                    stats[key]?.add(response.questionText to response.isCorrect)
                }
            }
            return order.mapIndexedNotNull { idx, key ->
                val entries = stats[key].orEmpty()
                if (entries.isEmpty()) return@mapIndexedNotNull null
                QuestionAccuracyStat(
                    questionIndex = idx,
                    questionText = entries.first().first,
                    correctCount = entries.count { it.second },
                    totalCount = entries.size
                )
            }
        }

    val avgScorePercent: Int
        get() {
            val percentages = allQuizAttempts.mapNotNull { attempt ->
                if (attempt.totalQuestions > 0) computePercentage(attempt.score, attempt.totalQuestions) else null
            }
            return if (percentages.isNotEmpty()) {
                kotlin.math.round(percentages.average()).toInt()
            } else {
                0
            }
        }

    val passCount: Int
        get() = allQuizAttempts.count { attempt ->
            attempt.totalQuestions > 0 && computePercentage(attempt.score, attempt.totalQuestions) >= passingScorePercent
        }
}

@HiltViewModel
class QuizResultsDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getQuizByIdUseCase: GetQuizByIdUseCase,
    private val observeAdminAttemptsUseCase: ObserveAdminAttemptsUseCase,
    private val updateAttemptShiftUseCase: UpdateAttemptShiftUseCase
) : ViewModel() {

    private val quizId: String = checkNotNull(savedStateHandle.get<String>("quizId"))

    private val _uiState = MutableStateFlow(QuizResultsDetailUiState())
    val uiState: StateFlow<QuizResultsDetailUiState> = _uiState.asStateFlow()

    private var attemptsJob: Job? = null
    private var boundAdminId: String? = null

    init {
        loadQuiz()
    }

    fun bindAdmin(adminId: String) {
        if (adminId.isBlank() || adminId == boundAdminId) return
        boundAdminId = adminId
        attemptsJob?.cancel()
        attemptsJob = viewModelScope.launch {
            observeAdminAttemptsUseCase(adminId).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            allQuizAttempts = resource.data.filter { a -> a.quizId == quizId }
                        )
                    }

                    is Resource.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = resource.message)
                    }
                }
            }
        }
    }

    private fun loadQuiz() {
        viewModelScope.launch {
            when (val result = getQuizByIdUseCase(quizId)) {
                is Resource.Success -> _uiState.update { it.copy(quiz = result.data) }
                is Resource.Error -> _uiState.update { it.copy(errorMessage = result.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun onShiftFilterSelected(shift: ExamShift?) {
        _uiState.update { it.copy(selectedShiftFilter = shift) }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openShiftEditDialog(attempt: QuizAttempt) {
        _uiState.update { it.copy(shiftEditTarget = attempt, errorMessage = null) }
    }

    fun dismissShiftEditDialog() {
        _uiState.update { it.copy(shiftEditTarget = null) }
    }

    fun assignShift(shift: ExamShift) {
        val target = _uiState.value.shiftEditTarget ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingShift = true, errorMessage = null) }
            when (val result = updateAttemptShiftUseCase(target.id, shift)) {
                is Resource.Success -> _uiState.update { state ->
                    state.copy(
                        isUpdatingShift = false,
                        shiftEditTarget = null,
                        allQuizAttempts = state.allQuizAttempts.map {
                            if (it.id == target.id) it.copy(shift = shift.name) else it
                        },
                        message = "Assigned ${target.userName.ifBlank { "user" }} to ${shift.label}."
                    )
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isUpdatingShift = false, errorMessage = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun buildCsvReport(): String {
        val state = _uiState.value
        val quizTitle = state.quiz?.title ?: "Quiz"
        return buildString {
            appendLine("Rank,User Name,Shift,Score,Total,Percentage,Status,Submitted At")
            state.rankedAttempts.forEachIndexed { idx, attempt ->
                val pct = computePercentage(attempt.score, attempt.totalQuestions)
                val shift = ExamShift.fromName(attempt.shift).label
                val status = if (pct >= state.passingScorePercent) "PASS" else "FAIL"
                val safeName = "\"${attempt.userName.replace("\"", "\"\"")}\""
                val dateStr = "\"${com.practice.quzzy.core.common.formatTimestamp(attempt.submittedAt)}\""
                appendLine("${idx + 1},$safeName,\"$shift\",${attempt.score},${attempt.totalQuestions},$pct%,$status,$dateStr")
            }
        }.trim()
    }

    fun clearFeedback() {
        _uiState.update { it.copy(message = null, errorMessage = null) }
    }
}
