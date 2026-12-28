package com.practice.quzzy.domain.model

/**
 * Snapshot of a question and the answer chosen by a user during a quiz attempt.
 * Stored with the attempt so review remains accurate even if the quiz is edited later.
 */
data class QuestionResponse(
    val questionId: String,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val selectedOptionIndex: Int? = null,
    val questionImageBase64: String? = null
) {
    val isSkipped: Boolean get() = selectedOptionIndex == null
    val isCorrect: Boolean get() = selectedOptionIndex == correctOptionIndex
}
