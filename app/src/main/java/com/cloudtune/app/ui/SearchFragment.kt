package com.cloudtune.app.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.cloudtune.app.R
import com.cloudtune.app.databinding.FragmentSearchBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.network.MusicRepository

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private val repository by lazy { MusicRepository(requireContext()) }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val recent = mutableListOf("chubina", "bollywood hits", "lofi chill", "habibi", "romantic songs")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvEmpty.visibility = View.GONE
        showRecent()

        binding.etSearch.setOnEditorActionListener(TextView.OnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                performSearch(binding.etSearch.text?.toString() ?: "")
                true
            } else {
                false
            }
        })

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.isNullOrBlank()) showRecent()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.tvClear.setOnClickListener {
            recent.clear()
            showRecent()
        }
    }

    private fun showRecent() {
        if (_binding == null) return
        binding.tvSection.text = "Recent Searches"
        binding.rvResults.adapter = RecentSearchAdapter(recent) { query ->
            binding.etSearch.setText(query)
            performSearch(query)
        }
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) return
        if (!recent.contains(query)) recent.add(0, query)
        binding.tvSection.text = "Results for \"$query\""

        repository.searchAsync(query) { results ->
            mainHandler.post {
                if (results.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.rvResults.adapter = SongsAdapter(emptyList(), { _, _: Song -> }, requireContext())
                } else {
                    binding.tvEmpty.visibility = View.GONE
                    binding.rvResults.adapter = SongsAdapter(results, { pos, it ->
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
}
