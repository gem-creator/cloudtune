package com.cloudtune.app.network

import android.util.Base64
import com.cloudtune.app.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

/**
 * JioSaavn data source adapted from AirBeats (github.com/d0x-dev/airbeats).
 * Trending chart, search and DES-decrypted 320kbps streams.
 */
object JioSaavnApi {
    private const val BASE_URL = "https://www.jiosaavn.com/api.php"
    private const val DES_KEY = "38346591"

    private val client = OkHttpClient.Builder().build()
    private val headers = Headers.Builder()
        .add("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
        .add("Accept", "application/json, text/plain, */*")
        .add("Accept-Language", "en-US,en;q=0.9")
        .build()

    private val streamCache = ConcurrentHashMap<String, String>()

    suspend fun getTrendingSongs(): List<Song> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Song>()
        try {
            val request = Request.Builder()
                .url("$BASE_URL?__call=playlist.getDetails&listid=110858205&_format=json&_marker=0&cc=in")
                .headers(headers).build()
            val body = client.newCall(request).execute().body?.string() ?: ""
            val json = JSONObject(body)
            val songsArray = json.optJSONArray("songs")
            if (songsArray != null) {
                for (i in 0 until songsArray.length()) {
                    songsArray.optJSONObject(i)?.let { parseSong(it)?.let { song -> result.add(song) } }
                }
            }
            if (result.isEmpty()) {
                val fallback = Request.Builder()
                    .url("$BASE_URL?__call=content.getTrending&_format=json&_marker=0&cc=in")
                    .headers(headers).build()
                val fbBody = client.newCall(fallback).execute().body?.string() ?: ""
                val array = JSONArray(fbBody)
                for (i in 0 until array.length()) {
                    val entry = array.optJSONObject(i) ?: continue
                    if (entry.optString("type") == "song") {
                        parseSong(entry.optJSONObject("details") ?: continue)?.let { result.add(it) }
                    }
                }
            }
        } catch (_: Exception) {
        }
        result
    }

    suspend fun searchSongs(query: String): List<Song> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Song>()
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val request = Request.Builder()
                .url("$BASE_URL?__call=search.getResults&_format=json&_marker=0&cc=in&p=1&n=30&q=$encoded")
                .headers(headers).build()
            val body = client.newCall(request).execute().body?.string() ?: ""
            val json = JSONObject(body)
            val results = json.optJSONArray("results") ?: JSONArray()
            for (i in 0 until results.length()) {
                results.optJSONObject(i)?.let { parseSong(it)?.let { song -> result.add(song) } }
            }
        } catch (_: Exception) {
        }
        result
    }

    suspend fun getStreamUrl(id: String): String? = withContext(Dispatchers.IO) {
        streamCache[id]?.let { return@withContext it }
        try {
            val request = Request.Builder()
                .url("$BASE_URL?__call=song.getDetails&cc=in&_marker=0&_format=json&pids=$id")
                .headers(headers).build()
            val body = client.newCall(request).execute().body?.string() ?: return@withContext null
            val json = JSONObject(body)
            val songObj = json.optJSONObject(id)
                ?: json.optJSONArray("songs")?.optJSONObject(0)
            val encrypted = songObj?.optString("encrypted_media_url") ?: ""
            if (encrypted.isNotBlank()) {
                val supports320 = songObj?.optString("320kbps").equals("true", true) ||
                    songObj?.optBoolean("320kbps", false) == true
                val url = decryptMediaUrl(encrypted, supports320)
                if (url != null) {
                    streamCache[id] = url
                    return@withContext url
                }
            }
        } catch (_: Exception) {
        }
        null
    }

    private fun decryptMediaUrl(encryptedUrl: String, supports320: Boolean): String? {
        return try {
            val keySpec = SecretKeySpec(DES_KEY.toByteArray(Charsets.UTF_8), "DES")
            val cipher = Cipher.getInstance("DES/ECB/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, keySpec)
            val decoded = Base64.decode(encryptedUrl.trim(), Base64.DEFAULT)
            val raw = String(cipher.doFinal(decoded), Charsets.UTF_8).trim()
            if (supports320) {
                val suffix = Regex("_(48|96|160|320)\\.(mp4|aac|mp3)$").find(raw)
                if (suffix != null) {
                    val ext = suffix.groupValues[2]
                    raw.replaceRange(suffix.range, "_320.$ext")
                } else {
                    raw.replace("_96.mp4", "_320.mp4").replace("_160.mp4", "_320.mp4")
                }
            } else raw
        } catch (_: Exception) {
            null
        }
    }

    private fun parseSong(item: JSONObject): Song? {
        val id = item.optString("id").ifEmpty { return null }
        val rawName = item.optString("song").ifEmpty { item.optString("title").ifEmpty { item.optString("name") } }
        if (rawName.isEmpty()) return null
        val image = getHighQualityImage(item.optString("image"))
        val encrypted = item.optString("encrypted_media_url")

        // Pre-decrypt if present so playback starts instantly
        val stream = if (encrypted.isNotBlank()) {
            val supports320 = item.optString("320kbps").equals("true", true) || item.optBoolean("320kbps", false)
            decryptMediaUrl(encrypted, supports320)
        } else null
        stream?.let { streamCache[id] = it }

        return Song(
            id = id,
            title = unescapeHtml(rawName),
            artists = unescapeHtml(item.optString("primary_artists").ifEmpty { "Unknown Artist" }),
            album = unescapeHtml(item.optString("album").ifEmpty { "Unknown Album" }),
            year = item.optString("year"),
            language = item.optString("language"),
            imageUrl = image,
            albumId = item.optString("albumid"),
            duration = item.optString("duration"),
            encryptedMediaUrl = encrypted,
            mediaPreviewUrl = stream ?: item.optString("media_preview_url"),
            permaUrl = item.optString("perma_url")
        )
    }

    private fun getHighQualityImage(url: String): String =
        url.replace("150x150", "500x500").replace("50x50", "500x500")

    private fun unescapeHtml(text: String): String = text
        .replace("&quot;", "\"")
        .replace("&amp;", "&")
        .replace("&#039;", "'")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
}
