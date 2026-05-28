package com.sliit.habitapp

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

object ThemeManager {
    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_THEME = "selected_theme"
    
    enum class Theme(val themeName: String, val displayName: String) {
        OCEAN("ocean", "🌊 Ocean"),
        SUNSET("sunset", "🌅 Sunset"),
        FOREST("forest", "🌲 Forest"),
        NEON("neon", "⚡ Neon"),
        COSMIC("cosmic", "🎨 Cosmic")
    }
    
    fun getCurrentTheme(context: Context): Theme {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val themeName = prefs.getString(KEY_THEME, Theme.OCEAN.themeName) ?: Theme.OCEAN.themeName
        return Theme.values().find { it.themeName == themeName } ?: Theme.OCEAN
    }
    
    fun setTheme(context: Context, theme: Theme) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME, theme.themeName).apply()
    }
    
    fun applyTheme(activity: AppCompatActivity, theme: Theme) {
        when (theme) {
            Theme.OCEAN -> {
                activity.setTheme(R.style.Theme_HabitTrackerApp_Ocean)
            }
            Theme.SUNSET -> {
                activity.setTheme(R.style.Theme_HabitTrackerApp_Sunset)
            }
            Theme.FOREST -> {
                activity.setTheme(R.style.Theme_HabitTrackerApp_Forest)
            }
            Theme.NEON -> {
                activity.setTheme(R.style.Theme_HabitTrackerApp_Neon)
            }
            Theme.COSMIC -> {
                activity.setTheme(R.style.Theme_HabitTrackerApp_Cosmic)
            }
        }
        
        // Apply navigation bar color programmatically
        applyNavigationBarColor(activity, theme)
    }
    
    private fun applyNavigationBarColor(activity: AppCompatActivity, theme: Theme) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // Use consistent pure white navigation bar color for all themes
            val navigationBarColor = ContextCompat.getColor(activity, R.color.nav_bar_pure_white)

            // Apply navigation bar color
            activity.window.navigationBarColor = navigationBarColor

            // Use light navigation bar icons for better visibility on pure white background
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activity.window.decorView.systemUiVisibility =
                    activity.window.decorView.systemUiVisibility and
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv() or
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }

            // Force refresh the window
            activity.window.statusBarColor = activity.window.statusBarColor

            // Debug log
            android.util.Log.d("ThemeManager", "Applied pure white navigation bar color: ${String.format("#%08X", navigationBarColor)} for theme: ${theme.displayName}")
        }
    }
    
    fun getAllThemes(): List<Theme> = Theme.values().toList()
}
