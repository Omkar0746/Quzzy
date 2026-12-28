package com.practice.quzzy.data.remote.dto

data class QuestionResponseDto(
    val questionId: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val questionImageBase64: String? = null
)
