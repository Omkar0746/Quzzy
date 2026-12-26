package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.repository.QuizRepository
import javax.inject.Inject

class DeleteQuestionUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(quizId: String, questionId: String): Resource<Unit> {
        if (quizId.isBlank() || questionId.isBlank()) {
            return Resource.Error("Invalid question reference.")
        }
        return quizRepository.deleteQuestion(quizId, questionId)
    }
}
