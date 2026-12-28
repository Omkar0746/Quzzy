package com.practice.quzzy.data.mapper

import com.practice.quzzy.data.remote.dto.QuestionDto
import com.practice.quzzy.domain.model.Question

fun QuestionDto.toDomain(): Question = Question(
    id = id,
    quizId = quizId,
    text = text,
    options = options,
    correctOptionIndex = correctOptionIndex,
    orderIndex = orderIndex,
    imageBase64 = imageBase64
)

fun Question.toDto(): QuestionDto = QuestionDto(
    id = id,
    quizId = quizId,
    text = text,
    options = options,
    correctOptionIndex = correctOptionIndex,
    orderIndex = orderIndex,
    imageBase64 = imageBase64
)
