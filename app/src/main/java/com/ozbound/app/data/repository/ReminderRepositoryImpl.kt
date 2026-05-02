package com.ozbound.app.data.repository

import com.ozbound.app.data.local.room.ReminderDao
import com.ozbound.app.data.local.room.ReminderEntity
import com.ozbound.app.data.sync.SyncManager
import com.ozbound.app.domain.repository.ReminderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject

class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao,
    private val syncManager: SyncManager
) : ReminderRepository {
    override suspend fun saveReminder(task: String, dueDateIso: String, priority: String): ReminderEntity =
        withContext(Dispatchers.IO) {
            val reminder = ReminderEntity(task = task, dueDateIso = dueDateIso, priority = priority, dirty = true)
            val id = reminderDao.insert(reminder)
            val payload = SyncManager.singleObjectPayload(
                JSONObject()
                    .put("task", reminder.task)
                    .put("due_date", reminder.dueDateIso)
                    .put("priority", reminder.priority)
            )
            syncManager.enqueue("reminders", payload, entityType = "reminder", entityId = id)
            syncManager.syncPending()
            reminder.copy(id = id)
        }
}
