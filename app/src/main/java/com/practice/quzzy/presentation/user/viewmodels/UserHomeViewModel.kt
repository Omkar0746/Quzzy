package com.practice.quzzy.presentation.user.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.AppPreferences
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.ExamShift
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.usecase.attempt.CheckQuizAttemptedUseCase
import com.practice.quzzy.domain.usecase.attempt.ObserveUserAttemptsUseCase
import com.practice.quzzy.domain.usecase.quiz.ObserveQuizzesByAdminIdUseCase
import com.practice.quzzy.domain.usecase.quiz.VerifyQuizCodeUseCase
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
    val adminIdInput: String = "",
    val activeAdminId: String? = null,
    val recentAdminIds: List<String> = emptyList(),
    val selectedCategory: String = "All",
    val quizzes: List<Quiz> = emptyList(),
    val attempts: List<QuizAttempt> = emptyList(),
    val attemptedQuizIds: Set<String> = emptySet(),
    val isLoadingQuizzes: Boolean = false,
    val isLoadingAttempts: Boolean = false,
    val errorMessage: String? = null,
    val searchErrorMessage: String? = null,
    // Quiz ID unlock dialog
    val quizPendingUnlock: Quiz? = null,
    val quizCodeInput: String = "",
    val selectedShift: ExamShift = ExamShift.MORNING,
    val quizCodeError: String? = null,
    val isCheckingAttempt: Boolean = false,
    // One-time-only info popup
    val alreadyAttemptedQuizTitle: String? = null,
    // Navigation trigger once Quiz ID is verified
    val unlockedQuizId: String? = null,
    val unlockedShift: ExamShift = ExamShift.MORNING
) {
    val availableCategories: List<String>
        get() {
            val cats = quizzes.map { it.category.trim() }.filter { it.isNotBlank() }.distinct().sorted()
            return if (cats.size > 1) listOf("All") + cats else emptyList()
        }

    val filteredQuizzes: List<Quiz>
        get() = if (selectedCategory == "All") {
            quizzes
        } else {
            quizzes.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }
}

