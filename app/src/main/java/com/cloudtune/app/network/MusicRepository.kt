package com.cloudtune.app.network

import android.content.Context
import com.cloudtune.app.model.Song
import com.cloudtune.app.utils.App
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response

class MusicRepository(private val context: Context) {
    private val scope = CoroutineScope(Job() + Dispatchers.Default)

    suspend fun search(query: String): List<Song> {
        val response: Response<JioSaavnSearchResponse> = withContext(Dispatchers.IO) {
            ApiClient.get().search(query).execute()
        }
        return if (response.isSuccessful && response.body() != null) {
            response.body()!!.results.map { it.toSong() }
        } else {
            emptyList()
        }
    }

    suspend fun markDownloaded(song: Song, downloaded: Boolean) {
        withContext(Dispatchers.IO) {
            context.setDownloaded(song.id, downloaded)
        }
    }

    suspend fun isDownloaded(song: Song): Boolean = context.isDownloaded(song.id)

    fun searchAsync(query: String, onResult: (List<Song>) -> Unit) {
        scope.launch {
            val results = search(query)
            withContext(Dispatchers.Main) { onResult(results) }
        }
    }
}
