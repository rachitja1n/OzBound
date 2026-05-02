package com.ozbound.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SettlingChecklistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<SettlingChecklistEntity>)

    @Query("SELECT * FROM settling_checklist ORDER BY title ASC")
    fun observeAll(): Flow<List<SettlingChecklistEntity>>

    @Query("UPDATE settling_checklist SET checked = :checked WHERE id = :id")
    suspend fun setChecked(id: String, checked: Boolean)
}
