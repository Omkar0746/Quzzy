package com.practice.quzzy.presentation.admin.viewmodels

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
import com.practice.quzzy.domain.usecase.quiz.UpdateQuestionUseCase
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
    val showQuestionDialog: Boolean = false,
    val editingQuestionId: String? = null,
    val editingOrderIndex: Int = 0,
    val questionText: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctOptionIndex: Int = 0,
    val questionImageBase64: String? = null,
    val isProcessingImage: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
) {
    val isEditing: Boolean get() = !editingQuestionId.isNullOrBlank()
}

@HiltViewModel
class ManageQuestionsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getQuizByIdUseCase: GetQuizByIdUseCase,
    private val ensureQuizCodeUseCase: EnsureQuizCodeUseCase,
    private val observeQuizQuestionsUseCase: ObserveQuizQuestionsUseCase,
    private val addQuestionUseCase: AddQuestionUseCase,
    private val updateQuestionUseCase: UpdateQuestionUseCase,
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
                showQuestionDialog = true,
                editingQuestionId = null,
                editingOrderIndex = 0,
                questionText = "",
                options = listOf("", "", "", ""),
                correctOptionIndex = 0,
                questionImageBase64 = null,
                isProcessingImage = false,
                errorMessage = null
            )
        }
    }

    fun openEditDialog(question: Question) {
        val normalizedOptions = question.options.toMutableList().apply {
            while (size < 4) add("")
        }.take(4)
        _uiState.update {
            it.copy(
                showQuestionDialog = true,
                editingQuestionId = question.id,
                editingOrderIndex = question.orderIndex,
                questionText = question.text,
                options = normalizedOptions,
                correctOptionIndex = question.correctOptionIndex.coerceIn(0, 3),
                questionImageBase64 = question.imageBase64,
                isProcessingImage = false,
                errorMessage = null
            )
        }
    }

    fun dismissQuestionDialog() {
        _uiState.update {
            it.copy(
                showQuestionDialog = false,
                editingQuestionId = null,
                isProcessingImage = false,
                errorMessage = null
            )
        }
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

    fun setProcessingImage(processing: Boolean) {
        _uiState.update { it.copy(isProcessingImage = processing) }
    }

    fun onQuestionImageSelected(base64: String?) {
        _uiState.update {
            it.copy(
                questionImageBase64 = base64,
                isProcessingImage = false,
                errorMessage = null
            )
        }
    }

    fun onQuestionImageError(message: String) {
        _uiState.update {
            it.copy(isProcessingImage = false, errorMessage = message)
        }
    }

    fun saveQuestion() {
        val state = _uiState.value
        val editingId = state.editingQuestionId
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            if (!editingId.isNullOrBlank()) {
                val updated = Question(
                    id = editingId,
                    quizId = quizId,
                    text = state.questionText,
                    options = state.options,
                    correctOptionIndex = state.correctOptionIndex,
                    orderIndex = state.editingOrderIndex,
                    imageBase64 = state.questionImageBase64
                )
                when (val result = updateQuestionUseCase(quizId, updated)) {
                    is Resource.Success -> _uiState.update {
                        it.copy(
                            isSaving = false,
                            showQuestionDialog = false,
                            editingQuestionId = null,
                            questionImageBase64 = null,
                            message = "Question updated."
                        )
                    }

                    is Resource.Error -> _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }

                    Resource.Loading -> Unit
                }
            } else {
                val nextOrderIndex = (state.questions.maxOfOrNull { it.orderIndex } ?: -1) + 1
                val question = Question(
                    quizId = quizId,
                    text = state.questionText,
                    options = state.options,
                    correctOptionIndex = state.correctOptionIndex,
                    orderIndex = nextOrderIndex,
                    imageBase64 = state.questionImageBase64
                )
                when (val result = addQuestionUseCase(quizId, question)) {
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                showQuestionDialog = false,
                                questionText = "",
                                options = listOf("", "", "", ""),
                                correctOptionIndex = 0,
                                questionImageBase64 = null,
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
