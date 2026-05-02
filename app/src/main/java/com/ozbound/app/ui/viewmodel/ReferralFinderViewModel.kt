package com.ozbound.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ozbound.app.data.local.room.ReferralEntity
import com.ozbound.app.domain.repository.ReferralRepository
import com.ozbound.app.util.LinkedInCsvParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReferralFinderViewModel @Inject constructor(
    private val referralRepository: ReferralRepository
) : ViewModel() {
    private val queryFlow = MutableStateFlow("")
    private val _importStatus = MutableStateFlow("No CSV imported yet.")
    val importStatus: StateFlow<String> = _importStatus

    val referrals = queryFlow
        .flatMapLatest { referralRepository.search(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onQueryChange(query: String) {
        queryFlow.update { query.trim() }
    }

    fun importCsv(csvContent: String) {
        viewModelScope.launch {
            val parsed = LinkedInCsvParser.parse(csvContent)
            val entities = parsed.map {
                ReferralEntity(name = it.name, company = it.company, position = it.position)
            }
            referralRepository.importConnections(entities)
            _importStatus.value = "Imported ${entities.size} connections."
        }
    }
}
