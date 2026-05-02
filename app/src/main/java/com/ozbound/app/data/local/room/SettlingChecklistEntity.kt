package com.ozbound.app.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settling_checklist")
data class SettlingChecklistEntity(
    @PrimaryKey val id: String,
    val title: String,
    val checked: Boolean
)
