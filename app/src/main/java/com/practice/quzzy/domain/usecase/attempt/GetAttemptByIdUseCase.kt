package com.practice.quzzy.domain.usecase.attempt

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.repository.AttemptRepository
import javax.inject.Inject

class GetAttemptByIdUseCase @Inject constructor(
    private val attemptRepository: AttemptRepository
) {
    suspend operator fun invoke(attemptId: String): Resource<QuizAttempt> {
        if (attemptId.isBlank()) {
            return Resource.Error("Invalid attempt ID.")
        }
        return attemptRepository.getAttemptById(attemptId)
    }
}
