package com.cloudtune.app.player

import android.content.Context
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import androidx.media3.common.AudioAttributes
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.cloudtune.app.model.Song

class PlayerManager private constructor(private val context: Context) {
    private val appContext = context.applicationContext

    private val player: ExoPlayer by lazy {
        ExoPlayer.Builder(appContext).build().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                    .build(),
                false
            )
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    onStateChange?.invoke(state)
                }
            })
        }
    }

    var onStateChange: ((Int) -> Unit)? = null
    var currentSong: Song? = null
    var onError: ((String) -> Unit)? = null

    fun play(song: Song) {
        currentSong = song
        val url = if (song.localPath.isNotBlank()) {
            android.net.Uri.fromFile(java.io.File(song.localPath)).toString()
        } else {
            song.mediaPreviewUrl.ifEmpty { song.encryptedMediaUrl }
        }
        if (url.isEmpty()) {
            onError?.invoke("No stream URL available")
            return
        }
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.play()
        requestAudioFocus()
    }

    fun pause() {
        player.pause()
    }

    fun resume() {
        player.play()
    }

    fun isPlaying(): Boolean = player.isPlaying

    fun seekTo(pos: Long) {
        player.seekTo(pos)
    }

    fun duration(): Long = player.duration

    fun currentPosition(): Long = player.currentPosition

    fun release() {
        player.release()
        abandonAudioFocus()
    }

    private fun requestAudioFocus() {
        val am = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .build()
            am.requestAudioFocus(request)
        } else {
            am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        }
    }

    private fun abandonAudioFocus() {
        val am = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.abandonAudioFocus(null)
    }

    companion object {
        @Volatile
        private var instance: PlayerManager? = null

        fun get(context: Context): PlayerManager {
            return instance ?: synchronized(this) {
                instance ?: PlayerManager(context).also { instance = it }
            }
        }
    }
}
