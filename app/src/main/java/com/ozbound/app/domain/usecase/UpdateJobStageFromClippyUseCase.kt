package com.ozbound.app.domain.usecase

import com.ozbound.app.domain.model.JobStage
import com.ozbound.app.domain.repository.JobRepository
import javax.inject.Inject

class UpdateJobStageFromClippyUseCase @Inject constructor(
    private val jobRepository: JobRepository
) {
    suspend operator fun invoke(company: String, statement: String) {
        if (company.isBlank()) return
        if (statement.contains("interview", ignoreCase = true)) {
            jobRepository.updateStage(company = company, newStage = JobStage.INTERVIEWING)
        }
    }
}
