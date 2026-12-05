package com.cloudtune.app.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.cloudtune.app.R
import com.cloudtune.app.databinding.FragmentPlayerBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.player.DownloadManager
import com.cloudtune.app.player.MediaPlaybackService
import com.cloudtune.app.player.PlayerManager
import com.cloudtune.app.utils.App
import coil3.Coil

class PlayerFragment : Fragment() {
    private var _binding: FragmentPlayerBinding? = null
    private val binding get() = _binding!!
    private val player = PlayerManager.get(requireContext())
    private val downloader = DownloadManager(requireContext())
    private val mainHandler = Handler(Looper.getMainLooper())
    private var updateRunnable: Runnable? = null
    private var currentSong: Song? = null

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
        binding.btnPrev.setOnClickListener { /* prev handled by queue */ }
        binding.btnNext.setOnClickListener { /* next handled by queue */ }
        binding.btnDownload.setOnClickListener { toggleDownload() }
        binding.btnShare.setOnClickListener { shareSong() }
        binding.btnMore.setOnClickListener { /* more options */ }

        binding.pbProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) player.seekTo((progress * player.duration() / 1000).coerceAtLeast(0))
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })

        player.onStateChange = { state ->
            mainHandler.post { updatePlayButton() }
        }
        updatePlayButton()
        startProgressUpdates()
    }

    private fun bindSong(song: Song?) {
        if (song == null) return
        binding.tvTitle.text = song.title
        binding.tvArtist.text = song.artists
        binding.tvAlbum.text = song.album
        Coil.with(requireContext())
            .load(song.imageUrl.ifEmpty { "https://via.placeholder.com/300" })
            .placeholder(R.drawable.ic_cover_placeholder)
            .into(binding.ivArt)

        val mins = song.duration.toIntOrNull() ?: 0
        binding.tvDuration.text = "${mins / 60}:${mins % 60}".let { if (it == "0:0") "3:45" else it }

        val already = downloader.isLocalFilePresent(song)
        binding.btnDownload.setImageResource(
            if (already) R.drawable.ic_delete else R.drawable.ic_download
        )

        player.play(song)
        // start foreground service for background playback
        requireContext().startService(
            android.content.Intent(requireContext(), MediaPlaybackService::class.java)
                .setAction(MediaPlaybackService.ACTION_PLAY_PAUSE)
        )
    }

    private fun togglePlay() {
        if (player.isPlaying()) player.pause() else player.resume()
        updatePlayButton()
    }

    private fun updatePlayButton() {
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
                    binding.btnDownload.setImageResource(R.drawable.ic_delete)
                }
            })
        }
    }

    private fun shareSong() {
        val song = currentSong ?: return
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_SUBJECT, song.title)
            putExtra(android.content.Intent.EXTRA_TEXT, "${song.title} by ${song.artists}\n${song.permaUrl}")
        }
        startActivity(Intent.createChooser(intent, "Share"))
    }

    private fun startProgressUpdates() {
        updateRunnable = object : Runnable {
            override fun run() {
                val pos = player.currentPosition()
                val dur = player.duration()
                if (dur > 0) {
                    binding.pbProgress.progress = ((pos * 1000) / dur).coerceIn(0, 1000)
                    binding.tvCurrent.text = formatTime(pos)
                }
                mainHandler.postDelayed(this, 1000)
            }
        }
        mainHandler.post(updateRunnable!!)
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
        startProgressUpdates()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mainHandler.removeCallbacks(updateRunnable)
        _binding = null
    }

    companion object {
        fun newInstance(song: Song? = null): PlayerFragment {
            val frag = PlayerFragment()
            val args = Bundle()
            args.putParcelable("song", song)
            frag.arguments = args
            return frag
        }
    }
}
