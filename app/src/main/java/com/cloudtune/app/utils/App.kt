package com.cloudtune.app.utils

import android.app.Application
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

object App {
    val Context.dataStore by lazy {
        preferencesDataStore(name = "cloudtune_prefs")
    }

    private val DOWNLOAD_KEY = stringPreferencesKey("downloaded_song_ids")

    suspend fun Context.setDownloaded(songId: String, value: Boolean) {
        dataStore.edit { preferences ->
            val current = preferences[DOWNLOAD_KEY] ?: emptySet<String>()
            val updated = if (value) current + songId else current - songId
            preferences[DOWNLOAD_KEY] = updated
        }
    }

    suspend fun Context.isDownloaded(songId: String): Boolean {
        return (dataStore.data.first()[DOWNLOAD_KEY] ?: emptySet<String>()).contains(songId)
    }

    suspend fun Context.getDownloadedIds(): Set<String> {
        return dataStore.data.first()[DOWNLOAD_KEY] ?: emptySet()
    }
}

class CloudTuneApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.init(this)
    }
}
