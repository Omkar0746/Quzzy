package com.practice.quzzy.domain.usecase.attempt

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.ExamShift
import com.practice.quzzy.domain.repository.AttemptRepository
import javax.inject.Inject

class UpdateAttemptShiftUseCase @Inject constructor(
    private val attemptRepository: AttemptRepository
) {
    suspend operator fun invoke(attemptId: String, shift: ExamShift): Resource<Unit> {
        if (attemptId.isBlank()) {
            return Resource.Error("Invalid attempt ID.")
        }
        return attemptRepository.updateAttemptShift(attemptId, shift.name)
    }
}
