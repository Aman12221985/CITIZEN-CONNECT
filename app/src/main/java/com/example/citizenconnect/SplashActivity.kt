package com.example.smartcitizenconnect

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartcitizenconnect.databinding.ActivitySplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val splashTimeOut: Long = 2000 // 2 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hide status bar and navigation bar for full-screen experience (after setContentView)
        hideSystemUI()

        // Start animations
        startAnimations()

        // Navigate to MainActivity after delay using lifecycleScope (modern approach)
        lifecycleScope.launch {
            delay(splashTimeOut)
            navigateToMainActivity()
        }
        
        /* Alternative using Handler (also works):
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToMainActivity()
        }, splashTimeOut)
        */
    }

    private fun hideSystemUI() {
        // For API 30+ (Android 11+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let { controller ->
                controller.hide(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            // For older Android versions
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    )
            
            // Ensure the layout is full-screen
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        }
    }

    private fun startAnimations() {
        // Load animation
        val fadeInScaleAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in_scale)

        // Apply animation to all views
        binding.appIcon.startAnimation(fadeInScaleAnimation)
        binding.appName.startAnimation(fadeInScaleAnimation)
        binding.tagline.startAnimation(fadeInScaleAnimation)
        binding.progressBar.startAnimation(fadeInScaleAnimation)
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        
        // Add smooth transition animation
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        
        // Finish splash activity so user can't go back to it
        finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Disable back button on splash screen
        // Do nothing - prevents user from going back during splash
    }
}
