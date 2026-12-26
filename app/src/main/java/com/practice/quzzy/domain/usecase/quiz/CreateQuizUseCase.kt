package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.repository.QuizRepository
import javax.inject.Inject

class CreateQuizUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(quiz: Quiz): Resource<String> {
        if (quiz.title.isBlank()) {
            return Resource.Error("Quiz title cannot be empty.")
        }
        if (quiz.durationMinutes <= 0) {
            return Resource.Error("Duration must be greater than zero.")
        }
        return quizRepository.createQuiz(quiz)
    }
}
