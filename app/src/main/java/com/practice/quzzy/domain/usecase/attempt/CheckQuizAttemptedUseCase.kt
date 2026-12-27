package com.practice.quzzy.domain.usecase.attempt

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.repository.AttemptRepository
import javax.inject.Inject

class CheckQuizAttemptedUseCase @Inject constructor(
    private val attemptRepository: AttemptRepository
) {
    suspend operator fun invoke(userId: String, quizId: String): Resource<Boolean> {
        if (userId.isBlank() || quizId.isBlank()) {
            return Resource.Success(false)
        }
        return attemptRepository.hasUserAttemptedQuiz(userId, quizId)
    }
}
