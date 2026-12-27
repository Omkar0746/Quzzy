package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.repository.QuizRepository
import javax.inject.Inject

class EnsureQuizCodeUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(quizId: String): Resource<String> {
        if (quizId.isBlank()) {
            return Resource.Error("Invalid quiz ID.")
        }
        return quizRepository.ensureQuizCode(quizId)
    }
}
