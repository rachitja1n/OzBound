package com.ozbound.app.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ozbound.app.domain.model.Job
import com.ozbound.app.domain.model.JobStage

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val company: String,
    val role: String,
    val url: String,
    val stage: String,
    val dirty: Boolean = false
)

fun JobEntity.toDomain() = Job(
    id = id,
    company = company,
    role = role,
    url = url,
    stage = JobStage.valueOf(stage)
)
