package com.ozbound.app.data.remote.supabase

import com.ozbound.app.BuildConfig
import com.ozbound.app.data.local.room.CompanyNoteEntity
import com.ozbound.app.data.local.room.InterviewPrepEntity
import com.ozbound.app.data.local.room.JobEntity
import com.ozbound.app.data.local.room.ReferralEntity
import com.ozbound.app.data.local.room.ReminderEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseSyncService @Inject constructor() {

    suspend fun upsertJob(job: JobEntity) = withContext(Dispatchers.IO) {
        val body = JSONArray().put(
            JSONObject()
                .put("company", job.company)
                .put("role", job.role)
                .put("url", job.url)
                .put("stage", job.stage)
        )
        postJson("jobs", body.toString())
    }

    suspend fun upsertInterviewPrep(item: InterviewPrepEntity) = withContext(Dispatchers.IO) {
        val body = JSONArray().put(
            JSONObject()
                .put("situation", item.situation)
                .put("task", item.task)
                .put("action", item.action)
                .put("result", item.result)
                .put("tags", item.tags)
        )
        postJson("interview_prep", body.toString())
    }

    suspend fun upsertCompanyNote(item: CompanyNoteEntity) = withContext(Dispatchers.IO) {
        val body = JSONArray().put(
            JSONObject()
                .put("company", item.company)
                .put("markdown", item.markdown)
                .put("linked_job_id", item.linkedJobId)
        )
        postJson("company_notes", body.toString())
    }

    suspend fun upsertReferrals(referrals: List<ReferralEntity>) = withContext(Dispatchers.IO) {
        if (referrals.isEmpty()) return@withContext
        val body = JSONArray()
        referrals.forEach {
            body.put(
                JSONObject()
                    .put("name", it.name)
                    .put("company", it.company)
                    .put("position", it.position)
            )
        }
        postJson("referrals", body.toString())
    }

    suspend fun upsertReminder(reminder: ReminderEntity) = withContext(Dispatchers.IO) {
        val body = JSONArray().put(
            JSONObject()
                .put("task", reminder.task)
                .put("due_date", reminder.dueDateIso)
                .put("priority", reminder.priority)
        )
        postJson("reminders", body.toString())
    }

    suspend fun pullTable(table: String): JSONArray = withContext(Dispatchers.IO) {
        if (BuildConfig.SUPABASE_URL.isBlank() || BuildConfig.SUPABASE_ANON_KEY.isBlank()) return@withContext JSONArray()
        val endpoint = "${BuildConfig.SUPABASE_URL}/rest/v1/$table?select=*"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("apikey", BuildConfig.SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
            setRequestProperty("Accept", "application/json")
        }
        val code = connection.responseCode
        if (code !in 200..299) {
            val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            throw IllegalStateException("Supabase pull failed ($table): $code $error")
        }
        val text = connection.inputStream.bufferedReader().use { it.readText() }
        connection.disconnect()
        JSONArray(text)
    }

    suspend fun postRaw(table: String, body: String) = withContext(Dispatchers.IO) {
        postJson(table, body)
    }

    private fun postJson(table: String, body: String) {
        if (BuildConfig.SUPABASE_URL.isBlank() || BuildConfig.SUPABASE_ANON_KEY.isBlank()) return

        val endpoint = "${BuildConfig.SUPABASE_URL}/rest/v1/$table"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("apikey", BuildConfig.SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
        }

        connection.outputStream.use { it.write(body.toByteArray()) }
        val code = connection.responseCode
        if (code !in 200..299) {
            val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            throw IllegalStateException("Supabase sync failed ($table): $code $error")
        }
        connection.disconnect()
    }
}
