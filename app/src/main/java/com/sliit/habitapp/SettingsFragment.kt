package com.sliit.habitapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.sliit.habitapp.data.WellnessDatabase
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class SettingsFragment : Fragment() {

    private lateinit var btnExportData: MaterialButton
    private lateinit var btnClearData: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var notificationOption: View
    private lateinit var analyticsOption: View
    private lateinit var wellnessDatabase: WellnessDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings_modern, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            wellnessDatabase = WellnessDatabase(requireContext())
            initViews(view)
            setupClickListeners()
        } catch (e: Exception) {
            android.util.Log.e("SettingsFragment", "Error in onViewCreated: ${e.message}")
            Toast.makeText(requireContext(), "Error loading settings: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initViews(view: View) {
        btnExportData = view.findViewById(R.id.btnExportData)
        btnClearData = view.findViewById(R.id.btnClearData)
        btnLogout = view.findViewById(R.id.btnLogout)
        notificationOption = view.findViewById(R.id.notificationOption)
        analyticsOption = view.findViewById(R.id.analyticsOption)
    }

    private fun setupClickListeners() {
        btnExportData.setOnClickListener {
            exportData()
        }
        
        btnClearData.setOnClickListener {
            showClearDataConfirmation()
        }
        
        btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
        
        notificationOption.setOnClickListener {
            openNotifications()
        }
        
        analyticsOption.setOnClickListener {
            openAnalytics()
        }
    }

    private fun exportData() {
        try {
            // Get all data from database
            val habits = wellnessDatabase.getHabits()
            val habitEntries = wellnessDatabase.getHabitEntries()
            val moodEntries = try { wellnessDatabase.getMoodEntries() } catch (e: Exception) { emptyList() }
            val hydrationEntries = try { wellnessDatabase.getHydrationEntries() } catch (e: Exception) { emptyList() }
            
            // Create export data structure
            val exportData = mapOf(
                "export_date" to SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                "app_version" to "1.0.0",
                "habits" to habits,
                "habit_entries" to habitEntries,
                "mood_entries" to moodEntries,
                "hydration_entries" to hydrationEntries
            )
            
            // Convert to JSON
            val gson = com.google.gson.Gson()
            val jsonData = gson.toJson(exportData)
            
            // Save to file
            val fileName = "wellness_data_export_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
            val externalDir = requireContext().getExternalFilesDir(null)
            val file = if (externalDir != null) {
                File(externalDir, fileName)
            } else {
                File(requireContext().filesDir, fileName)
            }
            
            FileWriter(file).use { writer ->
                writer.write(jsonData)
            }
            
            // Show success message
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Export Successful")
                .setMessage("Your data has been exported to:\n${file.absolutePath}")
                .setPositiveButton("OK") { _, _ -> }
                .show()
                
            Toast.makeText(requireContext(), "Data exported successfully!", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            android.util.Log.e("SettingsFragment", "Error exporting data: ${e.message}")
            Toast.makeText(requireContext(), "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showClearDataConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to clear all data? This action cannot be undone and will permanently delete all your habits, mood entries, hydration records, and analytics data.")
            .setPositiveButton("Clear All Data") { _, _ ->
                clearAllData()
            }
            .setNegativeButton("Cancel") { _, _ -> }
            .show()
    }

    private fun clearAllData() {
        try {
            // Clear all data from database
            wellnessDatabase.clearAllData()
            
            // Show success message
            Toast.makeText(requireContext(), "All data cleared successfully!", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            android.util.Log.e("SettingsFragment", "Error clearing data: ${e.message}")
            Toast.makeText(requireContext(), "Clear data failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun openNotifications() {
        try {
            val intent = Intent(requireContext(), NotificationActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Could not open notifications: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openAnalytics() {
        try {
            val intent = Intent(requireContext(), AnalyticsActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Could not open analytics: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout? You will need to login again to access your data.")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel") { _, _ -> }
            .show()
    }

    private fun performLogout() {
        try {
            // Clear user data
            UserManager.logout(requireContext())
            
            // Reset onboarding status to show onboarding screen on next launch
            val prefs = requireContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
            prefs.edit().putBoolean("onboarding_completed", false).apply()
            
            // Show success message
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
            
            // Navigate to onboarding screen
            val intent = Intent(requireContext(), OnboardingActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            
            // Finish the current activity
            requireActivity().finish()
            
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Logout failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}