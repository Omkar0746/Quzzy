package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.repository.QuizRepository
import javax.inject.Inject

class GetQuizByIdUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(quizId: String): Resource<Quiz> {
        if (quizId.isBlank()) {
            return Resource.Error("Invalid quiz ID.")
        }
        return quizRepository.getQuizById(quizId)
    }
}
