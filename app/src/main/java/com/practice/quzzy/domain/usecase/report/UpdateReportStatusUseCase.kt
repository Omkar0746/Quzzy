package com.practice.quzzy.domain.usecase.report

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.ReportStatus
import com.practice.quzzy.domain.repository.ReportRepository
import javax.inject.Inject

class UpdateReportStatusUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(reportId: String, status: ReportStatus): Resource<Unit> {
        if (reportId.isBlank()) {
            return Resource.Error("Invalid report ID.")
        }
        return reportRepository.updateReportStatus(reportId, status)
    }
}
