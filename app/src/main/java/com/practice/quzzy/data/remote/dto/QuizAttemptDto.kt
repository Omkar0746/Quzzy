package com.practice.quzzy.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class QuizAttemptDto(
    @DocumentId
    val id: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val adminId: String = "",
    val userId: String = "",
    val userName: String = "",
    val shift: String = "UNASSIGNED",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val submittedAt: Long = 0L,
    val responses: List<QuestionResponseDto> = emptyList()
)
