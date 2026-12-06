package com.cloudtune.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.cloudtune.app.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvAbout.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(com.cloudtune.app.R.id.fragment_container, AboutFragment())
                .addToBackStack(null)
                .commit()
        }
        val msg = "Coming soon"
        binding.rowAppearance.setOnClickListener { Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show() }
        binding.rowDisplay.setOnClickListener { Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show() }
        binding.rowAccount.setOnClickListener { Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show() }
        binding.rowContent.setOnClickListener { Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show() }
        binding.rowLyrics.setOnClickListener { Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
