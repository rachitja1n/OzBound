package com.ozbound.app.ui.screens

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ozbound.app.BuildConfig
import com.ozbound.app.domain.model.JobStage
import com.ozbound.app.ui.viewmodel.DashboardViewModel

@OptIn(
    androidx.compose.material.ExperimentalMaterialApi::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class
)
@Composable
fun DashboardScreen(
    contentPadding: PaddingValues,
    onCreateJobClick: () -> Unit,
    onAddStarClick: () -> Unit,
    onNewNoteClick: () -> Unit,
    onSettlingInClick: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val counts by viewModel.stageCounts.collectAsStateWithLifecycle()
    val funnel by viewModel.funnelInsight.collectAsStateWithLifecycle()
    val lastSynced by viewModel.lastSynced.collectAsStateWithLifecycle()
    val demoStatus by viewModel.demoStatus.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = viewModel::refresh
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .pullRefresh(pullRefreshState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Job Tracker Dashboard", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Version ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.combinedClickable(
                onClick = {},
                onLongClick = { viewModel.seedDemoData() }
            )
        )
        Text("Last Synced: $lastSynced", style = MaterialTheme.typography.bodySmall)
        if (demoStatus.isNotBlank()) {
            Text(demoStatus, style = MaterialTheme.typography.bodySmall)
        }
        JobStage.entries.forEach { stage ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = "${stage.displayName}: ${counts[stage] ?: 0}",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Funnel Insight", style = MaterialTheme.typography.titleMedium)
                Text("Total Applications: ${funnel.totalApplications}")
                Text("Interview Conversion: ${"%.1f".format(funnel.interviewConversionRate)}%")
                Text("Referral Coverage: ${"%.1f".format(funnel.referralCoverageRate)}%")
            }
        }

        Button(onClick = onCreateJobClick, modifier = Modifier.fillMaxWidth()) { Text("Add Job") }
        Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
        Button(onClick = onAddStarClick, modifier = Modifier.fillMaxWidth()) { Text("Add STAR Story") }
        Button(onClick = onNewNoteClick, modifier = Modifier.fillMaxWidth()) { Text("New Note") }
        Button(onClick = onSettlingInClick, modifier = Modifier.fillMaxWidth()) { Text("Settling In Checklist") }
        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState
        )
    }
}
