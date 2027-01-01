package com.practice.quzzy.presentation.user.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.ExamShift
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.model.QuestionResponse
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.usecase.attempt.CheckQuizAttemptedUseCase
import com.practice.quzzy.domain.usecase.attempt.SubmitQuizAttemptUseCase
import com.practice.quzzy.domain.usecase.quiz.GetQuizByIdUseCase
import com.practice.quzzy.domain.usecase.quiz.ObserveQuizQuestionsUseCase
import com.practice.quzzy.domain.usecase.report.SubmitQuestionReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

data class QuizPlayerUiState(
    val quiz: Quiz? = null,
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val remainingSeconds: Int = 0,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val alreadyAttempted: Boolean = false,
    val showSubmitConfirmDialog: Boolean = false,
    val appSwitchCount: Int = 0,
    val showAppSwitchWarningDialog: Boolean = false,
    val autoSubmitReason: String? = null,
    val submittedAttempt: QuizAttempt? = null,
    val saveWarning: String? = null,
    val errorMessage: String? = null,
    // Question reporting
    val reportQuestionTarget: IndexedValue<Question>? = null,
    val isSubmittingReport: Boolean = false,
    val reportError: String? = null,
    val reportMessage: String? = null
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)

    val unansweredCount: Int
        get() = (questions.size - selectedAnswers.size).coerceAtLeast(0)

    val isLastQuestion: Boolean
        get() = questions.isNotEmpty() && currentQuestionIndex == questions.lastIndex
}

