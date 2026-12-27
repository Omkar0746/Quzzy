package com.practice.quzzy.presentation.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.usecase.quiz.AddQuestionUseCase
import com.practice.quzzy.domain.usecase.quiz.DeleteQuestionUseCase
import com.practice.quzzy.domain.usecase.quiz.EnsureQuizCodeUseCase
import com.practice.quzzy.domain.usecase.quiz.GetQuizByIdUseCase
import com.practice.quzzy.domain.usecase.quiz.ObserveQuizQuestionsUseCase
import com.practice.quzzy.domain.usecase.quiz.UpdateQuizUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManageQuestionsUiState(
    val quiz: Quiz? = null,
    val questions: List<Question> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val showAddDialog: Boolean = false,
    val questionText: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctOptionIndex: Int = 0,
    val message: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class ManageQuestionsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getQuizByIdUseCase: GetQuizByIdUseCase,
    private val ensureQuizCodeUseCase: EnsureQuizCodeUseCase,
    private val observeQuizQuestionsUseCase: ObserveQuizQuestionsUseCase,
    private val addQuestionUseCase: AddQuestionUseCase,
    private val deleteQuestionUseCase: DeleteQuestionUseCase,
    private val updateQuizUseCase: UpdateQuizUseCase
) : ViewModel() {

    private val quizId: String = checkNotNull(savedStateHandle.get<String>("quizId"))

    private val _uiState = MutableStateFlow(ManageQuestionsUiState())
    val uiState: StateFlow<ManageQuestionsUiState> = _uiState.asStateFlow()

    init {
        loadQuiz()
        observeQuestions()
    }

    private fun loadQuiz() {
        viewModelScope.launch {
            when (val result = getQuizByIdUseCase(quizId)) {
                is Resource.Success -> {
                    var loadedQuiz = result.data
                    if (loadedQuiz.quizCode.isBlank()) {
                        val ensured = ensureQuizCodeUseCase(loadedQuiz.id)
                        if (ensured is Resource.Success) {
                            loadedQuiz = loadedQuiz.copy(quizCode = ensured.data)
                        }
                    }
                    _uiState.update { it.copy(quiz = loadedQuiz) }
                }

                is Resource.Error -> _uiState.update { it.copy(errorMessage = result.message) }
                Resource.Loading -> Unit
            }
        }
    }

    private fun observeQuestions() {
        viewModelScope.launch {
            observeQuizQuestionsUseCase(quizId).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> _uiState.update {
                        it.copy(isLoading = false, questions = resource.data)
                    }

                    is Resource.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = resource.message)
                    }
                }
            }
        }
    }

    fun openAddDialog() {
        _uiState.update {
            it.copy(
                showAddDialog = true,
                questionText = "",
                options = listOf("", "", "", ""),
                correctOptionIndex = 0,
                errorMessage = null
            )
        }
    }

    fun dismissAddDialog() {
        _uiState.update { it.copy(showAddDialog = false, errorMessage = null) }
    }

    fun onQuestionTextChanged(value: String) {
        _uiState.update { it.copy(questionText = value, errorMessage = null) }
    }

    fun onOptionChanged(index: Int, value: String) {
        _uiState.update { state ->
            val updated = state.options.toMutableList()
            if (index in updated.indices) {
                updated[index] = value
            }
            state.copy(options = updated, errorMessage = null)
        }
    }

    fun onCorrectOptionSelected(index: Int) {
        _uiState.update { it.copy(correctOptionIndex = index) }
    }

    fun addQuestion() {
        val state = _uiState.value
        val nextOrderIndex = (state.questions.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val question = Question(
            quizId = quizId,
            text = state.questionText,
            options = state.options,
            correctOptionIndex = state.correctOptionIndex,
            orderIndex = nextOrderIndex
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = addQuestionUseCase(quizId, question)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            showAddDialog = false,
                            questionText = "",
                            options = listOf("", "", "", ""),
                            correctOptionIndex = 0,
                            message = "Question added."
                        )
                    }
                    loadQuiz()
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun deleteQuestion(question: Question) {
        viewModelScope.launch {
            when (val result = deleteQuestionUseCase(quizId, question.id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(message = "Question deleted.") }
                    loadQuiz()
                }

                is Resource.Error -> _uiState.update { it.copy(errorMessage = result.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun togglePublishQuiz() {
        val currentQuiz = _uiState.value.quiz ?: return
        if (!currentQuiz.isPublished && _uiState.value.questions.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Add at least one question before publishing.") }
            return
        }
        val updated = currentQuiz.copy(
            isPublished = !currentQuiz.isPublished,
            questionCount = _uiState.value.questions.size
        )
        viewModelScope.launch {
            when (val result = updateQuizUseCase(updated)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        quiz = updated,
                        message = if (updated.isPublished) "Quiz is now live!" else "Quiz moved to draft."
                    )
                }

                is Resource.Error -> _uiState.update { it.copy(errorMessage = result.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(message = null, errorMessage = null) }
    }
}
