package com.practice.quzzy.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class QuestionDto(
    @DocumentId
    val id: String = "",
    val quizId: String = "",
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val orderIndex: Int = 0,
    val imageBase64: String? = null
)
