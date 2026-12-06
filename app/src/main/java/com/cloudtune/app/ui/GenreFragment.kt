package com.cloudtune.app.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.cloudtune.app.R
import com.cloudtune.app.databinding.FragmentGenreBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.network.MusicRepository

class GenreFragment : Fragment() {
    private var _binding: FragmentGenreBinding? = null
    private val binding get() = _binding!!
    private val repository by lazy { MusicRepository(requireContext()) }
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGenreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = arguments ?: Bundle()
        val title = args.getString("title", "Genre")
        val query = args.getString("query", "")
        binding.tvGenreTitle.text = title

        binding.btnBack.setOnClickListener { requireActivity().onBackPressed() }

        repository.searchAsync(query) { results ->
            mainHandler.post {
                binding.tvGenreCount.text = "${results.size} songs found"
                if (results.isEmpty()) {
                    binding.tvGenreEmpty.visibility = View.VISIBLE
                } else {
                    binding.tvGenreEmpty.visibility = View.GONE
                    binding.rvGenre.adapter = SongsAdapter(results, { pos, it ->
                        openPlayerWithQueue(it, results, pos)
                    }, requireContext())
                }
            }
        }
    }

    private fun openPlayerWithQueue(song: Song, allSongs: List<Song>, clickedPos: Int) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, PlayerFragment.newInstance(song, allSongs, clickedPos))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(title: String, query: String): GenreFragment {
            val frag = GenreFragment()
            val b = Bundle()
            b.putString("title", title)
            b.putString("query", query)
            frag.arguments = b
            return frag
        }
    }
}
