package com.practice.quzzy.domain.model

enum class ReportStatus(val value: String) {
    OPEN("OPEN"),
    RESOLVED("RESOLVED");

    companion object {
        fun fromValue(value: String?): ReportStatus =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: OPEN
    }
}

data class QuestionReport(
    val id: String = "",
    val quizId: String,
    val quizTitle: String,
    val adminId: String,
    val questionId: String,
    val questionText: String,
    val userId: String,
    val userName: String,
    val reason: String,
    val message: String,
    val status: ReportStatus = ReportStatus.OPEN,
    val createdAt: Long = 0L
)
