package com.ozbound.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanyNoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CompanyNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CompanyNoteEntity>)

    @Query("SELECT * FROM company_notes ORDER BY id DESC")
    fun observeAll(): Flow<List<CompanyNoteEntity>>

    @Query("SELECT * FROM company_notes")
    suspend fun getAll(): List<CompanyNoteEntity>

    @Query("UPDATE company_notes SET dirty = :dirty WHERE id = :id")
    suspend fun setDirty(id: Long, dirty: Boolean)
}
