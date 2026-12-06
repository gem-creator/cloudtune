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
    private val repository by lazy { MusicRepository(requireContext()) }
    private val mainHandler = Handler(Looper.getMainLooper())
    private var trendingSongs: List<Song> = emptyList()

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
            if (trendingSongs.isNotEmpty()) {
                val idx = (Math.random() * trendingSongs.size).toInt().coerceIn(0, trendingSongs.size - 1)
                openPlayerWithQueue(trendingSongs[idx], trendingSongs, idx)
            }
        }

        binding.chipBollywood.setOnClickListener { openGenre("Bollywood", "bollywood hits") }
        binding.chipHindi.setOnClickListener { openGenre("Hindi", "hindi songs") }
        binding.chipPunjabi.setOnClickListener { openGenre("Punjabi", "punjabi songs") }
        binding.chipPop.setOnClickListener { openGenre("Pop", "pop songs") }
        binding.chipChill.setOnClickListener { openGenre("Chill", "chill songs") }
        binding.chipHiphop.setOnClickListener { openGenre("Hip-Hop", "hip hop songs") }

        repository.trendingAsync { results ->
            mainHandler.post {
                if (results.isNotEmpty()) showIn(binding.rvTrending, results)
            }
        }
        loadSection("bollywood hits", binding.rvBollywood)
        loadSection("hindi romantic songs", binding.rvHindi)
        loadSection("punjabi songs phonk", binding.rvPunjabi)
        loadSection("pop party songs", binding.rvPop)
        loadSection("chill lofi songs", binding.rvChill)

        mainHandler.postDelayed({
            if (_binding != null) binding.tvHomeEmpty.visibility = View.GONE
        }, 3000)
    }

    private fun loadSection(query: String, recyclerView: androidx.recyclerview.widget.RecyclerView) {
        repository.searchAsync(query) { results ->
            mainHandler.post {
                if (results.isNotEmpty() && _binding != null) showIn(recyclerView, results)
            }
        }
    }

    private fun showIn(recyclerView: androidx.recyclerview.widget.RecyclerView, songs: List<Song>) {
        recyclerView.adapter = SongsCardAdapter(songs, { pos, it ->
            openPlayerWithQueue(it, songs, pos)
        }, requireContext())
        if (recyclerView == binding.rvTrending) trendingSongs = songs
    }

    private fun openPlayerWithQueue(song: Song, allSongs: List<Song>, clickedPos: Int) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, PlayerFragment.newInstance(song, allSongs, clickedPos))
            .addToBackStack(null)
            .commit()
    }

    private fun openGenre(title: String, query: String) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, GenreFragment.newInstance(title, query))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
