package com.ozbound.app.data.remote.gemini

import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiService @Inject constructor() {
    fun buildModel(apiKey: String): GenerativeModel {
        return GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = apiKey
        )
    }

    suspend fun sendMessage(apiKey: String, message: String): String = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext "Gemini API key missing. Add GEMINI_API_KEY in local.properties."
        }
        val model = buildModel(apiKey)
        val prompt = """
            You are an EA. If the user asks for a reminder, return ONLY a JSON object:
            {"is_task": true, "task": "description", "due_date": "ISO8601 string", "priority": "high/low"}.
            Otherwise, respond conversationally.

            User: $message
        """.trimIndent()
        val response = model.generateContent(prompt)
        response.text.orEmpty().ifBlank { "No response from Gemini." }
    }
}
