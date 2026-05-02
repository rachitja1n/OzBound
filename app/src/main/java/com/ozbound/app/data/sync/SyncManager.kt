package com.ozbound.app.data.sync

import com.ozbound.app.data.local.room.CompanyNoteDao
import com.ozbound.app.data.local.room.CompanyNoteEntity
import com.ozbound.app.data.local.room.InterviewPrepDao
import com.ozbound.app.data.local.room.InterviewPrepEntity
import com.ozbound.app.data.local.room.JobDao
import com.ozbound.app.data.local.room.JobEntity
import com.ozbound.app.data.local.room.ReferralDao
import com.ozbound.app.data.local.room.ReferralEntity
import com.ozbound.app.data.local.room.ReminderDao
import com.ozbound.app.data.local.room.ReminderEntity
import com.ozbound.app.data.local.room.SyncQueueDao
import com.ozbound.app.data.local.room.SyncQueueEntity
import com.ozbound.app.data.remote.supabase.SupabaseSyncService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager @Inject constructor(
    private val connectivityChecker: ConnectivityChecker,
    private val syncQueueDao: SyncQueueDao,
    private val supabaseSyncService: SupabaseSyncService,
    private val jobDao: JobDao,
    private val referralDao: ReferralDao,
    private val reminderDao: ReminderDao,
    private val interviewPrepDao: InterviewPrepDao,
    private val companyNoteDao: CompanyNoteDao,
    private val syncMetadataStore: SyncMetadataStore
) {
    suspend fun enqueue(tableName: String, payloadJson: String, entityType: String, entityId: Long) = withContext(Dispatchers.IO) {
        syncQueueDao.enqueue(
            SyncQueueEntity(
                tableName = tableName,
                payloadJson = payloadJson,
                entityType = entityType,
                entityId = entityId
            )
        )
    }

    suspend fun syncPending() = withContext(Dispatchers.IO) {
        if (!connectivityChecker.isOnline()) return@withContext
        val pending = syncQueueDao.getAll()
        pending.forEach { item ->
            val success = SyncAckProcessor.process(
                item = item,
                post = { table, payload -> supabaseSyncService.postRaw(table, payload) },
                clearDirty = ::clearDirtyFlag,
                deleteQueue = { queueItem -> syncQueueDao.delete(queueItem) },
                incrementRetry = { id -> syncQueueDao.incrementRetry(id) }
            )
            if (success) {
                syncMetadataStore.setLastSyncedNow()
            }
        }
    }

    suspend fun pullFromSupabase() = withContext(Dispatchers.IO) {
        if (!connectivityChecker.isOnline()) return@withContext

        runCatching {
            val jobs = supabaseSyncService.pullTable("jobs")
            jobDao.upsertAll(jobs.toJobEntities())

            val referrals = supabaseSyncService.pullTable("referrals")
            referralDao.insertAll(referrals.toReferralEntities())

            val reminders = supabaseSyncService.pullTable("reminders")
            reminderDao.insertAll(reminders.toReminderEntities())

            val star = supabaseSyncService.pullTable("interview_prep")
            interviewPrepDao.insertAll(star.toInterviewPrepEntities())

            val notes = supabaseSyncService.pullTable("company_notes")
            companyNoteDao.insertAll(notes.toCompanyNoteEntities())
            syncMetadataStore.setLastSyncedNow()
        }
    }

    fun getLastSyncedLabel(): String = syncMetadataStore.getLastSyncedLabel()

    private suspend fun clearDirtyFlag(entityType: String, entityId: Long) {
        when (entityType) {
            "job" -> jobDao.setDirtyById(entityId, false)
            "referral" -> referralDao.setDirtyById(entityId, false)
            "reminder" -> reminderDao.setDirty(entityId, false)
            "interview_prep" -> interviewPrepDao.setDirty(entityId, false)
            "company_note" -> companyNoteDao.setDirty(entityId, false)
        }
    }

    private fun JSONArray.toJobEntities(): List<JobEntity> = buildList {
        for (i in 0 until length()) {
            val o = getJSONObject(i)
            add(
                JobEntity(
                    company = o.optString("company"),
                    role = o.optString("role"),
                    url = o.optString("url"),
                    stage = o.optString("stage", "INTERESTED"),
                    dirty = false
                )
            )
        }
    }

    private fun JSONArray.toReferralEntities(): List<ReferralEntity> = buildList {
        for (i in 0 until length()) {
            val o = getJSONObject(i)
            add(
                ReferralEntity(
                    name = o.optString("name"),
                    company = o.optString("company"),
                    position = o.optString("position"),
                    dirty = false
                )
            )
        }
    }

    private fun JSONArray.toReminderEntities(): List<ReminderEntity> = buildList {
        for (i in 0 until length()) {
            val o = getJSONObject(i)
            add(
                ReminderEntity(
                    task = o.optString("task"),
                    dueDateIso = o.optString("due_date"),
                    priority = o.optString("priority"),
                    dirty = false
                )
            )
        }
    }

    private fun JSONArray.toInterviewPrepEntities(): List<InterviewPrepEntity> = buildList {
        for (i in 0 until length()) {
            val o = getJSONObject(i)
            add(
                InterviewPrepEntity(
                    company = o.optString("company"),
                    situation = o.optString("situation"),
                    task = o.optString("task"),
                    action = o.optString("action"),
                    result = o.optString("result"),
                    tags = o.optString("tags"),
                    dirty = false
                )
            )
        }
    }

    private fun JSONArray.toCompanyNoteEntities(): List<CompanyNoteEntity> = buildList {
        for (i in 0 until length()) {
            val o = getJSONObject(i)
            add(
                CompanyNoteEntity(
                    company = o.optString("company"),
                    markdown = o.optString("markdown"),
                    linkedJobId = if (o.isNull("linked_job_id")) null else o.optLong("linked_job_id"),
                    dirty = false
                )
            )
        }
    }

    companion object {
        fun singleObjectPayload(json: JSONObject): String = JSONArray().put(json).toString()
    }
}
