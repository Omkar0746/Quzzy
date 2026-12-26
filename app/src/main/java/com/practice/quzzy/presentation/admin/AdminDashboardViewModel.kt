package com.practice.quzzy.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.usecase.attempt.ObserveAllAttemptsUseCase
import com.practice.quzzy.domain.usecase.quiz.DeleteQuizUseCase
import com.practice.quzzy.domain.usecase.quiz.ObserveQuizzesUseCase
import com.practice.quzzy.domain.usecase.quiz.UpdateQuizUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AdminTab { QUIZZES, RESULTS, PROFILE }

data class AdminDashboardUiState(
    val selectedTab: AdminTab = AdminTab.QUIZZES,
    val quizzes: List<Quiz> = emptyList(),
    val attempts: List<QuizAttempt> = emptyList(),
    val isLoadingQuizzes: Boolean = false,
    val isLoadingAttempts: Boolean = false,
    val quizToDelete: Quiz? = null,
    val message: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val observeQuizzesUseCase: ObserveQuizzesUseCase,
    private val observeAllAttemptsUseCase: ObserveAllAttemptsUseCase,
    private val updateQuizUseCase: UpdateQuizUseCase,
    private val deleteQuizUseCase: DeleteQuizUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    init {
        observeAllQuizzes()
        observeAllAttempts()
    }

    private fun observeAllQuizzes() {
        viewModelScope.launch {
            observeQuizzesUseCase(publishedOnly = false).collect { resource ->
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

    private fun observeAllAttempts() {
        viewModelScope.launch {
            observeAllAttemptsUseCase().collect { resource ->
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
    }

    fun onTabSelected(tab: AdminTab) {
        _uiState.update { it.copy(selectedTab = tab) }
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
