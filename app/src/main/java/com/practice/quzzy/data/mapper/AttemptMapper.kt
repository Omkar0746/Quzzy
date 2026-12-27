package com.practice.quzzy.data.mapper

import com.practice.quzzy.data.remote.dto.QuizAttemptDto
import com.practice.quzzy.domain.model.QuizAttempt

fun QuizAttemptDto.toDomain(): QuizAttempt = QuizAttempt(
    id = id,
    quizId = quizId,
    quizTitle = quizTitle,
    adminId = adminId,
    userId = userId,
    userName = userName,
    score = score,
    totalQuestions = totalQuestions,
    submittedAt = submittedAt
)

fun QuizAttempt.toDto(): QuizAttemptDto = QuizAttemptDto(
    id = id,
    quizId = quizId,
    quizTitle = quizTitle,
    adminId = adminId,
    userId = userId,
    userName = userName,
    score = score,
    totalQuestions = totalQuestions,
    submittedAt = submittedAt
)
