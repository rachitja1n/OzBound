package com.ozbound.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ozbound.app.domain.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewJobViewModel @Inject constructor(
    private val jobRepository: JobRepository
) : ViewModel() {
    fun saveJob(company: String, role: String, url: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            jobRepository.addJob(company = company, role = role, url = url)
            onSaved()
        }
    }
}
