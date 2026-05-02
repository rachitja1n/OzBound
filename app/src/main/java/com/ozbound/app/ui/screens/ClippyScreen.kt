package com.ozbound.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ozbound.app.ui.viewmodel.ClippyViewModel

@Composable
fun ClippyScreen(
    contentPadding: PaddingValues,
    viewModel: ClippyViewModel = hiltViewModel()
) {
    var message by remember { mutableStateOf("") }
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val isThinking by viewModel.isThinking.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp)
    ) {
        Text("Clippy Assistant", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Gemini Flash powered passive EA.",
            style = MaterialTheme.typography.bodyMedium
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(top = 12.dp)
        ) {
            items(messages) { chat ->
                val bubbleColor = if (chat.fromUser) MaterialTheme.colorScheme.primary else Color(0xFFECEFF1)
                val textColor = if (chat.fromUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                Text(
                    text = chat.text,
                    color = textColor,
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .background(bubbleColor, shape = MaterialTheme.shapes.medium)
                        .padding(12.dp)
                        .fillMaxWidth()
                )
            }
            if (isThinking) {
                item {
                    Text(
                        text = "Clippy is thinking...",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Message Clippy") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )
        Button(
            onClick = {
                viewModel.sendUserMessage(message)
                message = ""
            },
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
        ) {
            Text("Send")
        }
    }
}
