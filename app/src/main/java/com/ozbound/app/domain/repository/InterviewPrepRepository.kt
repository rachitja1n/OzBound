package com.ozbound.app.domain.repository

import com.ozbound.app.data.local.room.InterviewPrepEntity
import kotlinx.coroutines.flow.Flow

interface InterviewPrepRepository {
    fun observeStories(): Flow<List<InterviewPrepEntity>>
    suspend fun addStory(
        company: String,
        situation: String,
        task: String,
        action: String,
        result: String,
        tags: String
    )
}