@HiltViewModel
class UserHomeViewModel @Inject constructor(
    private val observeQuizzesByAdminIdUseCase: ObserveQuizzesByAdminIdUseCase,
    private val observeUserAttemptsUseCase: ObserveUserAttemptsUseCase,
    private val checkQuizAttemptedUseCase: CheckQuizAttemptedUseCase,
    private val verifyQuizCodeUseCase: VerifyQuizCodeUseCase,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        UserHomeUiState(recentAdminIds = appPreferences.recentAdminIds.value)
    )
    val uiState: StateFlow<UserHomeUiState> = _uiState.asStateFlow()

    private var quizzesJob: Job? = null
    private var attemptsJob: Job? = null
    private var observedUserId: String? = null

    init {
        viewModelScope.launch {
            appPreferences.recentAdminIds.collect { recent ->
                _uiState.update { it.copy(recentAdminIds = recent) }
            }
        }
    }

    fun bindUser(userId: String) {
        if (userId.isBlank() || userId == observedUserId) return
        observedUserId = userId
        appPreferences.bindUserForRecents(userId)
        attemptsJob?.cancel()
        attemptsJob = viewModelScope.launch {
            observeUserAttemptsUseCase(userId).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update {
                        it.copy(isLoadingAttempts = true)
                    }

                    is Resource.Success -> _uiState.update {
                        it.copy(
                            isLoadingAttempts = false,
                            attempts = resource.data,
                            attemptedQuizIds = resource.data.map { attempt -> attempt.quizId }.toSet()
                        )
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

    fun onAdminIdInputChanged(value: String) {
        _uiState.update { it.copy(adminIdInput = value.uppercase(), searchErrorMessage = null) }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun searchWithAdminId(adminId: String) {
        _uiState.update { it.copy(adminIdInput = adminId.trim().uppercase(), searchErrorMessage = null) }
        searchQuizzesByAdminId()
    }

    fun removeRecentAdminId(adminId: String) {
        appPreferences.removeRecentAdminId(adminId)
    }

    fun clearRecentAdminIds() {
        appPreferences.clearRecentAdminIds()
    }

    fun searchQuizzesByAdminId() {
        val normalized = _uiState.value.adminIdInput.trim().uppercase()
        if (normalized.isBlank()) {
            _uiState.update { it.copy(searchErrorMessage = "Please enter an Admin ID.") }
            return
        }

        appPreferences.addRecentAdminId(normalized)

        quizzesJob?.cancel()
        _uiState.update {
            it.copy(
                activeAdminId = normalized,
                adminIdInput = normalized,
                selectedCategory = "All",
                isLoadingQuizzes = true,
                searchErrorMessage = null,
                quizzes = emptyList()
            )
        }

        quizzesJob = viewModelScope.launch {
            observeQuizzesByAdminIdUseCase(normalized).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update {
                        it.copy(isLoadingQuizzes = true, searchErrorMessage = null)
                    }

                    is Resource.Success -> _uiState.update {
                        it.copy(
                            isLoadingQuizzes = false,
                            quizzes = resource.data,
                            searchErrorMessage = null
                        )
                    }

                    is Resource.Error -> _uiState.update {
                        it.copy(isLoadingQuizzes = false, searchErrorMessage = resource.message)
                    }
                }
            }
        }
    }

    fun clearAdminSearch() {
        quizzesJob?.cancel()
        _uiState.update {
            it.copy(
                adminIdInput = "",
                activeAdminId = null,
                quizzes = emptyList(),
                isLoadingQuizzes = false,
                searchErrorMessage = null
            )
        }
    }

    fun onQuizStartRequested(quiz: Quiz) {
        val state = _uiState.value
        if (quiz.id in state.attemptedQuizIds) {
            _uiState.update { it.copy(alreadyAttemptedQuizTitle = quiz.title) }
            return
        }

        val uid = observedUserId.orEmpty()
        if (uid.isBlank()) {
            openQuizCodeDialog(quiz)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingAttempt = true) }
            when (val result = checkQuizAttemptedUseCase(uid, quiz.id)) {
                is Resource.Success -> {
                    if (result.data) {
                        _uiState.update {
                            it.copy(
                                isCheckingAttempt = false,
                                attemptedQuizIds = it.attemptedQuizIds + quiz.id,
                                alreadyAttemptedQuizTitle = quiz.title
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isCheckingAttempt = false) }
                        openQuizCodeDialog(quiz)
                    }
                }

                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isCheckingAttempt = false, searchErrorMessage = result.message)
                    }
                }

                Resource.Loading -> Unit
            }
        }
    }

    private fun openQuizCodeDialog(quiz: Quiz) {
        _uiState.update {
            it.copy(
                quizPendingUnlock = quiz,
                quizCodeInput = "",
                quizCodeError = null
            )
        }
    }

    fun onQuizCodeInputChanged(value: String) {
        _uiState.update { it.copy(quizCodeInput = value.uppercase(), quizCodeError = null) }
    }

    fun onShiftSelected(shift: ExamShift) {
        _uiState.update { it.copy(selectedShift = shift) }
    }

    fun verifyAndStartQuiz() {
        val state = _uiState.value
        val quiz = state.quizPendingUnlock ?: return
        when (val result = verifyQuizCodeUseCase(quiz, state.quizCodeInput)) {
            is Resource.Success -> {
                _uiState.update {
                    it.copy(
                        quizPendingUnlock = null,
                        quizCodeInput = "",
                        quizCodeError = null,
                        unlockedQuizId = quiz.id,
                        unlockedShift = state.selectedShift
                    )
                }
            }

            is Resource.Error -> {
                _uiState.update { it.copy(quizCodeError = result.message) }
            }

            Resource.Loading -> Unit
        }
    }

    fun dismissQuizCodeDialog() {
        _uiState.update {
            it.copy(quizPendingUnlock = null, quizCodeInput = "", quizCodeError = null)
        }
    }

    fun dismissAlreadyAttemptedDialog() {
        _uiState.update { it.copy(alreadyAttemptedQuizTitle = null) }
    }

    fun consumeUnlockedQuiz() {
        _uiState.update { it.copy(unlockedQuizId = null) }
    }
}
