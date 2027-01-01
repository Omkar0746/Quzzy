package com.practice.quzzy.presentation.user.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.AppPreferences
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.core.common.computePercentage
import com.practice.quzzy.domain.model.ExamShift
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.usecase.attempt.CheckQuizAttemptedUseCase
import com.practice.quzzy.domain.usecase.attempt.ObserveUserAttemptsUseCase
import com.practice.quzzy.domain.usecase.quiz.FindQuizByCodeUseCase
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
import kotlin.math.roundToInt

enum class UserTab { QUIZZES, HISTORY, PROFILE }

enum class HomeSearchMode { ADMIN_ID, QUIZ_ID }

enum class QuizStatusFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Done")
}

data class LearnerBadge(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlocked: Boolean,
    val progressLabel: String
)

data class UserHomeUiState(
    val selectedTab: UserTab = UserTab.QUIZZES,
    val searchMode: HomeSearchMode = HomeSearchMode.ADMIN_ID,
    val adminIdInput: String = "",
    val directQuizIdInput: String = "",
    val activeAdminId: String? = null,
    val recentAdminIds: List<String> = emptyList(),
    val pinnedAdminIds: Set<String> = emptySet(),
    val selectedCategory: String = "All",
    val statusFilter: QuizStatusFilter = QuizStatusFilter.ALL,
    val quizzes: List<Quiz> = emptyList(),
    val attempts: List<QuizAttempt> = emptyList(),
    val attemptedQuizIds: Set<String> = emptySet(),
    val isLoadingQuizzes: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingAttempts: Boolean = false,
    val isFindingByQuizCode: Boolean = false,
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
    val orderedSavedAdminIds: List<String>
        get() {
            val pinned = recentAdminIds.filter { it in pinnedAdminIds }
            val others = recentAdminIds.filterNot { it in pinnedAdminIds }
            return pinned + others
        }

    val availableCategories: List<String>
        get() {
            val cats = quizzes.map { it.category.trim() }.filter { it.isNotBlank() }.distinct().sorted()
            return if (cats.size > 1) listOf("All") + cats else emptyList()
        }

    val filteredQuizzes: List<Quiz>
        get() = quizzes.filter { quiz ->
            val categoryMatch = selectedCategory == "All" ||
                quiz.category.equals(selectedCategory, ignoreCase = true)
            val isAttempted = quiz.id in attemptedQuizIds
            val statusMatch = when (statusFilter) {
                QuizStatusFilter.ALL -> true
                QuizStatusFilter.PENDING -> !isAttempted
                QuizStatusFilter.COMPLETED -> isAttempted
            }
            categoryMatch && statusMatch
        }

    private val scoredPercentages: List<Int>
        get() = attempts
            .filter { it.totalQuestions > 0 }
            .map { computePercentage(it.score, it.totalQuestions) }

    val averagePercent: Int
        get() = if (scoredPercentages.isEmpty()) 0 else scoredPercentages.average().roundToInt()

    val bestPercent: Int
        get() = scoredPercentages.maxOrNull() ?: 0

    val passedCount: Int
        get() = scoredPercentages.count { it >= 50 }

    val passRatePercent: Int
        get() = if (scoredPercentages.isEmpty()) 0 else (passedCount * 100f / scoredPercentages.size).roundToInt()

    val currentPassStreak: Int
        get() {
            var streak = 0
            val newestFirst = attempts.sortedByDescending { it.submittedAt }
            for (attempt in newestFirst) {
                if (attempt.totalQuestions <= 0) continue
                if (computePercentage(attempt.score, attempt.totalQuestions) >= 50) streak++ else break
            }
            return streak
        }

    /** Oldest -> newest completed attempts (up to last 5) for the interactive trend chart. */
    val recentTrendAttempts: List<QuizAttempt>
        get() = attempts
            .filter { it.totalQuestions > 0 }
            .sortedByDescending { it.submittedAt }
            .take(5)
            .reversed()

    /** Oldest -> newest percentages for up to the last 5 completed quizzes. */
    val recentScoreTrend: List<Int>
        get() = recentTrendAttempts.map { computePercentage(it.score, it.totalQuestions) }

    val recentAttempts: List<QuizAttempt>
        get() = attempts.sortedByDescending { it.submittedAt }.take(3)

    val badges: List<LearnerBadge>
        get() {
            val total = attempts.size
            val best = bestPercent
            val perfectCount = scoredPercentages.count { it == 100 }
            val highCount = scoredPercentages.count { it >= 80 }
            val streak = currentPassStreak
            return listOf(
                LearnerBadge(
                    id = "first",
                    title = "First Quiz",
                    subtitle = "Complete 1 quiz",
                    unlocked = total >= 1,
                    progressLabel = "${total.coerceAtMost(1)}/1"
                ),
                LearnerBadge(
                    id = "high",
                    title = "High Score",
                    subtitle = "Score 80% or higher",
                    unlocked = highCount >= 1,
                    progressLabel = if (highCount >= 1) "Done" else "$best/80%"
                ),
                LearnerBadge(
                    id = "perfect",
                    title = "Perfect",
                    subtitle = "Score 100%",
                    unlocked = perfectCount >= 1,
                    progressLabel = if (perfectCount >= 1) "×$perfectCount" else "$best/100%"
                ),
                LearnerBadge(
                    id = "streak",
                    title = "Consistent",
                    subtitle = "Pass 2 in a row",
                    unlocked = streak >= 2,
                    progressLabel = "${streak.coerceAtMost(2)}/2"
                ),
                LearnerBadge(
                    id = "club5",
                    title = "5 Completed",
                    subtitle = "Finish 5 quizzes",
                    unlocked = total >= 5,
                    progressLabel = "${total.coerceAtMost(5)}/5"
                )
            )
        }
}

