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
import com.cloudtune.app.databinding.FragmentHomeBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.network.MusicRepository
import com.cloudtune.app.player.MediaPlaybackService

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val repository by lazy { MusicRepository(requireContext()) }
    private val mainHandler = Handler(Looper.getMainLooper())
    private var allSongs: List<Song> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvHomeEmpty.visibility = View.VISIBLE
        binding.tvHomeEmpty.text = "Loading songs…"

        binding.btnRadioPlay.setOnClickListener {
            if (allSongs.isNotEmpty()) {
                openPlayer(allSongs.random())
            } else {
                loadSongs()
            }
        }

        loadSongs()
    }

    private fun loadSongs() {
        val queries = listOf("bollywood hits", "pop songs", "hindi songs", "music", "love")
        tryQueries(queries, 0)
    }

    private fun tryQueries(queries: List<String>, index: Int) {
        if (index >= queries.size) {
            mainHandler.post {
                binding.tvHomeEmpty.visibility = View.VISIBLE
                binding.tvHomeEmpty.text = "Could not load songs. Check your internet connection and try again."
            }
            return
        }
        repository.searchAsync(queries[index]) { results ->
            if (results.isNotEmpty()) {
                mainHandler.post { showSongs(results) }
            } else {
                tryQueries(queries, index + 1)
            }
        }
    }

    private fun showSongs(songs: List<Song>) {
        if (_binding == null) return
        allSongs = songs
        binding.tvHomeEmpty.visibility = View.GONE

        val shuffled = songs.shuffled()
        binding.rvQuickPicks.adapter = SongsCardAdapter(shuffled, { openPlayer(it) }, requireContext())
        binding.rvDiscover.adapter = SongsCardAdapter(shuffled.reversed(), { openPlayer(it) }, requireContext())
    }

    private fun openPlayer(song: Song) {
        val fragment = PlayerFragment.newInstance(song)
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