@HiltViewModel
class QuizPlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getQuizByIdUseCase: GetQuizByIdUseCase,
    private val observeQuizQuestionsUseCase: ObserveQuizQuestionsUseCase,
    private val checkQuizAttemptedUseCase: CheckQuizAttemptedUseCase,
    private val submitQuizAttemptUseCase: SubmitQuizAttemptUseCase,
    private val submitQuestionReportUseCase: SubmitQuestionReportUseCase
) : ViewModel() {

    private val quizId: String = checkNotNull(savedStateHandle.get<String>("quizId"))
    private val assignedShift: ExamShift = ExamShift.fromName(savedStateHandle.get<String>("shift"))

    private val _uiState = MutableStateFlow(QuizPlayerUiState())
    val uiState: StateFlow<QuizPlayerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var currentUserId: String = ""
    private var currentUserName: String = ""
    private var startedForUserId: String? = null

    fun bindUser(userId: String, userName: String) {
        currentUserId = userId
        currentUserName = userName
        if (userId.isNotBlank() && startedForUserId != userId) {
            startedForUserId = userId
            loadQuizAndQuestions(userId)
        }
    }

    private fun loadQuizAndQuestions(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, alreadyAttempted = false) }

            val attemptCheck = checkQuizAttemptedUseCase(userId, quizId)
            if (attemptCheck is Resource.Success && attemptCheck.data) {
                _uiState.update {
                    it.copy(isLoading = false, alreadyAttempted = true)
                }
                return@launch
            }

            val quizResult = getQuizByIdUseCase(quizId)
            val quiz = when (quizResult) {
                is Resource.Success -> quizResult.data
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = quizResult.message) }
                    return@launch
                }
                Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Unable to load quiz.") }
                    return@launch
                }
            }

            val questionsResult = observeQuizQuestionsUseCase(quizId)
                .first { it !is Resource.Loading }

            when (questionsResult) {
                is Resource.Success -> {
                    if (questionsResult.data.isEmpty()) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                quiz = quiz,
                                errorMessage = "This quiz has no questions yet."
                            )
                        }
                    } else {
                        val totalSeconds = (quiz.durationMinutes * 60).coerceAtLeast(60)
                        val preparedQuestions = if (quiz.shuffleQuestions) {
                            questionsResult.data.shuffled()
                        } else {
                            questionsResult.data
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                quiz = quiz,
                                questions = preparedQuestions,
                                remainingSeconds = totalSeconds
                            )
                        }
                        startTimer()
                    }
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, quiz = quiz, errorMessage = questionsResult.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0 && _uiState.value.submittedAttempt == null) {
                delay(1.seconds)
                _uiState.update { state ->
                    state.copy(remainingSeconds = (state.remainingSeconds - 1).coerceAtLeast(0))
                }
            }
            if (_uiState.value.submittedAttempt == null && !_uiState.value.isSubmitting) {
                submitQuiz()
            }
        }
    }

    fun selectOption(questionId: String, optionIndex: Int) {
        if (_uiState.value.submittedAttempt != null) return
        _uiState.update { state ->
            state.copy(selectedAnswers = state.selectedAnswers + (questionId to optionIndex))
        }
    }

    fun nextQuestion() {
        _uiState.update { state ->
            if (state.currentQuestionIndex < state.questions.lastIndex) {
                state.copy(currentQuestionIndex = state.currentQuestionIndex + 1)
            } else {
                state
            }
        }
    }

    fun previousQuestion() {
        _uiState.update { state ->
            if (state.currentQuestionIndex > 0) {
                state.copy(currentQuestionIndex = state.currentQuestionIndex - 1)
            } else {
                state
            }
        }
    }

    fun goToQuestion(index: Int) {
        _uiState.update { state ->
            if (index in state.questions.indices) {
                state.copy(currentQuestionIndex = index)
            } else {
                state
            }
        }
    }

    fun openReportCurrentQuestion() {
        val state = _uiState.value
        val current = state.currentQuestion ?: return
        _uiState.update {
            it.copy(
                reportQuestionTarget = IndexedValue(state.currentQuestionIndex, current),
                reportError = null
            )
        }
    }

    fun openReportForQuestion(index: Int, question: Question) {
        _uiState.update {
            it.copy(
                reportQuestionTarget = IndexedValue(index, question),
                reportError = null
            )
        }
    }

    fun dismissReportDialog() {
        _uiState.update { it.copy(reportQuestionTarget = null, reportError = null) }
    }

    fun submitReport(reason: String, message: String) {
        if (currentUserId.isBlank()) {
            _uiState.update { it.copy(reportError = "Please sign in again to submit a report.") }
            return
        }
        val quiz = _uiState.value.quiz ?: return
        val target = _uiState.value.reportQuestionTarget ?: return
        val report = QuestionReport(
            quizId = quiz.id,
            quizTitle = quiz.title,
            adminId = quiz.adminId,
            questionId = target.value.id,
            questionText = target.value.text,
            userId = currentUserId,
            userName = currentUserName,
            reason = reason,
            message = message
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingReport = true, reportError = null) }
            when (val result = submitQuestionReportUseCase(report)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isSubmittingReport = false,
                        reportQuestionTarget = null,
                        reportError = null,
                        reportMessage = "Report sent to admin."
                    )
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isSubmittingReport = false, reportError = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun clearReportMessage() {
        _uiState.update { it.copy(reportMessage = null) }
    }

    fun requestSubmit() {
        val state = _uiState.value
        if (state.unansweredCount > 0) {
            _uiState.update { it.copy(showSubmitConfirmDialog = true) }
        } else {
            submitQuiz()
        }
    }

    fun dismissSubmitDialog() {
        _uiState.update { it.copy(showSubmitConfirmDialog = false) }
    }

    fun onAppBackgrounded() {
        val state = _uiState.value
        val proctoringOn = state.quiz?.proctoringEnabled ?: true
        val isExamActive = proctoringOn &&
            !state.isLoading &&
            !state.alreadyAttempted &&
            state.errorMessage == null &&
            state.submittedAttempt == null &&
            !state.isSubmitting &&
            state.questions.isNotEmpty()
        if (!isExamActive) return

        if (state.appSwitchCount == 0) {
            _uiState.update {
                it.copy(
                    appSwitchCount = 1,
                    showAppSwitchWarningDialog = true
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    appSwitchCount = state.appSwitchCount + 1,
                    showAppSwitchWarningDialog = false,
                    autoSubmitReason = "Your test was automatically submitted because you left or switched apps again during the exam."
                )
            }
            submitQuiz()
        }
    }

    fun dismissAppSwitchWarning() {
        _uiState.update { it.copy(showAppSwitchWarningDialog = false) }
    }

    fun submitQuiz() {
        val state = _uiState.value
        if (state.isSubmitting || state.submittedAttempt != null || state.alreadyAttempted) return
        val quiz = state.quiz ?: return

        timerJob?.cancel()
        _uiState.update { it.copy(isSubmitting = true, showSubmitConfirmDialog = false) }

        val responses = state.questions.map { question ->
            QuestionResponse(
                questionId = question.id,
                questionText = question.text,
                options = question.options,
                correctOptionIndex = question.correctOptionIndex,
                selectedOptionIndex = state.selectedAnswers[question.id],
                questionImageBase64 = question.imageBase64
            )
        }
        val score = responses.count { it.isCorrect }

        val attempt = QuizAttempt(
            quizId = quiz.id,
            quizTitle = quiz.title,
            adminId = quiz.adminId,
            userId = currentUserId,
            userName = currentUserName,
            shift = assignedShift.name,
            score = score,
            totalQuestions = state.questions.size,
            submittedAt = System.currentTimeMillis(),
            responses = responses
        )

        viewModelScope.launch {
            when (val result = submitQuizAttemptUseCase(attempt)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submittedAttempt = attempt.copy(id = result.data)
                    )
                }

                is Resource.Error -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submittedAttempt = attempt,
                        saveWarning = result.message
                    )
                }

                Resource.Loading -> Unit
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
