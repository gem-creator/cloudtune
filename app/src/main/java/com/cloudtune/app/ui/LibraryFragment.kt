package com.cloudtune.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.cloudtune.app.R
import com.cloudtune.app.databinding.FragmentLibraryBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.player.DownloadManager

class LibraryFragment : Fragment() {
    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!
    private val downloader by lazy { DownloadManager(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnSettings.setOnClickListener { openFragment(SettingsFragment()) }
        binding.cardLocal.setOnClickListener { refresh() }
        refresh()
    }

    private fun refresh() {
        if (_binding == null) return
        val songs = downloader.downloadedSongs()
        binding.tvPlaylistCount.text = "${songs.size} playlists"
        binding.rvDownloads.adapter = SongsAdapter(songs, { pos, it ->
            openPlayerWithQueue(it, songs, pos)
        }, requireContext())
        binding.tvEmptyDownloads.visibility = if (songs.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openPlayerWithQueue(song: Song, allSongs: List<Song>, clickedPos: Int) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, PlayerFragment.newInstance(song, allSongs, clickedPos))
            .addToBackStack(null)
            .commit()
    }

    private fun openFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) refresh()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
