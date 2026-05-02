package com.ozbound.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReferralDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ReferralEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ReferralEntity): Long

    @Query("SELECT * FROM referrals")
    suspend fun getAll(): List<ReferralEntity>

    @Query("DELETE FROM referrals")
    suspend fun deleteAll()

    @Query("UPDATE referrals SET dirty = :dirty")
    suspend fun setAllDirty(dirty: Boolean)

    @Query("UPDATE referrals SET dirty = :dirty WHERE id = :id")
    suspend fun setDirtyById(id: Long, dirty: Boolean)

    @Query(
        "SELECT * FROM referrals " +
            "WHERE name LIKE '%' || :query || '%' " +
            "OR company LIKE '%' || :query || '%' " +
            "OR position LIKE '%' || :query || '%' " +
            "ORDER BY name ASC"
    )
    fun search(query: String): Flow<List<ReferralEntity>>
}
