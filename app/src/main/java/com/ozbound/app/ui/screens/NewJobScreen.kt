package com.ozbound.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ozbound.app.ui.viewmodel.NewJobViewModel
import com.ozbound.app.util.UrlCompanyGuesser

@Composable
fun NewJobScreen(
    contentPadding: PaddingValues,
    sharedUrl: String,
    onBack: () -> Unit,
    viewModel: NewJobViewModel = hiltViewModel()
) {
    var jobUrl by remember(sharedUrl) { mutableStateOf(sharedUrl) }
    var company by remember(sharedUrl) { mutableStateOf(UrlCompanyGuesser.guessCompany(sharedUrl)) }
    var role by remember { mutableStateOf("") }

    LaunchedEffect(jobUrl) {
        if (company.isBlank() && jobUrl.isNotBlank()) {
            company = UrlCompanyGuesser.guessCompany(jobUrl)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp)
    ) {
        Text("New Job", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Shared links from SEEK, LinkedIn, or Jora auto-populate here.",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = jobUrl,
            onValueChange = { jobUrl = it },
            label = { Text("Job URL") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )
        OutlinedTextField(
            value = company,
            onValueChange = { company = it },
            label = { Text("Company") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        OutlinedTextField(
            value = role,
            onValueChange = { role = it },
            label = { Text("Role") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        Button(
            onClick = {
                viewModel.saveJob(
                    company = company,
                    role = role.ifBlank { "Unknown role" },
                    url = jobUrl,
                    onSaved = onBack
                )
            },
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
        ) {
            Text("Save Job")
        }
    }
}
