package com.practice.quzzy.domain.model

data class QuizAttempt(
    val id: String = "",
    val quizId: String,
    val quizTitle: String,
    val adminId: String = "",
    val userId: String,
    val userName: String,
    val shift: String = ExamShift.UNASSIGNED.name,
    val score: Int,
    val totalQuestions: Int,
    val submittedAt: Long = 0L,
    val responses: List<QuestionResponse> = emptyList()
)
