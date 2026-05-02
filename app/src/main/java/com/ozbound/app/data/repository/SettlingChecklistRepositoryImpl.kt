package com.ozbound.app.data.repository

import com.ozbound.app.data.local.room.SettlingChecklistDao
import com.ozbound.app.data.local.room.SettlingChecklistEntity
import com.ozbound.app.domain.repository.SettlingChecklistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SettlingChecklistRepositoryImpl @Inject constructor(
    private val dao: SettlingChecklistDao
) : SettlingChecklistRepository {
    override fun observeChecklist(): Flow<List<SettlingChecklistEntity>> = dao.observeAll()

    override suspend fun bootstrapIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.observeAll().first().isNotEmpty()) return@withContext
        dao.upsertAll(
            listOf(
                SettlingChecklistEntity("tfn", "Apply for TFN", false),
                SettlingChecklistEntity("bank", "Open Australian bank account", false),
                SettlingChecklistEntity("medicare", "Enroll in Medicare", false),
                SettlingChecklistEntity("housing", "Secure short-term housing", false),
                SettlingChecklistEntity("sim", "Get local SIM card", false),
                SettlingChecklistEntity("transport", "Set up Opal/Myki transport card", false)
            )
        )
    }

    override suspend fun setChecked(id: String, checked: Boolean) = withContext(Dispatchers.IO) {
        dao.setChecked(id, checked)
    }
}
