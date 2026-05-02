package com.ozbound.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ozbound.app.domain.repository.CompanyNoteRepository
import com.ozbound.app.domain.repository.InterviewPrepRepository
import com.ozbound.app.domain.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompanyResearchViewModel @Inject constructor(
    private val companyNoteRepository: CompanyNoteRepository,
    interviewPrepRepository: InterviewPrepRepository,
    jobRepository: JobRepository
) : ViewModel() {
    val jobs = jobRepository.observeJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes = companyNoteRepository.observeNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val stories = interviewPrepRepository.observeStories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val popularCompanies = notes
        .map { it.map { note -> note.company }.distinct() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveNote(company: String, markdown: String, linkedJobId: Long?) {
        if (company.isBlank() || markdown.isBlank()) return
        viewModelScope.launch {
            companyNoteRepository.addNote(company, markdown, linkedJobId)
        }
    }

    fun buildCheatSheet(company: String): String {
        val companyNotes = notes.value.filter { it.company.equals(company, ignoreCase = true) }
        val companyStories = stories.value.filter { it.company.equals(company, ignoreCase = true) }

        return buildString {
            appendLine("OzBound Cheat Sheet: $company")
            appendLine()
            appendLine("Company Notes")
            if (companyNotes.isEmpty()) appendLine("- None") else companyNotes.forEach { appendLine("- ${it.markdown}") }
            appendLine()
            appendLine("Linked STAR Stories")
            if (companyStories.isEmpty()) {
                appendLine("- None")
            } else {
                companyStories.forEach { story ->
                    appendLine("- S: ${story.situation}")
                    appendLine("  T: ${story.task}")
                    appendLine("  A: ${story.action}")
                    appendLine("  R: ${story.result}")
                    if (story.tags.isNotBlank()) appendLine("  Tags: ${story.tags}")
                    appendLine()
                }
            }
        }
    }
}
