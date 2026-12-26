package com.practice.quzzy.domain.usecase.attempt

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.repository.AttemptRepository
import javax.inject.Inject

class SubmitQuizAttemptUseCase @Inject constructor(
    private val attemptRepository: AttemptRepository
) {
    suspend operator fun invoke(attempt: QuizAttempt): Resource<String> {
        if (attempt.totalQuestions <= 0) {
            return Resource.Error("Quiz must contain at least one question.")
        }
        return attemptRepository.submitAttempt(attempt)
    }
}
