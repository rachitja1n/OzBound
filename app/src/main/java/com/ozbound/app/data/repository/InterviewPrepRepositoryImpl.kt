package com.ozbound.app.data.repository

import com.ozbound.app.data.local.room.InterviewPrepDao
import com.ozbound.app.data.local.room.InterviewPrepEntity
import com.ozbound.app.data.sync.SyncManager
import com.ozbound.app.domain.repository.InterviewPrepRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject

class InterviewPrepRepositoryImpl @Inject constructor(
    private val interviewPrepDao: InterviewPrepDao,
    private val syncManager: SyncManager
) : InterviewPrepRepository {
    override fun observeStories(): Flow<List<InterviewPrepEntity>> = interviewPrepDao.observeAll()

    override suspend fun addStory(
        company: String,
        situation: String,
        task: String,
        action: String,
        result: String,
        tags: String
    ) = withContext(Dispatchers.IO) {
        val entity = InterviewPrepEntity(
            company = company,
            situation = situation,
            task = task,
            action = action,
            result = result,
            tags = tags,
            dirty = true
        )
        val id = interviewPrepDao.insert(entity)
        val payload = SyncManager.singleObjectPayload(
            JSONObject()
                .put("company", entity.company)
                .put("situation", entity.situation)
                .put("task", entity.task)
                .put("action", entity.action)
                .put("result", entity.result)
                .put("tags", entity.tags)
        )
        syncManager.enqueue("interview_prep", payload, entityType = "interview_prep", entityId = id)
        syncManager.syncPending()
    }
}
