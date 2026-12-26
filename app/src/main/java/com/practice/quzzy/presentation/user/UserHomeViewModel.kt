package com.practice.quzzy.presentation.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.usecase.attempt.ObserveUserAttemptsUseCase
import com.practice.quzzy.domain.usecase.quiz.ObserveQuizzesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class UserTab { QUIZZES, HISTORY, PROFILE }

data class UserHomeUiState(
    val selectedTab: UserTab = UserTab.QUIZZES,
    val quizzes: List<Quiz> = emptyList(),
    val attempts: List<QuizAttempt> = emptyList(),
    val isLoadingQuizzes: Boolean = false,
    val isLoadingAttempts: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class UserHomeViewModel @Inject constructor(
    private val observeQuizzesUseCase: ObserveQuizzesUseCase,
    private val observeUserAttemptsUseCase: ObserveUserAttemptsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserHomeUiState())
    val uiState: StateFlow<UserHomeUiState> = _uiState.asStateFlow()

    private var attemptsJob: Job? = null
    private var observedUserId: String? = null

    init {
        observePublishedQuizzes()
    }

    private fun observePublishedQuizzes() {
        viewModelScope.launch {
            observeQuizzesUseCase(publishedOnly = true).collect { resource ->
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

    fun bindUser(userId: String) {
        if (userId.isBlank() || userId == observedUserId) return
        observedUserId = userId
        attemptsJob?.cancel()
        attemptsJob = viewModelScope.launch {
            observeUserAttemptsUseCase(userId).collect { resource ->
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

    fun onTabSelected(tab: UserTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }
}
