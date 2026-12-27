package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class ObserveQuizzesByAdminIdUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    operator fun invoke(adminId: String): Flow<Resource<List<Quiz>>> {
        val normalized = adminId.trim().uppercase()
        if (normalized.isBlank()) {
            return flowOf(Resource.Error("Please enter an Admin ID."))
        }
        return quizRepository.observeQuizzesByAdminId(
            adminId = normalized,
            publishedOnly = true
        )
    }
}
