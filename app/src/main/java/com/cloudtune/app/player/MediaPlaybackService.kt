package com.cloudtune.app.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.cloudtune.app.R
import com.cloudtune.app.ui.MainActivity

class MediaPlaybackService : Service() {
    private lateinit var player: PlayerManager

    override fun onCreate() {
        super.onCreate()
        player = PlayerManager.get(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> {
                if (player.isPlaying()) player.pause() else player.resume()
            }
            ACTION_STOP -> stopSelf()
        }
        startForeground(NOTIFICATION_ID, buildNotification())
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        player.pause()
        stopForeground(true)
    }

    private fun buildNotification(): Notification {
        val playPending = PendingIntent.getService(
            this, 0,
            Intent(this, MediaPlaybackService::class.java).setAction(ACTION_PLAY_PAUSE),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopPending = PendingIntent.getService(
            this, 0,
            Intent(this, MediaPlaybackService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        val openPending = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "CloudTune Playback", NotificationManager.IMPORTANCE_LOW
            )
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_play)
            .setContentTitle(player.currentSong?.title ?: getString(R.string.app_name))
            .setContentText(player.currentSong?.artists ?: "")
            .setContentIntent(openPending)
            .addAction(
                NotificationCompat.Action(
                    R.drawable.ic_play,
                    if (player.isPlaying()) "Pause" else "Play",
                    playPending
                )
            )
            .addAction(NotificationCompat.Action(R.drawable.ic_delete, "Stop", stopPending))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "cloudtune_playback"

        const val ACTION_PLAY_PAUSE = "com.cloudtune.app.action.PLAY_PAUSE"
        const val ACTION_STOP = "com.cloudtune.app.action.STOP"
    }
}
