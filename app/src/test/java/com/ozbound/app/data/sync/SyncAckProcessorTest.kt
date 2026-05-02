package com.ozbound.app.data.sync

import com.ozbound.app.data.local.room.SyncQueueEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncAckProcessorTest {

    @Test
    fun process_onSuccess_clearsDirtyAndDeletesQueue() = runBlocking {
        var cleared = false
        var deleted = false
        var retried = false

        val item = SyncQueueEntity(
            id = 1,
            tableName = "jobs",
            payloadJson = """[{"company":"Canva"}]""",
            entityType = "job",
            entityId = 99
        )

        val success = SyncAckProcessor.process(
            item = item,
            post = { _, _ -> },
            clearDirty = { _, _ -> cleared = true },
            deleteQueue = { deleted = true },
            incrementRetry = { retried = true }
        )

        assertTrue(success)
        assertTrue(cleared)
        assertTrue(deleted)
        assertFalse(retried)
    }

    @Test
    fun process_onFailure_incrementsRetryOnly() = runBlocking {
        var cleared = false
        var deleted = false
        var retried = false

        val item = SyncQueueEntity(
            id = 1,
            tableName = "jobs",
            payloadJson = """[{"company":"Canva"}]""",
            entityType = "job",
            entityId = 99
        )

        val success = SyncAckProcessor.process(
            item = item,
            post = { _, _ -> error("network error") },
            clearDirty = { _, _ -> cleared = true },
            deleteQueue = { deleted = true },
            incrementRetry = { retried = true }
        )

        assertFalse(success)
        assertFalse(cleared)
        assertFalse(deleted)
        assertTrue(retried)
    }
}
