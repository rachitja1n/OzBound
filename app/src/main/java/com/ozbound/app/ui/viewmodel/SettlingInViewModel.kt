package com.ozbound.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ozbound.app.domain.repository.SettlingChecklistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettlingInViewModel @Inject constructor(
    private val repository: SettlingChecklistRepository
) : ViewModel() {
    val checklist = repository.observeChecklist()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch { repository.bootstrapIfEmpty() }
    }

    fun toggle(id: String, checked: Boolean) {
        viewModelScope.launch { repository.setChecked(id, checked) }
    }
}
