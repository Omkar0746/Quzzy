package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.repository.QuizRepository
import javax.inject.Inject

class FindQuizByCodeUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(quizCode: String): Resource<Quiz?> {
        val normalized = quizCode.trim().uppercase()
        if (normalized.isBlank()) {
            return Resource.Error("Please enter a Quiz ID (e.g. QZ-XXXXXX).")
        }
        return quizRepository.findQuizByCode(normalized)
    }
}
