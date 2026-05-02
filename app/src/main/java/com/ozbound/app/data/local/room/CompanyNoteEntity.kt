package com.ozbound.app.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "company_notes")
data class CompanyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val company: String,
    val markdown: String,
    val linkedJobId: Long? = null,
    val dirty: Boolean = false
)
