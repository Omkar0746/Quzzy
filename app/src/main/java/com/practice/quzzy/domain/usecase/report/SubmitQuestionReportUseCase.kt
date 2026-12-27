package com.practice.quzzy.domain.usecase.report

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.repository.ReportRepository
import javax.inject.Inject

class SubmitQuestionReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(report: QuestionReport): Resource<String> {
        if (report.reason.isBlank()) {
            return Resource.Error("Please select a reason for your report.")
        }
        if (report.adminId.isBlank()) {
            return Resource.Error("Could not route report because Admin ID is missing.")
        }
        if (report.message.isBlank() && report.reason.equals("Other", ignoreCase = true)) {
            return Resource.Error("Please describe your query.")
        }
        return reportRepository.submitReport(report.copy(message = report.message.trim()))
    }
}
