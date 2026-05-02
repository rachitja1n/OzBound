package com.ozbound.app.domain.repository

import com.ozbound.app.data.local.room.CompanyNoteEntity
import kotlinx.coroutines.flow.Flow

interface CompanyNoteRepository {
    fun observeNotes(): Flow<List<CompanyNoteEntity>>
    suspend fun addNote(company: String, markdown: String, linkedJobId: Long?)
}
