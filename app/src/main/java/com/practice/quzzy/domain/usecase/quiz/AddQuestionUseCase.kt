package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.repository.QuizRepository
import javax.inject.Inject

class AddQuestionUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(quizId: String, question: Question): Resource<String> {
        if (quizId.isBlank()) {
            return Resource.Error("Invalid quiz ID.")
        }
        if (question.text.isBlank()) {
            return Resource.Error("Question text cannot be empty.")
        }
        val validOptions = question.options.map { it.trim() }
        if (validOptions.size < 2 || validOptions.any { it.isBlank() }) {
            return Resource.Error("Please fill in all answer options.")
        }
        if (question.correctOptionIndex !in validOptions.indices) {
            return Resource.Error("Please select the correct answer option.")
        }
        return quizRepository.addQuestion(
            quizId = quizId,
            question = question.copy(
                text = question.text.trim(),
                options = validOptions
            )
        )
    }
}
