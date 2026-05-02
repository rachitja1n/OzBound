package com.ozbound.app.ui.viewmodel

import com.ozbound.app.data.local.room.ReferralEntity
import com.ozbound.app.domain.model.Job
import com.ozbound.app.domain.model.JobStage
import org.junit.Assert.assertEquals
import org.junit.Test

class AnalyticsCalculatorTest {

    @Test
    fun calculate_returnsExpectedFunnelMetrics() {
        val jobs = listOf(
            Job(1, "Canva", "PM", "", JobStage.APPLIED),
            Job(2, "Atlassian", "PM", "", JobStage.INTERVIEWING),
            Job(3, "Westpac", "PM", "", JobStage.OUTCOME),
            Job(4, "Qantas", "PM", "", JobStage.INTERESTED),
            Job(5, "Telstra", "PM", "", JobStage.APPLIED)
        )
        val referrals = listOf(
            ReferralEntity(name = "R1", company = "Canva", position = "PM"),
            ReferralEntity(name = "R2", company = "Atlassian", position = "PM")
        )

        val result = AnalyticsCalculator.calculate(jobs, referrals)

        assertEquals(5, result.totalApplications)
        assertEquals(40.0, result.interviewConversionRate, 0.01)
        assertEquals(40.0, result.referralCoverageRate, 0.01)
    }

    @Test
    fun calculate_handlesZeroJobs() {
        val result = AnalyticsCalculator.calculate(emptyList(), emptyList())

        assertEquals(0, result.totalApplications)
        assertEquals(0.0, result.interviewConversionRate, 0.01)
        assertEquals(0.0, result.referralCoverageRate, 0.01)
    }
}
