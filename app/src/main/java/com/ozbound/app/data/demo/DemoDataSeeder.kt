package com.ozbound.app.data.demo

import com.ozbound.app.data.local.room.InterviewPrepDao
import com.ozbound.app.data.local.room.InterviewPrepEntity
import com.ozbound.app.data.local.room.JobDao
import com.ozbound.app.data.local.room.JobEntity
import com.ozbound.app.data.local.room.ReferralDao
import com.ozbound.app.data.local.room.ReferralEntity
import com.ozbound.app.domain.model.JobStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoDataSeeder @Inject constructor(
    private val jobDao: JobDao,
    private val referralDao: ReferralDao,
    private val interviewPrepDao: InterviewPrepDao
) {
    suspend fun seed() = withContext(Dispatchers.IO) {
        jobDao.deleteAll()
        referralDao.deleteAll()
        interviewPrepDao.deleteAll()

        val companies = listOf(
            "Canva", "Atlassian", "Westpac", "Seek", "Qantas",
            "Telstra", "Commonwealth", "Woolworths", "REA", "Jora",
            "Optus", "ANZ", "Macquarie", "Xero", "Domain"
        )
        companies.forEachIndexed { index, company ->
            val stage = when {
                index % 5 == 0 -> JobStage.INTERVIEWING
                index % 3 == 0 -> JobStage.APPLIED
                else -> JobStage.INTERESTED
            }
            jobDao.upsert(
                JobEntity(
                    company = company,
                    role = "Product Manager",
                    url = "https://$company.com/careers",
                    stage = stage.name,
                    dirty = false
                )
            )
        }

        // 6/15 companies covered by referrals = 40%
        val coveredCompanies = companies.take(6)
        coveredCompanies.forEachIndexed { idx, company ->
            referralDao.insert(
                ReferralEntity(
                    name = "Contact ${idx + 1}",
                    company = company,
                    position = "Senior PM",
                    dirty = false
                )
            )
        }

        val tags = listOf("Teamwork", "Conflict", "Teamwork", "Conflict", "Teamwork")
        repeat(5) { idx ->
            interviewPrepDao.insert(
                InterviewPrepEntity(
                    company = coveredCompanies[idx % coveredCompanies.size],
                    situation = "Cross-functional delivery challenge ${idx + 1}",
                    task = "Align stakeholders and recover timeline",
                    action = "Facilitated workshops and clarified ownership",
                    result = "Released on schedule with improved CSAT",
                    tags = tags[idx],
                    dirty = false
                )
            )
        }
    }
}
