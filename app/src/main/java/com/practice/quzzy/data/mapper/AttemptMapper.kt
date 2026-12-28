package com.practice.quzzy.data.mapper

import com.practice.quzzy.data.remote.dto.QuestionResponseDto
import com.practice.quzzy.data.remote.dto.QuizAttemptDto
import com.practice.quzzy.domain.model.QuestionResponse
import com.practice.quzzy.domain.model.QuizAttempt

fun QuestionResponseDto.toDomain(): QuestionResponse = QuestionResponse(
    questionId = questionId,
    questionText = questionText,
    options = options,
    correctOptionIndex = correctOptionIndex,
    selectedOptionIndex = selectedOptionIndex,
    questionImageBase64 = questionImageBase64
)

fun QuestionResponse.toDto(): QuestionResponseDto = QuestionResponseDto(
    questionId = questionId,
    questionText = questionText,
    options = options,
    correctOptionIndex = correctOptionIndex,
    selectedOptionIndex = selectedOptionIndex,
    questionImageBase64 = questionImageBase64
)

fun QuizAttemptDto.toDomain(): QuizAttempt = QuizAttempt(
    id = id,
    quizId = quizId,
    quizTitle = quizTitle,
    adminId = adminId,
    userId = userId,
    userName = userName,
    shift = shift,
    score = score,
    totalQuestions = totalQuestions,
    submittedAt = submittedAt,
    responses = responses.map { it.toDomain() }
)

fun QuizAttempt.toDto(): QuizAttemptDto = QuizAttemptDto(
    id = id,
    quizId = quizId,
    quizTitle = quizTitle,
    adminId = adminId,
    userId = userId,
    userName = userName,
    shift = shift,
    score = score,
    totalQuestions = totalQuestions,
    submittedAt = submittedAt,
    responses = responses.map { it.toDto() }
)
