package com.cloudtune.app.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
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
            if (_binding != null && currentSong != null) {
                val pos = player.currentPosition()
                val dur = player.duration()
                if (dur > 0) {
                    binding.pbProgress.progress = ((pos * 1000) / dur).coerceIn(0, 1000).toInt()
                }
                binding.tvCurrent.text = formatTime(pos)
                binding.tvDuration.text = formatTime(dur)
            }
            mainHandler.postDelayed(this, 500)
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
        binding.btnPrev.setOnClickListener { /* queue previous */ }
        binding.btnNext.setOnClickListener { /* queue next */ }
        binding.btnHeart.setOnClickListener { toggleLike() }
        binding.btnDownload.setOnClickListener { toggleDownload() }
        binding.btnShare.setOnClickListener { shareSong() }
        binding.btnMore.setOnClickListener { /* more options */ }

        binding.pbProgress.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser && currentSong != null) {
                    player.seekTo((progress * player.duration() / 1000).coerceAtLeast(0))
                }
            }
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar) {}
        })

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

        val secs = song.duration.toLongOrNull() ?: 0L
        binding.tvDuration.text = formatTime(secs * 1000)

        val already = downloader.isLocalFilePresent(song)
        binding.btnDownload.setImageResource(
            if (already) R.drawable.ic_delete else R.drawable.ic_download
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
    }

    private fun toggleLike() {
        val song = currentSong ?: return
        // toggle download as like
        if (downloader.isLocalFilePresent(song)) {
            downloader.delete(song)
            binding.btnHeart.setImageResource(R.drawable.ic_heart)
            binding.btnHeart.setImageTintList(null)
            binding.btnHeart.setColorFilter(android.graphics.Color.parseColor("#A8B5B8"))
            Toast.makeText(requireContext(), "Removed from liked", Toast.LENGTH_SHORT).show()
        } else {
            downloader.download(song, { }, { path ->
                mainHandler.post {
                    binding.btnHeart.setColorFilter(android.graphics.Color.parseColor("#FF8A80"))
                    Toast.makeText(requireContext(), "Liked", Toast.LENGTH_SHORT).show()
                }
            })
        }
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
