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

    suspend fun search(query: String): List<Song> {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.get().search(query = query).execute()
                if (response.isSuccessful && response.body() != null) {
                    response.body()!!.results.map { it.toSong() }
                } else {
                    emptyList()
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    fun searchAsync(query: String, onResult: (List<Song>) -> Unit) {
        scope.launch {
            val results = search(query)
            withContext(Dispatchers.Main) { onResult(results) }
        }
    }
}
