package com.ozbound.app.domain.repository

import com.ozbound.app.data.local.room.ReminderEntity

interface ReminderRepository {
    suspend fun saveReminder(task: String, dueDateIso: String, priority: String): ReminderEntity
}
