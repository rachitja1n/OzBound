package com.ozbound.app.domain.repository

import com.ozbound.app.data.local.room.SettlingChecklistEntity
import kotlinx.coroutines.flow.Flow

interface SettlingChecklistRepository {
    fun observeChecklist(): Flow<List<SettlingChecklistEntity>>
    suspend fun bootstrapIfEmpty()
    suspend fun setChecked(id: String, checked: Boolean)
}
