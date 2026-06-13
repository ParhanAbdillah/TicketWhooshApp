package com.han.whoosh.ui.auth

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import com.han.whoosh.R

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private val splashDelay: Long = 3000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Make it full screen
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)

        val imgLogo = findViewById<ImageView>(R.id.img_logo)
        val txtAppName = findViewById<TextView>(R.id.txt_app_name)
        val txtSubtitle = findViewById<TextView>(R.id.txt_subtitle)
        val progressLoading = findViewById<ProgressBar>(R.id.progress_loading)
        val txtFooterHint = findViewById<TextView>(R.id.txt_footer_hint)
        val txtCopyright = findViewById<TextView>(R.id.txt_copyright)

        // Set initial alpha to 0 for views to be animated
        imgLogo.alpha = 0f
        txtAppName.alpha = 0f
        txtSubtitle.alpha = 0f
        progressLoading.alpha = 0f
        txtFooterHint.alpha = 0f
        txtCopyright.alpha = 0f

        // Logo Animation (Fade in & Slide up)
        val logoAlpha = ObjectAnimator.ofFloat(imgLogo, View.ALPHA, 0f, 1f)
        val logoTranslationY = ObjectAnimator.ofFloat(imgLogo, View.TRANSLATION_Y, 100f, 0f)
        
        val logoAnim = AnimatorSet().apply {
            playTogether(logoAlpha, logoTranslationY)
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
        }

        // Title Animation
        val titleAlpha = ObjectAnimator.ofFloat(txtAppName, View.ALPHA, 0f, 1f)
        val titleTranslationY = ObjectAnimator.ofFloat(txtAppName, View.TRANSLATION_Y, 50f, 0f)
        
        val titleAnim = AnimatorSet().apply {
            playTogether(titleAlpha, titleTranslationY)
            duration = 800
            interpolator = AccelerateDecelerateInterpolator()
        }

        // Subtitle Animation
        val subtitleAlpha = ObjectAnimator.ofFloat(txtSubtitle, View.ALPHA, 0f, 1f)
        val subtitleTranslationY = ObjectAnimator.ofFloat(txtSubtitle, View.TRANSLATION_Y, 50f, 0f)
        
        val subtitleAnim = AnimatorSet().apply {
            playTogether(subtitleAlpha, subtitleTranslationY)
            duration = 800
            interpolator = AccelerateDecelerateInterpolator()
        }

        // Progress Bar and Footer Animation (Fade In)
        val progressAlpha = ObjectAnimator.ofFloat(progressLoading, View.ALPHA, 0f, 1f)
        val footerHintAlpha = ObjectAnimator.ofFloat(txtFooterHint, View.ALPHA, 0f, 1f)
        val copyrightAlpha = ObjectAnimator.ofFloat(txtCopyright, View.ALPHA, 0f, 1f)

        val bottomAnim = AnimatorSet().apply {
            playTogether(progressAlpha, footerHintAlpha, copyrightAlpha)
            duration = 1000
        }

        // Play sequentially
        AnimatorSet().apply {
            playSequentially(logoAnim, titleAnim, subtitleAnim, bottomAnim)
            start()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            navigateToNextScreen()
        }, splashDelay)
    }

    private fun navigateToNextScreen() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
