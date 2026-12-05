package com.cloudtune.app.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

object ImageLoader {
    private val cache = HashMap<String, Bitmap>()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun load(url: String, into: ImageView, placeholder: Int) {
        into.setImageResource(placeholder)
        if (url.isBlank()) return
        val cached = cache[url]
        if (cached != null) {
            into.setImageBitmap(cached)
            return
        }
        thread(isDaemon = true) {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                val bitmap = BitmapFactory.decodeStream(connection.inputStream)
                connection.disconnect()
                if (bitmap != null) {
                    cache[url] = bitmap
                    mainHandler.post { into.setImageBitmap(bitmap) }
                }
            } catch (_: Exception) {
                // Keep the placeholder on failure
            }
        }
    }
}
