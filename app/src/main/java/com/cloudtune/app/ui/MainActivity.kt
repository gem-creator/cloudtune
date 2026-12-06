package com.cloudtune.app.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.cloudtune.app.R
import com.cloudtune.app.databinding.ActivityMainBinding
import com.cloudtune.app.player.MediaPlaybackService
import com.cloudtune.app.player.PlayerManager

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val player by lazy { PlayerManager.get(this) }
    private val mainHandler = Handler(Looper.getMainLooper())

    private val updateMini = object : Runnable {
        override fun run() {
            val song = player.currentSong
            binding.miniPlayer.miniTitle.text = song?.title ?: getString(R.string.app_name)
            binding.miniPlayer.miniSubtitle.text = song?.artists ?: "Tap to play a song"
            binding.miniPlayer.miniArtPlay.visibility =
                if (player.isPlaying()) View.GONE else View.VISIBLE
            mainHandler.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showFragment(HomeFragment(), false)

        binding.navHome.setOnClickListener { selectTab(HomeFragment(), binding.navHome) }
        binding.navSearch.setOnClickListener { selectTab(SearchFragment(), binding.navSearch) }
        binding.navDiscover.setOnClickListener { selectTab(DiscoverFragment(), binding.navDiscover) }
        binding.navLibrary.setOnClickListener { selectTab(LibraryFragment(), binding.navLibrary) }

        binding.miniPlayer.root.setOnClickListener {
            showFragment(PlayerFragment.newInstance(player.currentSong))
        }
        binding.miniPlayer.miniPlay.setOnClickListener {
            if (player.isPlaying()) {
                player.pause()
            } else {
                if (player.currentSong != null) {
                    player.resume()
                } else {
                    showFragment(PlayerFragment.newInstance(null))
                }
            }
            startService(Intent(this, MediaPlaybackService::class.java))
        }

        setActive(binding.navHome)
        mainHandler.post(updateMini)
    }

    private fun selectTab(fragment: androidx.fragment.app.Fragment, button: ImageButton) {
        showFragment(fragment, true)
        setActive(button)
    }

    private fun setActive(active: ImageButton) {
        val buttons = listOf(binding.navHome, binding.navSearch, binding.navDiscover, binding.navLibrary)
        buttons.forEach { btn ->
            if (btn === active) {
                btn.background = ContextCompat.getDrawable(this, R.drawable.circle_dark)
                btn.setColorFilter(ContextCompat.getColor(this, R.color.accent_orange))
            } else {
                btn.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                btn.setColorFilter(ContextCompat.getColor(this, android.R.color.white))
            }
        }
    }

    private fun showFragment(fragment: androidx.fragment.app.Fragment, addToBackStack: Boolean = false) {
        val transaction = supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
        if (addToBackStack) transaction.addToBackStack(null)
        transaction.commit()
    }

    override fun onResume() {
        super.onResume()
        mainHandler.post(updateMini)
    }

    override fun onPause() {
        super.onPause()
        mainHandler.removeCallbacks(updateMini)
    }
}
