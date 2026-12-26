package com.practice.quzzy.domain.usecase.attempt

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.repository.AttemptRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveUserAttemptsUseCase @Inject constructor(
    private val attemptRepository: AttemptRepository
) {
    operator fun invoke(userId: String): Flow<Resource<List<QuizAttempt>>> =
        attemptRepository.observeUserAttempts(userId)
}
