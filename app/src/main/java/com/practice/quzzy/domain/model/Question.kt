package com.practice.quzzy.domain.model

data class Question(
    val id: String = "",
    val quizId: String,
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val orderIndex: Int = 0,
    val imageBase64: String? = null
)
