package com.practice.quzzy.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class QuestionReportDto(
    @DocumentId
    val id: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val adminId: String = "",
    val questionId: String = "",
    val questionText: String = "",
    val userId: String = "",
    val userName: String = "",
    val reason: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val createdAt: Long = 0L
)
