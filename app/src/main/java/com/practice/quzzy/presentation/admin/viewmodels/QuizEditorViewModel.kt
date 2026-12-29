package com.practice.quzzy.presentation.admin.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.usecase.quiz.CreateQuizUseCase
import com.practice.quzzy.domain.usecase.quiz.GetQuizByIdUseCase
import com.practice.quzzy.domain.usecase.quiz.UpdateQuizUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizEditorUiState(
    val quizId: String? = null,
    val quizCode: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val durationMinutes: String = "15",
    val passingScoreInput: String = "50",
    val shuffleQuestions: Boolean = false,
    val showAnswersAfterSubmit: Boolean = true,
    val proctoringEnabled: Boolean = true,
    val isPublished: Boolean = false,
    val questionCount: Int = 0,
    val createdBy: String = "",
    val adminId: String = "",
    val createdAt: Long = 0L,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val savedQuizId: String? = null,
    val errorMessage: String? = null
) {
    val isEditMode: Boolean get() = !quizId.isNullOrBlank()
    val parsedPassingScore: Int get() = passingScoreInput.toIntOrNull()?.coerceIn(1, 100) ?: 50
    val parsedDurationMinutes: Int get() = durationMinutes.toIntOrNull() ?: 0
}

@HiltViewModel
class QuizEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getQuizByIdUseCase: GetQuizByIdUseCase,
    private val createQuizUseCase: CreateQuizUseCase,
    private val updateQuizUseCase: UpdateQuizUseCase
) : ViewModel() {

    private val rawQuizId: String? = savedStateHandle.get<String>("quizId")
        ?.takeIf { it.isNotBlank() && it != "new" }

    private val _uiState = MutableStateFlow(QuizEditorUiState(quizId = rawQuizId))
    val uiState: StateFlow<QuizEditorUiState> = _uiState.asStateFlow()

    init {
        if (rawQuizId != null) {
            loadQuiz(rawQuizId)
        }
    }

    private fun loadQuiz(quizId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = getQuizByIdUseCase(quizId)) {
                is Resource.Success -> {
                    val quiz = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            quizCode = quiz.quizCode,
                            title = quiz.title,
                            description = quiz.description,
                            category = quiz.category,
                            durationMinutes = quiz.durationMinutes.toString(),
                            passingScoreInput = quiz.passingScorePercent.toString(),
                            shuffleQuestions = quiz.shuffleQuestions,
                            showAnswersAfterSubmit = quiz.showAnswersAfterSubmit,
                            proctoringEnabled = quiz.proctoringEnabled,
                            isPublished = quiz.isPublished,
                            questionCount = quiz.questionCount,
                            createdBy = quiz.createdBy,
                            adminId = quiz.adminId,
                            createdAt = quiz.createdAt
                        )
                    }
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(title = value, errorMessage = null) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun onCategoryChanged(value: String) {
        _uiState.update { it.copy(category = value, errorMessage = null) }
    }

    fun onDurationChanged(value: String) {
        if (value.length <= 3 && value.all { it.isDigit() }) {
            _uiState.update { it.copy(durationMinutes = value, errorMessage = null) }
        }
    }

    fun onPassingScoreChanged(value: String) {
        if (value.length <= 3 && value.all { it.isDigit() }) {
            _uiState.update { it.copy(passingScoreInput = value, errorMessage = null) }
        }
    }

    fun onShuffleQuestionsChanged(enabled: Boolean) {
        _uiState.update { it.copy(shuffleQuestions = enabled) }
    }

    fun onShowAnswersChanged(enabled: Boolean) {
        _uiState.update { it.copy(showAnswersAfterSubmit = enabled) }
    }

    fun onProctoringChanged(enabled: Boolean) {
        _uiState.update { it.copy(proctoringEnabled = enabled) }
    }

    fun saveQuiz(adminUserId: String, adminCode: String = "") {
        val state = _uiState.value
        val duration = state.durationMinutes.toIntOrNull() ?: 0
        val passing = state.passingScoreInput.toIntOrNull() ?: 0

        when {
            state.title.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Please enter a quiz title.") }
                return
            }
            state.category.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Please enter a category.") }
                return
            }
            duration !in 1..300 -> {
                _uiState.update { it.copy(errorMessage = "Duration must be between 1 and 300 minutes.") }
                return
            }
            passing !in 1..100 -> {
                _uiState.update { it.copy(errorMessage = "Passing mark must be between 1% and 100%.") }
                return
            }
        }

        val quiz = Quiz(
            id = state.quizId.orEmpty(),
            quizCode = state.quizCode,
            title = state.title.trim(),
            description = state.description.trim(),
            category = state.category.trim(),
            durationMinutes = duration,
            passingScorePercent = passing,
            shuffleQuestions = state.shuffleQuestions,
            showAnswersAfterSubmit = state.showAnswersAfterSubmit,
            proctoringEnabled = state.proctoringEnabled,
            createdBy = if (state.createdBy.isNotBlank()) state.createdBy else adminUserId,
            adminId = if (state.adminId.isNotBlank()) state.adminId else adminCode,
            questionCount = state.questionCount,
            isPublished = state.isPublished,
            createdAt = state.createdAt
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            if (state.isEditMode) {
                when (val result = updateQuizUseCase(quiz)) {
                    is Resource.Success -> _uiState.update {
                        it.copy(isSaving = false, savedQuizId = quiz.id)
                    }

                    is Resource.Error -> _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }

                    Resource.Loading -> Unit
                }
            } else {
                when (val result = createQuizUseCase(quiz)) {
                    is Resource.Success -> _uiState.update {
                        it.copy(isSaving = false, savedQuizId = result.data)
                    }

                    is Resource.Error -> _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }

                    Resource.Loading -> Unit
                }
            }
        }
    }
}
