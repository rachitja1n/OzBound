package com.ozbound.app.data.sync

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncMetadataStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("ozbound_sync_meta", Context.MODE_PRIVATE)

    fun setLastSyncedNow() {
        prefs.edit().putLong(KEY_LAST_SYNCED_MS, System.currentTimeMillis()).apply()
    }

    fun getLastSyncedLabel(): String {
        val ms = prefs.getLong(KEY_LAST_SYNCED_MS, 0L)
        if (ms <= 0L) return "Never"
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(ms))
    }

    private companion object {
        const val KEY_LAST_SYNCED_MS = "last_synced_ms"
    }
}
