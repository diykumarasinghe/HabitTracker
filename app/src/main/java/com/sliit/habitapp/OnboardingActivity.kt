package com.sliit.habitapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.sliit.habitapp.adapter.OnboardingAdapter
import com.sliit.habitapp.data.OnboardingPage

class OnboardingActivity : AppCompatActivity() {
    
    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var btnNext: MaterialButton
    private lateinit var btnSkip: MaterialButton
    
    private lateinit var onboardingAdapter: OnboardingAdapter
    private var currentPage = 0
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
        
        initViews()
        setupOnboardingPages()
        setupViewPager()
        setupClickListeners()
    }
    
    private fun initViews() {
        viewPager = findViewById(R.id.viewPager)
        tabLayout = findViewById(R.id.tabLayout)
        btnNext = findViewById(R.id.btnNext)
        btnSkip = findViewById(R.id.btnSkip)
    }
    
    private fun setupOnboardingPages() {
        val pages = listOf(
            OnboardingPage(
                title = "Welcome to WellnessTracker",
                description = "Start your journey to better health and wellness with our comprehensive tracking app.",
                iconRes = R.drawable.ic_wellness_3
            ),
            OnboardingPage(
                title = "Track Your Habits",
                description = "Build positive habits and break bad ones with our smart habit tracking system.",
                iconRes = R.drawable.ic_habits
            ),
            OnboardingPage(
                title = "Monitor Your Mood",
                description = "Keep track of your emotional well-being and identify patterns in your mood.",
                iconRes = R.drawable.ic_mood
            ),
            OnboardingPage(
                title = "Complete Wellness",
                description = "Track sleep, exercise, hydration, and nutrition for a holistic wellness approach.",
                iconRes = R.drawable.ic_wellness_1
            ),
            OnboardingPage(
                title = "Get Insights",
                description = "View detailed reports and analytics to understand your wellness journey.",
                iconRes = R.drawable.graph
            )
        )
        
        onboardingAdapter = OnboardingAdapter(pages)
        viewPager.adapter = onboardingAdapter
    }
    
    private fun setupViewPager() {
        TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()
        
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                currentPage = position
                updateButtonText()
            }
        })
    }
    
    private fun setupClickListeners() {
        btnNext.setOnClickListener {
            if (currentPage < onboardingAdapter.itemCount - 1) {
                viewPager.currentItem = currentPage + 1
            } else {
                navigateToMain()
            }
        }
        
        btnSkip.setOnClickListener {
            navigateToMain()
        }
    }
    
    private fun updateButtonText() {
        btnNext.text = if (currentPage == onboardingAdapter.itemCount - 1) {
            "Get Started"
        } else {
            "Next"
        }
    }
    
    private fun navigateToMain() {
        // Mark onboarding as completed
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        prefs.edit().putBoolean("onboarding_completed", true).apply()
        
        // Navigate to login screen after onboarding
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}