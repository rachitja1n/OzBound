package com.ozbound.app.data.sync

import com.ozbound.app.data.local.room.SyncQueueEntity

object SyncAckProcessor {
    suspend fun process(
        item: SyncQueueEntity,
        post: suspend (String, String) -> Unit,
        clearDirty: suspend (String, Long) -> Unit,
        deleteQueue: suspend (SyncQueueEntity) -> Unit,
        incrementRetry: suspend (Long) -> Unit
    ): Boolean {
        return runCatching {
            post(item.tableName, item.payloadJson)
            clearDirty(item.entityType, item.entityId)
            deleteQueue(item)
            true
        }.getOrElse {
            incrementRetry(item.id)
            false
        }
    }
}
