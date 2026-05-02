package com.ozbound.app.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tableName: String,
    val payloadJson: String,
    val entityType: String,
    val entityId: Long,
    val retryCount: Int = 0
)
