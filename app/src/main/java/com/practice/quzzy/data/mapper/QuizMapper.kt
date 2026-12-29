package com.practice.quzzy.data.mapper

import com.practice.quzzy.data.remote.dto.QuizDto
import com.practice.quzzy.domain.model.Quiz

fun QuizDto.toDomain(): Quiz = Quiz(
    id = id,
    quizCode = quizCode,
    title = title,
    description = description,
    category = category,
    durationMinutes = durationMinutes,
    passingScorePercent = passingScorePercent,
    shuffleQuestions = shuffleQuestions,
    showAnswersAfterSubmit = showAnswersAfterSubmit,
    proctoringEnabled = proctoringEnabled,
    createdBy = createdBy,
    adminId = adminId,
    questionCount = questionCount,
    isPublished = isPublished,
    createdAt = createdAt
)

fun Quiz.toDto(): QuizDto = QuizDto(
    id = id,
    quizCode = quizCode,
    title = title,
    description = description,
    category = category,
    durationMinutes = durationMinutes,
    passingScorePercent = passingScorePercent,
    shuffleQuestions = shuffleQuestions,
    showAnswersAfterSubmit = showAnswersAfterSubmit,
    proctoringEnabled = proctoringEnabled,
    createdBy = createdBy,
    adminId = adminId,
    questionCount = questionCount,
    isPublished = isPublished,
    createdAt = createdAt
)
