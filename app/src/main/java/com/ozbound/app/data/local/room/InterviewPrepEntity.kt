package com.ozbound.app.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "interview_prep")
data class InterviewPrepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val company: String = "",
    val situation: String,
    val task: String,
    val action: String,
    val result: String,
    val tags: String,
    val dirty: Boolean = false
)
