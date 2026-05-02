package com.ozbound.app.domain.repository

import com.ozbound.app.data.local.room.ReferralEntity
import kotlinx.coroutines.flow.Flow

interface ReferralRepository {
    fun search(query: String): Flow<List<ReferralEntity>>
    fun observeAll(): Flow<List<ReferralEntity>>
    suspend fun importConnections(items: List<ReferralEntity>)
}
