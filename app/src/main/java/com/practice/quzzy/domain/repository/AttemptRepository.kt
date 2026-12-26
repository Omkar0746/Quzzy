package com.practice.quzzy.domain.repository

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuizAttempt
import kotlinx.coroutines.flow.Flow

interface AttemptRepository {
    suspend fun submitAttempt(attempt: QuizAttempt): Resource<String>

    fun observeUserAttempts(userId: String): Flow<Resource<List<QuizAttempt>>>

    fun observeAllAttempts(): Flow<Resource<List<QuizAttempt>>>
}
