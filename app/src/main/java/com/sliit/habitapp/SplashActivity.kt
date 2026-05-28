package com.sliit.habitapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView
import android.widget.TextView

class SplashActivity : AppCompatActivity() {
    
    private lateinit var logo: ImageView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        
        initViews()
        
        // Hide action bar
        supportActionBar?.hide()
        
        // Animate logo
        animateLogo()
        
        // Navigate to main activity after delay
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToMain()
        }, 3000) // 3 seconds delay
    }
    
    private fun initViews() {
        logo = findViewById(R.id.logo)
    }
    
    private fun animateLogo() {
        // Enhanced logo animation with rotation and glow effect
        logo.alpha = 0f
        logo.scaleX = 0.5f
        logo.scaleY = 0.5f
        logo.rotation = -180f
        
        logo.animate()
            .alpha(1f)
            .scaleX(1.1f)
            .scaleY(1.1f)
            .rotation(0f)
            .setDuration(1500L)
            .withEndAction {
                logo.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(500L)
                    .start()
            }
            .start()
    }
    
    private fun navigateToMain() {
        // Check if user has completed onboarding
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val hasCompletedOnboarding = prefs.getBoolean("onboarding_completed", false)
        
        // Check if user is authenticated using UserManager
        val isAuthenticated = UserManager.isLoggedIn(this)
        
        val intent = when {
            !hasCompletedOnboarding -> Intent(this, OnboardingActivity::class.java)
            !isAuthenticated -> Intent(this, LoginActivity::class.java)
            else -> Intent(this, MainActivity::class.java)
        }
        
        startActivity(intent)
        finish()
    }
}
