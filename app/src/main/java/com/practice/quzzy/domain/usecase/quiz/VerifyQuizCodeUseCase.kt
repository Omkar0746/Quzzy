package com.practice.quzzy.domain.usecase.quiz

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.Quiz
import javax.inject.Inject

class VerifyQuizCodeUseCase @Inject constructor() {
    operator fun invoke(quiz: Quiz, enteredCode: String): Resource<Unit> {
        val normalizedEntered = enteredCode.trim().uppercase()
        val normalizedExpected = quiz.quizCode.trim().uppercase()

        if (normalizedEntered.isBlank()) {
            return Resource.Error("Please enter the Quiz ID provided by your admin.")
        }
        if (normalizedExpected.isBlank()) {
            return Resource.Error("This quiz does not have a Quiz ID assigned yet. Contact your admin.")
        }
        if (normalizedEntered != normalizedExpected) {
            return Resource.Error("Invalid Quiz ID. Please check with your admin and try again.")
        }
        return Resource.Success(Unit)
    }
}
