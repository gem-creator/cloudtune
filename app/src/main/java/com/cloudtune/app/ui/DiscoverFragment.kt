package com.cloudtune.app.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.cloudtune.app.R
import com.cloudtune.app.databinding.FragmentDiscoverBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.network.MusicRepository

class DiscoverFragment : Fragment() {
    private var _binding: FragmentDiscoverBinding? = null
    private val binding get() = _binding!!
    private val repository by lazy { MusicRepository(requireContext()) }
    private val mainHandler = Handler(Looper.getMainLooper())
    private var songs: List<Song> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiscoverBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvDiscoverEmpty.visibility = View.VISIBLE
        binding.tvDiscoverEmpty.text = "Loading recommendations…"
        load()
    }

    private fun load() {
        val queries = listOf("trending songs", "chill hits", "party songs", "romantic")
        tryQueries(queries, 0)
    }

    private fun tryQueries(queries: List<String>, index: Int) {
        if (index >= queries.size) {
            mainHandler.post {
                binding.tvDiscoverEmpty.text = "Could not load recommendations."
            }
            return
        }
        repository.searchAsync(queries[index]) { results ->
            if (results.isNotEmpty()) {
                mainHandler.post { show(results) }
            } else tryQueries(queries, index + 1)
        }
    }

    private fun show(results: List<Song>) {
        if (_binding == null) return
        songs = results
        binding.tvDiscoverEmpty.visibility = View.GONE
        binding.rvKeepListening.adapter = SongsCardAdapter(results.shuffled(), { openPlayer(it) }, requireContext())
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
