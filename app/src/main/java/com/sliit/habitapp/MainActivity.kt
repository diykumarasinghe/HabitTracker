package com.sliit.habitapp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            // Check if onboarding is completed
            val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
            val onboardingCompleted = prefs.getBoolean("onboarding_completed", false)
            
            if (!onboardingCompleted) {
                startActivity(Intent(this, OnboardingActivity::class.java))
                finish()
                return
            }

            // Check if user is logged in
            if (!UserManager.isLoggedIn(this)) {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return
            }

            // Apply theme before setting content view
            val currentTheme = ThemeManager.getCurrentTheme(this)
            ThemeManager.applyTheme(this, currentTheme)
            
            setContentView(R.layout.activity_main)

            setupNavigationBar()
            setupBottomNavigation()
            setupFloatingActionButton()
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error in onCreate: ${e.message}")
            Toast.makeText(this, "App initialization error: ${e.message}", Toast.LENGTH_LONG).show()
            // Fallback: try to show basic UI
            try {
                setContentView(R.layout.activity_main)
            } catch (e2: Exception) {
                android.util.Log.e("MainActivity", "Critical error: ${e2.message}")
                finish()
            }
        }
    }

    private fun setupNavigationBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // Use consistent pure white navigation bar color
            val navigationBarColor = ContextCompat.getColor(this, R.color.nav_bar_pure_white)

            // Apply navigation bar color
            window.navigationBarColor = navigationBarColor

            // Use light navigation bar icons for better visibility on pure white background
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                window.decorView.systemUiVisibility =
                    window.decorView.systemUiVisibility and
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv() or
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }

            // Force refresh the window
            window.statusBarColor = window.statusBarColor
        }
    }

    private fun setupBottomNavigation() {
        try {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            val navController = navHostFragment.navController

            val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.setupWithNavController(navController)
            
            // Use lavender background to match image design
            bottomNav.setBackgroundColor(ContextCompat.getColor(this, R.color.nav_background_lavender))
            bottomNav.itemIconTintList = ContextCompat.getColorStateList(this, R.color.bottom_nav_icon_color)
            bottomNav.itemTextColor = ContextCompat.getColorStateList(this, R.color.bottom_nav_text_color)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error setting up bottom navigation: ${e.message}")
            Toast.makeText(this, "Navigation setup error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupFloatingActionButton() {
        val fab = findViewById<FloatingActionButton>(R.id.fabQuickAdd)
        fab.setOnClickListener {
            // Show notification test options
            showNotificationTestOptions(fab)
        }
    }
    
    private fun showNotificationTestOptions(fab: FloatingActionButton) {
        val snackbar = Snackbar.make(fab, "🔔 Test Notifications", Snackbar.LENGTH_LONG)
            .setAction("Test Now") {
                testNotificationSystem()
            }
        
        // Add secondary action for notification settings
        snackbar.addCallback(object : Snackbar.Callback() {
            override fun onShown(sb: Snackbar?) {
                super.onShown(sb)
                // Add a second action button programmatically
                val view = sb?.view
                if (view != null) {
                    val layoutParams = view.layoutParams as androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams
                    val settingsButton = android.widget.Button(this@MainActivity).apply {
                        text = "Settings"
                        setTextColor(android.graphics.Color.WHITE)
                        setBackgroundColor(androidx.core.content.ContextCompat.getColor(this@MainActivity, R.color.wellness_secondary))
                        setOnClickListener {
                            startActivity(Intent(this@MainActivity, NotificationActivity::class.java))
                            sb.dismiss()
                        }
                    }
                    // Note: This is a simplified approach. In a real app, you'd use a custom Snackbar layout
                }
            }
        })
        
        snackbar.show()
    }
    
    private fun testNotificationSystem() {
        val notificationManager = NotificationManager(this)
        notificationManager.createNotificationChannel()
        
        // Test all types of notifications
        notificationManager.showAllTestNotifications()
        
        // Show a success message
        val fab = findViewById<FloatingActionButton>(R.id.fabQuickAdd)
        Snackbar.make(fab, "✅ All test notifications sent! Check your notification panel.", Snackbar.LENGTH_LONG)
            .setAction("Settings") {
                startActivity(Intent(this, NotificationActivity::class.java))
            }
            .show()
    }
    
    private fun testNavigationBarColor() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // Test with a bright red color to make it obvious
            window.navigationBarColor = ContextCompat.getColor(this, R.color.sunset_primary)
            android.util.Log.d("MainActivity", "Test: Set navigation bar to red")
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_theme -> {
                startActivity(Intent(this, ThemeSelectionActivity::class.java))
                true
            }
            R.id.action_notifications -> {
                startActivity(Intent(this, NotificationActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
