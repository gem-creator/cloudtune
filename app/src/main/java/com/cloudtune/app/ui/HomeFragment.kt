package com.cloudtune.app.ui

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

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val repository = MusicRepository(requireContext())
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val categories = resources.getStringArray(R.array.categories)
        binding.rvCategories.adapter = CategoriesAdapter(
            categories.toList(),
            { query -> loadSongs(query) },
            requireContext()
        )

        val hitsAdapter = SongsAdapter(emptyList(), { song -> openPlayer(song) }, requireContext())
        binding.rvHits.adapter = hitsAdapter
        binding.rvRecommended.adapter = SongsAdapter(emptyList(), { song -> openPlayer(song) }, requireContext())

        loadSongs("bollywood hits", hitsAdapter)
    }

    private fun loadSongs(query: String, adapter: SongsAdapter? = null) {
        repository.searchAsync(query) { results ->
            mainHandler.post {
                if (results.isNotEmpty() && adapter != null) {
                    // Rebuild adapter with new list
                    val newAdapter = SongsAdapter(results, { song -> openPlayer(song) }, requireContext())
                    binding.rvHits.adapter = newAdapter
                }
            }
        }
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
