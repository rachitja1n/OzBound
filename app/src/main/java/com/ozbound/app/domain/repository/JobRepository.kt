package com.ozbound.app.domain.repository

import com.ozbound.app.domain.model.Job
import com.ozbound.app.domain.model.JobStage
import kotlinx.coroutines.flow.Flow

interface JobRepository {
    suspend fun getJobs(): List<Job>
    fun observeJobs(): Flow<List<Job>>
    suspend fun addJob(company: String, role: String, url: String)
    suspend fun updateStage(company: String, newStage: JobStage)
}
