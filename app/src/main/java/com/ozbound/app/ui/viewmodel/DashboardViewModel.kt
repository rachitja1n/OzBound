package com.ozbound.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ozbound.app.data.demo.DemoDataSeeder
import com.ozbound.app.data.sync.SyncManager
import com.ozbound.app.domain.model.JobStage
import com.ozbound.app.domain.repository.JobRepository
import com.ozbound.app.domain.repository.ReferralRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    jobRepository: JobRepository,
    referralRepository: ReferralRepository,
    private val syncManager: SyncManager,
    private val demoDataSeeder: DemoDataSeeder
) : ViewModel() {
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val jobsFlow = jobRepository.observeJobs()
    val stageCounts = jobsFlow
        .map { jobs ->
            JobStage.entries.associateWith { stage ->
                jobs.count { it.stage == stage }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val funnelInsight = combine(jobsFlow, referralRepository.observeAll()) { jobs, referrals ->
        AnalyticsCalculator.calculate(jobs, referrals)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FunnelInsight())

    private val _lastSynced = MutableStateFlow("Never")
    val lastSynced: StateFlow<String> = _lastSynced
    private val _demoStatus = MutableStateFlow("")
    val demoStatus: StateFlow<String> = _demoStatus

    init {
        _lastSynced.value = syncManager.getLastSyncedLabel()
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            runCatching {
                syncManager.syncPending()
                syncManager.pullFromSupabase()
            }
            _lastSynced.value = syncManager.getLastSyncedLabel()
            _isRefreshing.value = false
        }
    }

    fun seedDemoData() {
        viewModelScope.launch {
            runCatching { demoDataSeeder.seed() }
                .onSuccess { _demoStatus.value = "Demo dataset loaded (15 jobs, 5 STAR, 40% referrals)." }
                .onFailure { _demoStatus.value = "Demo seed failed: ${it.message.orEmpty()}" }
        }
    }
}

data class FunnelInsight(
    val totalApplications: Int = 0,
    val interviewConversionRate: Double = 0.0,
    val referralCoverageRate: Double = 0.0
)