@HiltViewModel
class UserHomeViewModel @Inject constructor(
    private val observeQuizzesByAdminIdUseCase: ObserveQuizzesByAdminIdUseCase,
    private val observeUserAttemptsUseCase: ObserveUserAttemptsUseCase,
    private val checkQuizAttemptedUseCase: CheckQuizAttemptedUseCase,
    private val verifyQuizCodeUseCase: VerifyQuizCodeUseCase,
    private val findQuizByCodeUseCase: FindQuizByCodeUseCase,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        UserHomeUiState(
            recentAdminIds = appPreferences.recentAdminIds.value,
            pinnedAdminIds = appPreferences.pinnedAdminIds.value
        )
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
        viewModelScope.launch {
            appPreferences.pinnedAdminIds.collect { pinned ->
                _uiState.update { it.copy(pinnedAdminIds = pinned) }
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

    fun onSearchModeSelected(mode: HomeSearchMode) {
        _uiState.update { it.copy(searchMode = mode, searchErrorMessage = null) }
    }

    fun onAdminIdInputChanged(value: String) {
        _uiState.update { it.copy(adminIdInput = value.uppercase(), searchErrorMessage = null) }
    }

    fun onDirectQuizIdInputChanged(value: String) {
        _uiState.update { it.copy(directQuizIdInput = value.uppercase(), searchErrorMessage = null) }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onStatusFilterSelected(filter: QuizStatusFilter) {
        _uiState.update { it.copy(statusFilter = filter) }
    }

    fun searchWithAdminId(adminId: String) {
        _uiState.update {
            it.copy(
                searchMode = HomeSearchMode.ADMIN_ID,
                adminIdInput = adminId.trim().uppercase(),
                searchErrorMessage = null
            )
        }
        searchQuizzesByAdminId()
    }

    fun togglePinAdminId(adminId: String) {
        appPreferences.togglePinnedAdminId(adminId)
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
        startObservingAdminQuizzes(normalized, isRefresh = false)
    }

    fun refreshActiveAdminQuizzes() {
        val activeAdminId = _uiState.value.activeAdminId ?: return
        startObservingAdminQuizzes(activeAdminId, isRefresh = true)
    }

    private fun startObservingAdminQuizzes(adminId: String, isRefresh: Boolean) {
        quizzesJob?.cancel()
        _uiState.update {
            it.copy(
                activeAdminId = adminId,
                adminIdInput = adminId,
                selectedCategory = if (isRefresh) it.selectedCategory else "All",
                statusFilter = if (isRefresh) it.statusFilter else QuizStatusFilter.ALL,
                isLoadingQuizzes = !isRefresh,
                isRefreshing = isRefresh,
                searchErrorMessage = null,
                quizzes = if (isRefresh) it.quizzes else emptyList()
            )
        }

        quizzesJob = viewModelScope.launch {
            observeQuizzesByAdminIdUseCase(adminId).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update {
                        it.copy(
                            isLoadingQuizzes = !isRefresh && it.quizzes.isEmpty(),
                            isRefreshing = isRefresh,
                            searchErrorMessage = null
                        )
                    }

                    is Resource.Success -> _uiState.update {
                        it.copy(
                            isLoadingQuizzes = false,
                            isRefreshing = false,
                            quizzes = resource.data,
                            searchErrorMessage = null
                        )
                    }

                    is Resource.Error -> _uiState.update {
                        it.copy(
                            isLoadingQuizzes = false,
                            isRefreshing = false,
                            searchErrorMessage = resource.message
                        )
                    }
                }
            }
        }
    }

    fun joinByDirectQuizCode() {
        val normalized = _uiState.value.directQuizIdInput.trim().uppercase()
        if (normalized.isBlank()) {
            _uiState.update { it.copy(searchErrorMessage = "Please enter a Quiz ID (e.g. QZ-XXXXXX).") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isFindingByQuizCode = true, searchErrorMessage = null) }
            when (val result = findQuizByCodeUseCase(normalized)) {
                is Resource.Success -> {
                    val quiz = result.data
                    if (quiz == null) {
                        _uiState.update {
                            it.copy(
                                isFindingByQuizCode = false,
                                searchErrorMessage = "No published quiz found for ID $normalized."
                            )
                        }
                        return@launch
                    }

                    if (quiz.questionCount <= 0) {
                        _uiState.update {
                            it.copy(
                                isFindingByQuizCode = false,
                                searchErrorMessage = "This quiz has no questions yet. Check back soon."
                            )
                        }
                        return@launch
                    }

                    if (quiz.adminId.isNotBlank()) {
                        appPreferences.addRecentAdminId(quiz.adminId)
                    }

                    val uid = observedUserId.orEmpty()
                    val alreadyDone = if (quiz.id in _uiState.value.attemptedQuizIds) {
                        true
                    } else if (uid.isNotBlank()) {
                        when (val attemptCheck = checkQuizAttemptedUseCase(uid, quiz.id)) {
                            is Resource.Success -> attemptCheck.data
                            else -> false
                        }
                    } else {
                        false
                    }

                    if (alreadyDone) {
                        _uiState.update {
                            it.copy(
                                isFindingByQuizCode = false,
                                attemptedQuizIds = it.attemptedQuizIds + quiz.id,
                                alreadyAttemptedQuizTitle = quiz.title
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isFindingByQuizCode = false,
                                quizPendingUnlock = quiz,
                                quizCodeInput = normalized,
                                quizCodeError = null
                            )
                        }
                    }
                }

                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isFindingByQuizCode = false,
                            searchErrorMessage = result.message
                        )
                    }
                }

                Resource.Loading -> Unit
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
                selectedCategory = "All",
                statusFilter = QuizStatusFilter.ALL,
                isLoadingQuizzes = false,
                isRefreshing = false,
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
                        directQuizIdInput = "",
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
