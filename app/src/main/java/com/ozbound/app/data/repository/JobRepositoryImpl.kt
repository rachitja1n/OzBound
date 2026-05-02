package com.ozbound.app.data.repository

import com.ozbound.app.data.local.room.JobDao
import com.ozbound.app.data.local.room.JobEntity
import com.ozbound.app.data.sync.SyncManager
import com.ozbound.app.data.local.room.toDomain
import com.ozbound.app.domain.model.Job
import com.ozbound.app.domain.model.JobStage
import com.ozbound.app.domain.repository.JobRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject

class JobRepositoryImpl @Inject constructor(
    private val jobDao: JobDao,
    private val syncManager: SyncManager
) : JobRepository {
    override suspend fun getJobs(): List<Job> = withContext(Dispatchers.IO) {
        jobDao.getAll().map { it.toDomain() }
    }

    override fun observeJobs(): Flow<List<Job>> {
        return jobDao.observeAll().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addJob(company: String, role: String, url: String) = withContext(Dispatchers.IO) {
        val entity = JobEntity(
            company = company,
            role = role,
            url = url,
            stage = JobStage.INTERESTED.name,
            dirty = true
        )
        val id = jobDao.upsert(entity)
        val payload = SyncManager.singleObjectPayload(
            JSONObject()
                .put("company", entity.company)
                .put("role", entity.role)
                .put("url", entity.url)
                .put("stage", entity.stage)
        )
        syncManager.enqueue("jobs", payload, entityType = "job", entityId = id)
        syncManager.syncPending()
    }

    override suspend fun updateStage(company: String, newStage: JobStage) = withContext(Dispatchers.IO) {
        jobDao.updateStage(company = company, newStage = newStage.name)
        jobDao.setDirty(company, true)
        val job = jobDao.getAll().firstOrNull { it.company.equals(company, ignoreCase = true) } ?: return@withContext
        val payload = SyncManager.singleObjectPayload(
            JSONObject()
                .put("company", job.company)
                .put("role", job.role)
                .put("url", job.url)
                .put("stage", newStage.name)
        )
        syncManager.enqueue("jobs", payload, entityType = "job", entityId = job.id)
        syncManager.syncPending()
    }
}
