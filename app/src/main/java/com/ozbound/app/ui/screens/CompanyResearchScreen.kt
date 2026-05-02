package com.ozbound.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozbound.app.ui.viewmodel.CompanyResearchViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyResearchScreen(
    contentPadding: PaddingValues,
    viewModel: CompanyResearchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var company by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showPreview by remember { mutableStateOf(false) }
    var previewText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedJobId by remember { mutableStateOf<Long?>(null) }
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Company Research Vault", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = company,
            onValueChange = { company = it },
            label = { Text("Company (Atlassian, Canva, Westpac)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Markdown Notes") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4
        )

        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = jobs.firstOrNull { it.id == selectedJobId }?.company ?: "Link to job (optional)",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                jobs.forEach { job ->
                    DropdownMenuItem(
                        text = { Text("${job.company} - ${job.role}") },
                        onClick = {
                            selectedJobId = job.id
                            expanded = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                viewModel.saveNote(company, note, selectedJobId)
                note = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save Note") }
        Button(
            onClick = {
                if (company.isBlank()) return@Button
                previewText = viewModel.buildCheatSheet(company)
                val outFile = File(context.cacheDir, "ozbound_${company.lowercase()}_cheatsheet.txt")
                outFile.writeText(previewText)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    outFile
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Export Cheat Sheet"))
                showPreview = true
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Export Cheat Sheet") }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes) { item ->
                Text("${item.company}: ${item.markdown}", style = MaterialTheme.typography.bodyMedium)
            }
        }

        if (showPreview) {
            AlertDialog(
                onDismissRequest = { showPreview = false },
                title = { Text("Cheat Sheet Preview") },
                text = { Text(previewText) },
                confirmButton = {
                    Button(onClick = { showPreview = false }) { Text("Close") }
                }
            )
        }
    }
}
