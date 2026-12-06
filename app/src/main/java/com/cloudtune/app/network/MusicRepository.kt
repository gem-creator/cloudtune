package com.cloudtune.app.network

import android.content.Context
import com.cloudtune.app.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MusicRepository(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    suspend fun trending(): List<Song> = withContext(Dispatchers.IO) {
        JioSaavnApi.getTrendingSongs()
    }

    suspend fun search(query: String): List<Song> = withContext(Dispatchers.IO) {
        JioSaavnApi.searchSongs(query)
    }

    fun trendingAsync(onResult: (List<Song>) -> Unit) {
        scope.launch {
            val result = trending()
            withContext(Dispatchers.Main) { onResult(result) }
        }
    }

    fun searchAsync(query: String, onResult: (List<Song>) -> Unit) {
        scope.launch {
            val result = search(query)
            withContext(Dispatchers.Main) { onResult(result) }
        }
    }
}
