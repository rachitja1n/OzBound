package com.ozbound.app.domain.model

data class Job(
    val id: Long,
    val company: String,
    val role: String,
    val url: String,
    val stage: JobStage
)
