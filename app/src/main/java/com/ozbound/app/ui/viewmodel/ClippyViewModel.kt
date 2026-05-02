package com.ozbound.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ozbound.app.BuildConfig
import com.ozbound.app.data.remote.gemini.GeminiService
import com.ozbound.app.domain.repository.ReminderRepository
import com.ozbound.app.ui.model.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class ClippyViewModel @Inject constructor(
    private val geminiService: GeminiService,
    private val reminderRepository: ReminderRepository
) : ViewModel() {
    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking

    private val _messages = MutableStateFlow(
        listOf(ChatMessage("Hi, I am Clippy. Share updates or reminders.", fromUser = false))
    )
    val messages: StateFlow<List<ChatMessage>> = _messages

    fun sendUserMessage(input: String) {
        if (input.isBlank()) return
        _messages.update { it + ChatMessage(input, fromUser = true) }

        viewModelScope.launch {
            _isThinking.value = true
            val response = geminiService.sendMessage(BuildConfig.GEMINI_API_KEY, input)
            val reminder = parseTaskJson(response)
            if (reminder != null) {
                reminderRepository.saveReminder(
                    task = reminder.task,
                    dueDateIso = reminder.dueDate,
                    priority = reminder.priority
                )
                _messages.update {
                    it + ChatMessage("Reminder saved: ${reminder.task}", fromUser = false)
                }
            } else {
                _messages.update { it + ChatMessage(response, fromUser = false) }
            }
            _isThinking.value = false
        }
    }

    private fun parseTaskJson(text: String): ReminderPayload? {
        val cleaned = text.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        return runCatching {
            val json = JSONObject(cleaned)
            if (!json.optBoolean("is_task", false)) return null
            ReminderPayload(
                task = json.getString("task"),
                dueDate = json.getString("due_date"),
                priority = json.getString("priority")
            )
        }.getOrNull()
    }

    private data class ReminderPayload(
        val task: String,
        val dueDate: String,
        val priority: String
    )
}
