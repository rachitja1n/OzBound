package com.ozbound.app.data.repository

import com.ozbound.app.data.local.room.ReferralDao
import com.ozbound.app.data.local.room.ReferralEntity
import com.ozbound.app.data.sync.SyncManager
import com.ozbound.app.domain.repository.ReferralRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

class ReferralRepositoryImpl @Inject constructor(
    private val referralDao: ReferralDao,
    private val syncManager: SyncManager
) : ReferralRepository {
    override fun search(query: String): Flow<List<ReferralEntity>> = referralDao.search(query)
    override fun observeAll(): Flow<List<ReferralEntity>> = referralDao.search("")

    override suspend fun importConnections(items: List<ReferralEntity>) = withContext(Dispatchers.IO) {
        items.forEach { input ->
            val dirtyItem = input.copy(dirty = true)
            val id = referralDao.insert(dirtyItem)
            val payload = JSONArray().apply {
                put(
                    JSONObject()
                        .put("name", dirtyItem.name)
                        .put("company", dirtyItem.company)
                        .put("position", dirtyItem.position)
                )
            }.toString()
            syncManager.enqueue("referrals", payload, entityType = "referral", entityId = id)
        }
        syncManager.syncPending()
    }
}
