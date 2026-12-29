package com.practice.quzzy.domain.model

data class Quiz(
    val id: String = "",
    val quizCode: String = "",
    val title: String,
    val description: String,
    val category: String,
    val durationMinutes: Int,
    val passingScorePercent: Int = 50,
    val shuffleQuestions: Boolean = false,
    val showAnswersAfterSubmit: Boolean = true,
    val proctoringEnabled: Boolean = true,
    val createdBy: String,
    val adminId: String = "",
    val questionCount: Int = 0,
    val isPublished: Boolean = false,
    val createdAt: Long = 0L
)
