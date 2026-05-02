package com.ozbound.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozbound.app.ui.viewmodel.SettlingInViewModel

@Composable
fun SettlingInScreen(
    contentPadding: PaddingValues,
    viewModel: SettlingInViewModel = hiltViewModel()
) {
    val items by viewModel.checklist.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Settling In Australia", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items) { item ->
                androidx.compose.foundation.layout.Row {
                    Checkbox(
                        checked = item.checked,
                        onCheckedChange = { checked -> viewModel.toggle(item.id, checked) }
                    )
                    Text(item.title, modifier = Modifier.padding(top = 12.dp))
                }
            }
        }
    }
}
