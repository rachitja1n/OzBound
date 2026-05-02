package com.ozbound.app.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        JobEntity::class,
        ReferralEntity::class,
        ReminderEntity::class,
        InterviewPrepEntity::class,
        CompanyNoteEntity::class,
        SyncQueueEntity::class,
        SettlingChecklistEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class OzBoundDatabase : RoomDatabase() {
    abstract fun jobDao(): JobDao
    abstract fun referralDao(): ReferralDao
    abstract fun reminderDao(): ReminderDao
    abstract fun interviewPrepDao(): InterviewPrepDao
    abstract fun companyNoteDao(): CompanyNoteDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun settlingChecklistDao(): SettlingChecklistDao
}
