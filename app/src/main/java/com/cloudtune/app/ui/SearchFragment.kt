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
    private val repository = MusicRepository(requireContext())
    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentAdapter: SongsAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tilSearch.setEndIconOnClickListener {
            performSearch(binding.etSearch.text?.toString())
        }

        binding.etSearch.setOnEditorActionListener(TextView.OnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(binding.etSearch.text?.toString())
                true
            } else false
        })

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.tvEmpty.visibility = View.GONE
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        currentAdapter = SongsAdapter(emptyList(), { song -> openPlayer(song) }, requireContext())
        binding.rvResults.adapter = currentAdapter
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) return
        binding.tvEmpty.visibility = View.GONE
        currentAdapter = SongsAdapter(emptyList(), { song -> openPlayer(song) }, requireContext())
        binding.rvResults.adapter = currentAdapter

        repository.searchAsync(query) { results ->
            mainHandler.post {
                if (results.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                }
                currentAdapter = SongsAdapter(results, { song -> openPlayer(song) }, requireContext())
                binding.rvResults.adapter = currentAdapter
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
