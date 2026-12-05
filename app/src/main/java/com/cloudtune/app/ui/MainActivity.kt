package com.cloudtune.app.ui

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.cloudtune.app.R
import com.cloudtune.app.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, HomeFragment.newInstance())
            .commit()

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> showFragment(HomeFragment.newInstance())
                R.id.nav_search -> showFragment(SearchFragment.newInstance())
                R.id.nav_player -> showFragment(PlayerFragment.newInstance())
                R.id.nav_downloads -> showFragment(DownloadsFragment.newInstance())
                else -> false
            }
        }

        binding.nowPlayingBar.setOnClickListener {
            showFragment(PlayerFragment.newInstance())
            binding.bottomNav.selectedItemId = R.id.nav_player
        }
    }

    private fun showFragment(fragment: androidx.fragment.app.Fragment): Boolean {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = super.onOptionsItemSelected(item)
}
