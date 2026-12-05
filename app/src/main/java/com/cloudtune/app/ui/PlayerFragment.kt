package com.cloudtune.app.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.cloudtune.app.R
import com.cloudtune.app.databinding.FragmentPlayerBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.player.DownloadManager
import com.cloudtune.app.player.MediaPlaybackService
import com.cloudtune.app.player.PlayerManager
import com.cloudtune.app.utils.ImageLoader

class PlayerFragment : Fragment() {
    private var _binding: FragmentPlayerBinding? = null
    private val binding get() = _binding!!
    private val player by lazy { PlayerManager.get(requireContext()) }
    private val downloader by lazy { DownloadManager(requireContext()) }
    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentSong: Song? = null

    private val updateRunnable = object : Runnable {
        override fun run() {
            if (_binding != null) {
                val pos = player.currentPosition()
                val dur = player.duration()
                if (dur > 0) {
                    binding.pbProgress.progress = ((pos * 1000) / dur).coerceIn(0, 1000).toInt()
                    binding.tvCurrent.text = formatTime(pos)
                }
            }
            mainHandler.postDelayed(this, 1000)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlayerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val song = arguments?.getParcelable<Song>("song")
        currentSong = song
        bindSong(song)

        binding.btnPlayPause.setOnClickListener { togglePlay() }
        binding.btnDownload.setOnClickListener { toggleDownload() }
        binding.btnShare.setOnClickListener { shareSong() }

        player.onStateChange = { mainHandler.post { updatePlayButton() } }
        updatePlayButton()
        mainHandler.post(updateRunnable)
    }

    private fun bindSong(song: Song?) {
        if (song == null) return
        binding.tvTitle.text = song.title
        binding.tvArtist.text = song.artists
        binding.tvAlbum.text = song.album
        ImageLoader.load(song.imageUrl, binding.ivArt, R.drawable.ic_cover_placeholder)

        val seconds = song.duration.toLongOrNull() ?: 0L
        binding.tvDuration.text = formatTime(seconds * 1000)

        binding.btnDownload.setImageResource(
            if (downloader.isLocalFilePresent(song)) R.drawable.ic_delete else R.drawable.ic_download
        )

        player.play(song)
        requireContext().startService(
            Intent(requireContext(), MediaPlaybackService::class.java)
                .setAction(MediaPlaybackService.ACTION_PLAY_PAUSE)
        )
    }

    private fun togglePlay() {
        if (player.isPlaying()) player.pause() else player.resume()
        updatePlayButton()
    }

    private fun updatePlayButton() {
        if (_binding == null) return
        binding.btnPlayPause.setImageResource(
            if (player.isPlaying()) R.drawable.ic_pause else R.drawable.ic_play
        )
        binding.tvStatus.text = if (player.isPlaying()) "Streaming from JioSaavn" else "Paused"
    }

    private fun toggleDownload() {
        val song = currentSong ?: return
        if (downloader.isLocalFilePresent(song)) {
            downloader.delete(song)
            binding.btnDownload.setImageResource(R.drawable.ic_download)
        } else {
            downloader.download(song, { }, { path ->
                mainHandler.post {
                    if (path != null) binding.btnDownload.setImageResource(R.drawable.ic_delete)
                }
            })
        }
    }

    private fun shareSong() {
        val song = currentSong ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, song.title)
            putExtra(Intent.EXTRA_TEXT, "${song.title} by ${song.artists}\n${song.permaUrl}")
        }
        startActivity(Intent.createChooser(intent, "Share"))
    }

    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        return "${totalSeconds / 60}:${String.format("%02d", totalSeconds % 60)}"
    }

    override fun onPause() {
        super.onPause()
        mainHandler.removeCallbacks(updateRunnable)
    }

    override fun onResume() {
        super.onResume()
        updatePlayButton()
        mainHandler.post(updateRunnable)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mainHandler.removeCallbacks(updateRunnable)
        _binding = null
    }

    companion object {
        fun newInstance(song: Song? = null): PlayerFragment {
            val fragment = PlayerFragment()
            val args = Bundle()
            args.putParcelable("song", song)
            fragment.arguments = args
            return fragment
        }
    }
}
