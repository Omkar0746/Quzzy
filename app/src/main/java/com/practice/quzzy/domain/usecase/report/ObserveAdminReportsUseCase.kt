package com.practice.quzzy.domain.usecase.report

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAdminReportsUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    operator fun invoke(adminId: String): Flow<Resource<List<QuestionReport>>> =
        reportRepository.observeReportsByAdminId(adminId.trim().uppercase())
}
