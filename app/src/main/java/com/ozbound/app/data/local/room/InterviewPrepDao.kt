package com.ozbound.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InterviewPrepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: InterviewPrepEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<InterviewPrepEntity>)

    @Query("SELECT * FROM interview_prep ORDER BY id DESC")
    fun observeAll(): Flow<List<InterviewPrepEntity>>

    @Query("SELECT * FROM interview_prep")
    suspend fun getAll(): List<InterviewPrepEntity>

    @Query("DELETE FROM interview_prep")
    suspend fun deleteAll()

    @Query("UPDATE interview_prep SET dirty = :dirty WHERE id = :id")
    suspend fun setDirty(id: Long, dirty: Boolean)
}
