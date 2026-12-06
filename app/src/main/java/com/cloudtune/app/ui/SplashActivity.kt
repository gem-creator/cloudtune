package com.cloudtune.app.ui

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.cloudtune.app.R

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val halo = findViewById<View>(R.id.halo)
        val haloInner = findViewById<View>(R.id.halo_inner)
        val logo = findViewById<ImageView>(R.id.splash_logo)
        val title = findViewById<TextView>(R.id.splash_title)
        val tagline = findViewById<TextView>(R.id.splash_tagline)

        halo.alpha = 0f
        halo.scaleX = 0.5f
        halo.scaleY = 0.5f
        haloInner.alpha = 0f
        logo.alpha = 0f
        logo.scaleX = 0.2f
        logo.scaleY = 0.2f
        logo.rotation = -25f
        title.alpha = 0f
        title.translationY = 30f
        tagline.alpha = 0f

        // Halo fade + pop
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(halo, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(halo, "scaleX", 0.5f, 1f),
                ObjectAnimator.ofFloat(halo, "scaleY", 0.5f, 1f),
                ObjectAnimator.ofFloat(haloInner, "alpha", 0f, 1f)
            )
            duration = 600
            interpolator = DecelerateInterpolator()
            start()
        }

        // Logo spring-in
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(logo, "scaleX", 0.2f, 1f),
                ObjectAnimator.ofFloat(logo, "scaleY", 0.2f, 1f),
                ObjectAnimator.ofFloat(logo, "rotation", -25f, 0f)
            )
            duration = 950
            startDelay = 150
            interpolator = OvershootInterpolator(1.4f)
            start()
        }

        // Gentle infinite pulse
        ObjectAnimator.ofFloat(haloInner, "scaleX", 1f, 1.12f).apply {
            duration = 900
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            startDelay = 700
            start()
        }
        ObjectAnimator.ofFloat(haloInner, "scaleY", 1f, 1.12f).apply {
            duration = 900
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            startDelay = 700
            start()
        }

        // Title + tagline reveal
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(title, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(title, "translationY", 30f, 0f),
                ObjectAnimator.ofFloat(tagline, "alpha", 0f, 1f)
            )
            duration = 700
            startDelay = 500
            interpolator = DecelerateInterpolator()
            start()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2800)
    }
}
