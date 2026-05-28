package com.sliit.habitapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class ProfileFragment : Fragment() {

    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var tvHabitsCount: TextView
    private lateinit var tvStreakCount: TextView
    private lateinit var tvSuccessRate: TextView
    private lateinit var btnLogout: MaterialButton
    private lateinit var cardUserInfo: MaterialCardView
    private lateinit var analyticsOption: View
    private lateinit var notificationOption: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupClickListeners()
        loadUserData()
    }

    private fun initViews(view: View) {
        tvUserName = view.findViewById(R.id.tvUserName)
        tvUserEmail = view.findViewById(R.id.tvUserEmail)
        tvHabitsCount = view.findViewById(R.id.tvHabitsCount)
        tvStreakCount = view.findViewById(R.id.tvStreakCount)
        tvSuccessRate = view.findViewById(R.id.tvSuccessRate)
        btnLogout = view.findViewById(R.id.btnLogout)
        cardUserInfo = view.findViewById(R.id.cardUserInfo)
        analyticsOption = view.findViewById(R.id.analyticsOption)
        notificationOption = view.findViewById(R.id.notificationOption)
    }

    private fun setupClickListeners() {
        btnLogout.setOnClickListener {
            logout()
        }
        
        analyticsOption.setOnClickListener {
            openAnalytics()
        }
        
        notificationOption.setOnClickListener {
            openNotifications()
        }
    }

    private fun loadUserData() {
        val currentUser = UserManager.getCurrentUser(requireContext())
        if (currentUser != null) {
            tvUserName.text = currentUser.name
            tvUserEmail.text = currentUser.email
        } else {
            tvUserName.text = "Guest User"
            tvUserEmail.text = "No email available"
        }
        
        // Load real analytics data
        loadUserStats()
    }
    
    private fun loadUserStats() {
        try {
            // Get real analytics summary from WellnessDatabase
            val summary = AnalyticsDataManager.getRealAnalyticsSummary(requireContext())
            
            // Update stats with real data
            tvHabitsCount.text = summary.totalHabits.toString()
            tvStreakCount.text = summary.currentStreak.toString()
            
            // Calculate success rate
            val successRate = if (summary.totalHabits > 0) {
                ((summary.completedHabits.toDouble() / summary.totalHabits) * 100).toInt()
            } else {
                0
            }
            tvSuccessRate.text = "$successRate%"
            
        } catch (e: Exception) {
            // Fallback to default values if analytics data is not available
            tvHabitsCount.text = "0"
            tvStreakCount.text = "0"
            tvSuccessRate.text = "0%"
        }
    }

    private fun logout() {
        // Show confirmation dialog
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                performLogout()
            }
            .setNegativeButton("No", null)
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
    
    private fun openAnalytics() {
        try {
            val intent = Intent(requireContext(), AnalyticsActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Could not open analytics: ${e.message}", Toast.LENGTH_SHORT).show()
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
}