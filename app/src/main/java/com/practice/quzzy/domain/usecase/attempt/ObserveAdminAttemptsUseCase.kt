package com.practice.quzzy.domain.usecase.attempt

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.repository.AttemptRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAdminAttemptsUseCase @Inject constructor(
    private val attemptRepository: AttemptRepository
) {
    operator fun invoke(adminId: String): Flow<Resource<List<QuizAttempt>>> =
        attemptRepository.observeAttemptsByAdminId(adminId.trim().uppercase())
}
