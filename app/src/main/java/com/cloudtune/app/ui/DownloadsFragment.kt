package com.cloudtune.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.cloudtune.app.R
import com.cloudtune.app.databinding.FragmentDownloadsBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.player.DownloadManager

class DownloadsFragment : Fragment() {
    private var _binding: FragmentDownloadsBinding? = null
    private val binding get() = _binding!!
    private val downloader by lazy { DownloadManager(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDownloadsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        refresh()
    }

    private fun refresh() {
        val songs = downloader.downloadedSongs()
        binding.rvDownloads.adapter = SongsAdapter(songs, { pos, it ->
            openPlayerWithQueue(it, songs, pos)
        }, requireContext())
        binding.tvEmptyDownloads.visibility = if (songs.isEmpty()) View.VISIBLE else View.GONE
        binding.tvEmptyDownloadsSub.visibility = binding.tvEmptyDownloads.visibility
    }

    private fun openPlayerWithQueue(song: Song, allSongs: List<Song>, clickedPos: Int) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, PlayerFragment.newInstance(song, allSongs, clickedPos))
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
