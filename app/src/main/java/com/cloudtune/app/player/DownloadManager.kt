package com.cloudtune.app.player

import android.content.Context
import android.os.Environment
import com.cloudtune.app.model.Song
import com.cloudtune.app.utils.App
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import kotlin.concurrent.thread
import okhttp3.OkHttpClient
import okhttp3.Request

class DownloadManager(private val context: Context) {
    private val client = OkHttpClient.Builder().build()
    private val musicDir: File = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)
        .let { File(it, "CloudTune") }.apply { mkdirs() }

    fun download(song: Song, onProgress: (Int) -> Unit, onComplete: (String?) -> Unit) {
        val url = song.mediaPreviewUrl.ifEmpty { song.encryptedMediaUrl }
        if (url.isEmpty()) { onComplete(null); return }
        val file = File(musicDir, "${song.id}.mp4")
        thread(isDaemon = true) {
            try {
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    val inputStream = response.body?.byteStream() ?: return@use
                    inputStream.use { input ->
                        file.outputStream().use { output ->
                            copy(input, output, onProgress)
                        }
                    }
                }
                withContextMain { onComplete(file.absolutePath) }
            } catch (e: Exception) {
                withContextMain { onComplete(null) }
            }
        }
    }

    private fun copy(input: InputStream, output: OutputStream, onProgress: (Int) -> Unit) {
        val buffer = ByteArray(8192)
        var total = 0L
        var count: Int
        while (input.read(buffer).also { count = it } != -1) {
            output.write(buffer, 0, count)
            total += count
            onProgress.invoke(((total * 100) / maxOf(1L, total)).coerceAtMost(100L).toInt())
        }
    }

    private fun withContextMain(block: () -> Unit) {
        android.os.Handler(android.os.Looper.getMainLooper()).post(block)
    }

    fun localPathFor(song: Song): String =
        File(musicDir, "${song.id}.mp4").absolutePath

    fun isLocalFilePresent(song: Song): Boolean =
        File(musicDir, "${song.id}.mp4").exists()

    fun delete(song: Song) {
        File(musicDir, "${song.id}.mp4").delete()
    }

    fun downloadedSongs(): List<Song> {
        return musicDir.listFiles()
            ?.filter { it.extension == "mp4" }
            ?.map { file ->
                Song(
                    id = file.name.removeSuffix(".mp4"),
                    title = file.name.removeSuffix(".mp4"),
                    artists = "Downloaded",
                    album = "Downloads",
                    localPath = file.absolutePath,
                    imageUrl = "",
                    isDownloaded = true
                )
            } ?: emptyList()
    }
}
