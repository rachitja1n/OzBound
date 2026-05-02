package com.ozbound.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JobDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(job: JobEntity): Long

    @Query("SELECT * FROM jobs")
    suspend fun getAll(): List<JobEntity>

    @Query("DELETE FROM jobs")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<JobEntity>)

    @Query("SELECT * FROM jobs")
    fun observeAll(): Flow<List<JobEntity>>

    @Query("UPDATE jobs SET dirty = :dirty WHERE company = :company")
    suspend fun setDirty(company: String, dirty: Boolean)

    @Query("UPDATE jobs SET dirty = :dirty WHERE id = :id")
    suspend fun setDirtyById(id: Long, dirty: Boolean)

    @Query("UPDATE jobs SET stage = :newStage WHERE company = :company")
    suspend fun updateStage(company: String, newStage: String)
}
