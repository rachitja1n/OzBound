package com.ozbound.app.ui.viewmodel

import com.ozbound.app.data.local.room.ReferralEntity
import com.ozbound.app.domain.model.Job
import com.ozbound.app.domain.model.JobStage

object AnalyticsCalculator {
    fun calculate(jobs: List<Job>, referrals: List<ReferralEntity>): FunnelInsight {
        val total = jobs.size
        val interviewed = jobs.count { it.stage == JobStage.INTERVIEWING || it.stage == JobStage.OUTCOME }
        val interviewConversion = if (total == 0) 0.0 else (interviewed.toDouble() / total.toDouble()) * 100.0
        val referralCoverageCount = jobs.count { job ->
            referrals.any { it.company.equals(job.company, ignoreCase = true) }
        }
        val referralCoverage = if (total == 0) 0.0 else (referralCoverageCount.toDouble() / total.toDouble()) * 100.0
        return FunnelInsight(total, interviewConversion, referralCoverage)
    }
}
