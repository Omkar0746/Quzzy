package com.practice.quzzy.domain.repository

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.model.Quiz
import kotlinx.coroutines.flow.Flow

interface QuizRepository {
    fun observeQuizzes(publishedOnly: Boolean): Flow<Resource<List<Quiz>>>

    fun observeQuizzesByAdminId(
        adminId: String,
        publishedOnly: Boolean = true
    ): Flow<Resource<List<Quiz>>>

    fun observeQuizzesByCreator(creatorUid: String): Flow<Resource<List<Quiz>>>

    suspend fun getQuizById(quizId: String): Resource<Quiz>

    suspend fun findQuizByCode(quizCode: String): Resource<Quiz?>

    suspend fun createQuiz(quiz: Quiz): Resource<String>

    suspend fun updateQuiz(quiz: Quiz): Resource<Unit>

    suspend fun ensureQuizCode(quizId: String): Resource<String>

    suspend fun deleteQuiz(quizId: String): Resource<Unit>

    fun observeQuestions(quizId: String): Flow<Resource<List<Question>>>

    suspend fun addQuestion(quizId: String, question: Question): Resource<String>

    suspend fun updateQuestion(quizId: String, question: Question): Resource<Unit>

    suspend fun deleteQuestion(quizId: String, questionId: String): Resource<Unit>
}
