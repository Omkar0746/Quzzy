package com.practice.quzzy.domain.repository

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuizAttempt
import kotlinx.coroutines.flow.Flow

interface AttemptRepository {
    suspend fun submitAttempt(attempt: QuizAttempt): Resource<String>

    suspend fun updateAttemptShift(attemptId: String, shift: String): Resource<Unit>

    suspend fun getAttemptById(attemptId: String): Resource<QuizAttempt>

    suspend fun hasUserAttemptedQuiz(userId: String, quizId: String): Resource<Boolean>

    fun observeUserAttempts(userId: String): Flow<Resource<List<QuizAttempt>>>

    fun observeAttemptsByAdminId(adminId: String): Flow<Resource<List<QuizAttempt>>>

    fun observeAllAttempts(): Flow<Resource<List<QuizAttempt>>>
}
