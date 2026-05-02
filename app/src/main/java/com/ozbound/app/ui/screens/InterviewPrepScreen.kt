package com.ozbound.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozbound.app.ui.viewmodel.InterviewPrepViewModel

@Composable
fun InterviewPrepScreen(
    contentPadding: PaddingValues,
    viewModel: InterviewPrepViewModel = hiltViewModel()
) {
    var company by remember { mutableStateOf("") }
    var situation by remember { mutableStateOf("") }
    var task by remember { mutableStateOf("") }
    var action by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    val stories by viewModel.stories.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("STAR Story Bank", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company (optional)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = situation, onValueChange = { situation = it }, label = { Text("Situation") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = task, onValueChange = { task = it }, label = { Text("Task") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = action, onValueChange = { action = it }, label = { Text("Action") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = result, onValueChange = { result = it }, label = { Text("Result") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("Tags (Leadership, Conflict, Growth)") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                viewModel.addStory(company, situation, task, action, result, tags)
                company = ""
                situation = ""
                task = ""
                action = ""
                result = ""
                tags = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save STAR Card") }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(stories) { story ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("S: ${story.situation}")
                        Text("T: ${story.task}")
                        Text("A: ${story.action}")
                        Text("R: ${story.result}")
                        if (story.tags.isNotBlank()) Text("Tags: ${story.tags}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
