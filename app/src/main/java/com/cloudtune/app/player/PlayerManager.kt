package com.cloudtune.app.player

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import androidx.media3.common.AudioAttributes
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.cloudtune.app.model.Song
import java.util.concurrent.CopyOnWriteArrayList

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
                override fun onPlaybackParametersChanged(parameters: androidx.media3.common.PlaybackParameters) {
                    // no-op
                }
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    onStateChange?.invoke(if (isPlaying) Player.STATE_READY else Player.STATE_READY)
                }
            })
        }
    }

    var onStateChange: ((Int) -> Unit)? = null
    var currentSong: Song? = null
    var onError: ((String) -> Unit)? = null
    val queue: CopyOnWriteArrayList<Song> = CopyOnWriteArrayList()
    var currentIndex: Int = -1

    fun setQueue(songs: List<Song>, startIndex: Int = 0) {
        queue.clear()
        queue.addAll(songs)
        currentIndex = startIndex.coerceIn(0, queue.size - 1)
        if (queue.isNotEmpty()) {
            currentSong = queue[currentIndex]
            play(currentSong!!)
        }
    }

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

    fun playCurrent() {
        currentSong?.let { play(it) }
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

    fun next() {
        if (queue.isEmpty()) return
        currentIndex = (currentIndex + 1) % queue.size
        currentSong = queue[currentIndex]
        play(currentSong!!)
    }

    fun previous() {
        if (queue.isEmpty()) return
        currentIndex = (currentIndex - 1 + queue.size) % queue.size
        currentSong = queue[currentIndex]
        play(currentSong!!)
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
        @Volatile private var instance: PlayerManager? = null
        fun get(context: Context): PlayerManager {
            return instance ?: synchronized(this) {
                instance ?: PlayerManager(context).also { instance = it }
            }
        }
    }
}
