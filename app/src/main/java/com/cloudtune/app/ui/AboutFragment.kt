package com.cloudtune.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.cloudtune.app.databinding.FragmentAboutBinding

class AboutFragment : Fragment() {
    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Developer info
        binding.tvDevName.text = "CloudTune Creator"
        binding.tvDevRole.text = "Lead Developer"
        binding.tvDevBio.text = "Building free music streaming apps for Android. CloudTune streams millions of songs via JioSaavn with offline downloads."
        binding.tvCommits.text = "3904 Commits"
        binding.tvRepos.text = "181 Repos"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
