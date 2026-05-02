package com.ozbound.app.data.repository

import com.ozbound.app.data.local.room.CompanyNoteDao
import com.ozbound.app.data.local.room.CompanyNoteEntity
import com.ozbound.app.data.sync.SyncManager
import com.ozbound.app.domain.repository.CompanyNoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject

class CompanyNoteRepositoryImpl @Inject constructor(
    private val companyNoteDao: CompanyNoteDao,
    private val syncManager: SyncManager
) : CompanyNoteRepository {
    override fun observeNotes(): Flow<List<CompanyNoteEntity>> = companyNoteDao.observeAll()

    override suspend fun addNote(company: String, markdown: String, linkedJobId: Long?) = withContext(Dispatchers.IO) {
        val entity = CompanyNoteEntity(
            company = company,
            markdown = markdown,
            linkedJobId = linkedJobId,
            dirty = true
        )
        val id = companyNoteDao.insert(entity)
        val payload = SyncManager.singleObjectPayload(
            JSONObject()
                .put("company", company)
                .put("markdown", markdown)
                .put("linked_job_id", linkedJobId)
        )
        syncManager.enqueue("company_notes", payload, entityType = "company_note", entityId = id)
        syncManager.syncPending()
    }
}
