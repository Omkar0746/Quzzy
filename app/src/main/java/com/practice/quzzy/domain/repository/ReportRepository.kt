package com.practice.quzzy.domain.repository

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.model.ReportStatus
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    suspend fun submitReport(report: QuestionReport): Resource<String>

    fun observeReportsByAdminId(adminId: String): Flow<Resource<List<QuestionReport>>>

    suspend fun updateReportStatus(reportId: String, status: ReportStatus): Resource<Unit>
}
