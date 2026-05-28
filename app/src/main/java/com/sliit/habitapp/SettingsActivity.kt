package com.sliit.habitapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class SettingsActivity : AppCompatActivity() {
    
    private lateinit var cardDataExport: MaterialButton
    private lateinit var cardClearData: MaterialButton
    private lateinit var btnViewAnalytics: MaterialButton
    private lateinit var btnExportAnalytics: MaterialButton
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        
        initViews()
        setupClickListeners()
    }
    
    private fun initViews() {
        cardDataExport = findViewById(R.id.cardDataExport)
        cardClearData = findViewById(R.id.cardClearData)
        btnViewAnalytics = findViewById(R.id.btnViewAnalytics)
        btnExportAnalytics = findViewById(R.id.btnExportAnalytics)
    }
    
    private fun setupClickListeners() {
        // Data Export
        cardDataExport.setOnClickListener {
            exportData()
        }
        
        // Clear All Data
        cardClearData.setOnClickListener {
            showClearDataDialog()
        }
        
        // View Analytics
        btnViewAnalytics.setOnClickListener {
            viewAnalytics()
        }
        
        // Export Analytics
        btnExportAnalytics.setOnClickListener {
            exportAnalytics()
        }
    }
    
    private fun exportData() {
        showToast("Data export feature coming soon!")
    }
    
    private fun viewAnalytics() {
        startActivity(Intent(this, null))
    }
    
    private fun exportAnalytics() {
        showToast("Analytics export feature coming soon!")
    }
    
    private fun showClearDataDialog() {
        AlertDialog.Builder(this)
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to clear all your wellness data? This action cannot be undone.")
            .setPositiveButton("Clear Data") { _, _ ->
                clearAllData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun clearAllData() {
        // Clear all SharedPreferences
        val prefs = getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        
        // Clear app settings
        val appPrefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        appPrefs.edit().clear().apply()
        
        showToast("All data has been cleared!")
    }
    
    private fun showAnalyticsDialog() {
        // Get analytics data
        val analyticsData = getAnalyticsData()
        
        AlertDialog.Builder(this)
            .setTitle("📊 Analytics & Insights")
            .setMessage(analyticsData)
            .setPositiveButton("OK", null)
            .show()
    }
    
    private fun getAnalyticsData(): String {
        val sharedPrefs = getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        
        // Get mood data
        val moodHistoryJson = sharedPrefs.getString("mood_history", null)
        val moodCount = if (moodHistoryJson != null) {
            try {
                val gson = com.google.gson.Gson()
                val type = object : com.google.gson.reflect.TypeToken<MutableList<com.sliit.habitapp.data.MoodEntry>>() {}.type
                val moodHistory: MutableList<com.sliit.habitapp.data.MoodEntry> = gson.fromJson(moodHistoryJson, type)
                moodHistory.size
            } catch (e: Exception) {
                0
            }
        } else {
            0
        }
        
        // Get hydration data
        val hydrationHistoryJson = sharedPrefs.getString("hydration_history", null)
        val hydrationCount = if (hydrationHistoryJson != null) {
            try {
                val gson = com.google.gson.Gson()
                val type = object : com.google.gson.reflect.TypeToken<MutableList<com.sliit.habitapp.data.HydrationEntry>>() {}.type
                val hydrationHistory: MutableList<com.sliit.habitapp.data.HydrationEntry> = gson.fromJson(hydrationHistoryJson, type)
                hydrationHistory.size
            } catch (e: Exception) {
                0
            }
        } else {
            0
        }
        
        // Get habits data
        val habitsJson = sharedPrefs.getString("habits", null)
        val habitsCount = if (habitsJson != null) {
            try {
                val gson = com.google.gson.Gson()
                val type = object : com.google.gson.reflect.TypeToken<MutableList<com.sliit.habitapp.data.Habit>>() {}.type
                val habits: MutableList<com.sliit.habitapp.data.Habit> = gson.fromJson(habitsJson, type)
                habits.size
            } catch (e: Exception) {
                0
            }
        } else {
            0
        }
        
        return "📈 Your Wellness Analytics:\n\n" +
                "😊 Mood Entries: $moodCount\n" +
                "💧 Hydration Entries: $hydrationCount\n" +
                "✅ Active Habits: $habitsCount\n\n" +
                "📊 Data Summary:\n" +
                "• Total wellness entries: ${moodCount + hydrationCount}\n" +
                "• App usage: ${if (moodCount + hydrationCount > 0) "Active" else "Getting Started"}\n" +
                "• Data consistency: ${if (moodCount + hydrationCount > 10) "Good" else "Building"}\n\n" +
                "💡 Keep tracking to see more detailed insights!"
    }
    
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
