package com.practice.quzzy.data.mapper

import com.practice.quzzy.data.remote.dto.QuestionReportDto
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.model.ReportStatus

fun QuestionReportDto.toDomain(): QuestionReport = QuestionReport(
    id = id,
    quizId = quizId,
    quizTitle = quizTitle,
    adminId = adminId,
    questionId = questionId,
    questionText = questionText,
    userId = userId,
    userName = userName,
    reason = reason,
    message = message,
    status = ReportStatus.fromValue(status),
    createdAt = createdAt
)

fun QuestionReport.toDto(): QuestionReportDto = QuestionReportDto(
    id = id,
    quizId = quizId,
    quizTitle = quizTitle,
    adminId = adminId,
    questionId = questionId,
    questionText = questionText,
    userId = userId,
    userName = userName,
    reason = reason,
    message = message,
    status = status.value,
    createdAt = createdAt
)
