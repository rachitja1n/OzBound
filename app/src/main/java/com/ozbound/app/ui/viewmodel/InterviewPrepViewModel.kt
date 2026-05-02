package com.ozbound.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ozbound.app.domain.repository.InterviewPrepRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InterviewPrepViewModel @Inject constructor(
    private val interviewPrepRepository: InterviewPrepRepository
) : ViewModel() {
    val stories = interviewPrepRepository.observeStories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addStory(company: String, situation: String, task: String, action: String, result: String, tags: String) {
        if (situation.isBlank() || task.isBlank() || action.isBlank() || result.isBlank()) return
        viewModelScope.launch {
            interviewPrepRepository.addStory(company, situation, task, action, result, tags)
        }
    }
}
