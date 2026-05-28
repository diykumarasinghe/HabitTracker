package com.sliit.habitapp

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.button.MaterialButton
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat

class NotificationActivity : AppCompatActivity() {
    
    private lateinit var toolbar: MaterialToolbar
    private lateinit var switchGeneralNotifications: SwitchMaterial
    private lateinit var switchHabitReminders: SwitchMaterial
    private lateinit var switchHydrationReminders: SwitchMaterial
    private lateinit var switchSleepReminders: SwitchMaterial
    private lateinit var switchExerciseReminders: SwitchMaterial
    private lateinit var switchMoodReminders: SwitchMaterial
    
    private lateinit var cardHabitTime: MaterialCardView
    private lateinit var cardHydrationTime: MaterialCardView
    private lateinit var cardSleepTime: MaterialCardView
    private lateinit var cardExerciseTime: MaterialCardView
    private lateinit var cardMoodTime: MaterialCardView
    
    private lateinit var btnTestAllNotifications: MaterialButton
    private lateinit var btnSimpleTest: MaterialButton
    private lateinit var btnRequestPermission: MaterialButton
    private lateinit var btnTest2035: MaterialButton
    private lateinit var btnTestWellnessTip: MaterialButton
    private lateinit var btnNotificationHistory: MaterialButton
    
    private lateinit var prefs: SharedPreferences
    private lateinit var notificationManager: NotificationManager
    private lateinit var notificationScheduler: NotificationScheduler
    
    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)
        
        initViews()
        setupToolbar()
        setupNotificationManager()
        setupClickListeners()
        loadNotificationSettings()
        updatePermissionUI()
        scheduleNotificationsIfEnabled()
    }
    
    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        switchGeneralNotifications = findViewById(R.id.switchGeneralNotifications)
        switchHabitReminders = findViewById(R.id.switchHabitReminders)
        switchHydrationReminders = findViewById(R.id.switchHydrationReminders)
        switchSleepReminders = findViewById(R.id.switchSleepReminders)
        switchExerciseReminders = findViewById(R.id.switchExerciseReminders)
        switchMoodReminders = findViewById(R.id.switchMoodReminders)
        
        cardHabitTime = findViewById(R.id.cardHabitTime)
        cardHydrationTime = findViewById(R.id.cardHydrationTime)
        cardSleepTime = findViewById(R.id.cardSleepTime)
        cardExerciseTime = findViewById(R.id.cardExerciseTime)
        cardMoodTime = findViewById(R.id.cardMoodTime)
        
        btnTestAllNotifications = findViewById(R.id.btnTestAllNotifications)
        btnSimpleTest = findViewById(R.id.btnSimpleTest)
        btnRequestPermission = findViewById(R.id.btnRequestPermission)
        btnTest2035 = findViewById(R.id.btnTest2035)
        btnTestWellnessTip = findViewById(R.id.btnTestWellnessTip)
        btnNotificationHistory = findViewById(R.id.btnNotificationHistory)
        
        prefs = getSharedPreferences("notification_prefs", MODE_PRIVATE)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Notifications"
    }
    
    private fun setupNotificationManager() {
        notificationManager = NotificationManager(this)
        notificationManager.createNotificationChannel()
        notificationScheduler = NotificationScheduler(this)
        
        // Request notification permission on Android 13+ if not already granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!checkNotificationPermission()) {
                requestNotificationPermission()
            }
        }
    }
    
    private fun setupClickListeners() {
        // General notification toggle
        switchGeneralNotifications.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationSetting("general_notifications", isChecked)
            updateNotificationStates(isChecked)
        }
        
        // Individual notification toggles
        switchHabitReminders.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationSetting("habit_reminders", isChecked)
        }
        
        switchHydrationReminders.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationSetting("hydration_reminders", isChecked)
        }
        
        switchSleepReminders.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationSetting("sleep_reminders", isChecked)
        }
        
        switchExerciseReminders.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationSetting("exercise_reminders", isChecked)
        }
        
        switchMoodReminders.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationSetting("mood_reminders", isChecked)
        }
        
        // Time picker cards
        cardHabitTime.setOnClickListener {
            showTimePicker("habit_reminder_time", "Habit Reminder Time")
        }
        
        cardHydrationTime.setOnClickListener {
            showTimePicker("hydration_reminder_time", "Hydration Reminder Time")
        }
        
        cardSleepTime.setOnClickListener {
            showTimePicker("sleep_reminder_time", "Sleep Reminder Time")
        }
        
        cardExerciseTime.setOnClickListener {
            showTimePicker("exercise_reminder_time", "Exercise Reminder Time")
        }
        
        cardMoodTime.setOnClickListener {
            showTimePicker("mood_reminder_time", "Mood Reminder Time")
        }
        
        // Test buttons
        btnTestAllNotifications.setOnClickListener {
            testAllNotifications()
        }
        
        btnSimpleTest.setOnClickListener {
            testSimpleNotification()
        }
        
        btnRequestPermission.setOnClickListener {
            requestNotificationPermission()
        }
        
        btnTest2035.setOnClickListener {
            testNotificationAt2035()
        }
        
        btnTestWellnessTip.setOnClickListener {
            testWellnessTip()
        }
        
        btnNotificationHistory.setOnClickListener {
            showNotificationHistory()
        }
    }
    
    private fun loadNotificationSettings() {
        switchGeneralNotifications.isChecked = prefs.getBoolean("general_notifications", true)
        switchHabitReminders.isChecked = prefs.getBoolean("habit_reminders", true)
        switchHydrationReminders.isChecked = prefs.getBoolean("hydration_reminders", true)
        switchSleepReminders.isChecked = prefs.getBoolean("sleep_reminders", true)
        switchExerciseReminders.isChecked = prefs.getBoolean("exercise_reminders", true)
        switchMoodReminders.isChecked = prefs.getBoolean("mood_reminders", true)
        
        updateNotificationStates(switchGeneralNotifications.isChecked)
    }
    
    private fun saveNotificationSetting(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
        
        // Reschedule notifications when settings change
        if (switchGeneralNotifications.isChecked) {
            notificationScheduler.scheduleAllNotifications(prefs)
        } else {
            notificationScheduler.cancelAllNotifications()
        }
    }
    
    private fun updateNotificationStates(generalEnabled: Boolean) {
        val isEnabled = generalEnabled
        switchHabitReminders.isEnabled = isEnabled
        switchHydrationReminders.isEnabled = isEnabled
        switchSleepReminders.isEnabled = isEnabled
        switchExerciseReminders.isEnabled = isEnabled
        switchMoodReminders.isEnabled = isEnabled
        
        cardHabitTime.isEnabled = isEnabled
        cardHydrationTime.isEnabled = isEnabled
        cardSleepTime.isEnabled = isEnabled
        cardExerciseTime.isEnabled = isEnabled
        cardMoodTime.isEnabled = isEnabled
    }
    
    private fun showTimePicker(key: String, title: String) {
        val savedTime = prefs.getString(key, "09:00") ?: "09:00"
        val timeParts = savedTime.split(":")
        val hour = timeParts[0].toInt()
        val minute = timeParts[1].toInt()
        
        val timePicker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(hour)
            .setMinute(minute)
            .setTitleText(title)
            .build()
        
        timePicker.addOnPositiveButtonClickListener {
            val selectedTime = String.format("%02d:%02d", timePicker.hour, timePicker.minute)
            prefs.edit().putString(key, selectedTime).apply()
            
            // Reschedule notifications with new time
            if (switchGeneralNotifications.isChecked) {
                notificationScheduler.scheduleAllNotifications(prefs)
            }
            
            Toast.makeText(this, "$title set to $selectedTime", Toast.LENGTH_SHORT).show()
        }
        
        timePicker.show(supportFragmentManager, "time_picker")
    }
    
    private fun testAllNotifications() {
        android.util.Log.d("NotificationActivity", "Testing notifications...")
        
        if (!checkNotificationPermission()) {
            android.util.Log.w("NotificationActivity", "Notification permission not granted")
            Toast.makeText(this, "❌ Notification permission not granted. Please enable notifications in settings.", Toast.LENGTH_LONG).show()
            return
        }
        
        android.util.Log.d("NotificationActivity", "Notification permission granted, sending test notifications...")
        
        try {
            // Test all types of notifications using the comprehensive function
            notificationManager.showAllTestNotifications()
            
            // Also show a habit reminder with test data
            val testHabit = com.sliit.habitapp.data.Habit(
                id = "test",
                title = "Test Habit",
                description = "This is a test habit reminder",
                category = com.sliit.habitapp.data.HabitCategory.HEALTH,
                priority = com.sliit.habitapp.data.HabitPriority.MEDIUM,
                frequency = com.sliit.habitapp.data.HabitFrequency.DAILY,
                targetValue = 1,
                unit = "time",
                isActive = true,
                streakCount = 0,
                createdAt = System.currentTimeMillis()
            )
            notificationManager.showHabitReminder(testHabit)
            
            android.util.Log.d("NotificationActivity", "All test notifications sent successfully")
            Toast.makeText(this, "🎉 All test notifications sent! Check your notification panel.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            android.util.Log.e("NotificationActivity", "Failed to send notifications: ${e.message}", e)
            Toast.makeText(this, "❌ Failed to send notifications: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun testSimpleNotification() {
        android.util.Log.d("NotificationActivity", "Testing simple notification...")
        
        if (!checkNotificationPermission()) {
            android.util.Log.w("NotificationActivity", "Notification permission not granted")
            Toast.makeText(this, "❌ Notification permission not granted. Please enable notifications in settings.", Toast.LENGTH_LONG).show()
            return
        }
        
        try {
            notificationManager.showSimpleTestNotification()
            Toast.makeText(this, "✅ Simple test notification sent! Check your notification panel.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            android.util.Log.e("NotificationActivity", "Failed to send simple notification: ${e.message}", e)
            Toast.makeText(this, "❌ Failed to send simple notification: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun checkNotificationPermission(): Boolean {
        return notificationManager.checkNotificationPermission()
    }
    
    private fun updatePermissionUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = checkNotificationPermission()
            
            btnRequestPermission.visibility = if (hasPermission) {
                android.view.View.GONE
            } else {
                android.view.View.VISIBLE
            }
        } else {
            btnRequestPermission.visibility = android.view.View.GONE
        }
    }
    
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                NOTIFICATION_PERMISSION_REQUEST_CODE
            )
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted!", Toast.LENGTH_SHORT).show()
                updatePermissionUI()
            } else {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
    }
    
    private fun scheduleNotificationsIfEnabled() {
        if (switchGeneralNotifications.isChecked) {
            notificationScheduler.scheduleAllNotifications(prefs)
        }
    }
    
    private fun testNotificationAt2035() {
        if (!checkNotificationPermission()) {
            Toast.makeText(this, "Please grant notification permission first", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Schedule a test notification for 20:35 (8:35 PM)
        notificationScheduler.scheduleNotification(
            NotificationReceiver.TYPE_HABIT_REMINDER,
            "Test Notification",
            "This is a test notification scheduled for 20:35!",
            20, // 8 PM
            35, // 35 minutes
            9999 // Unique ID for test notification
        )
        
        Toast.makeText(this, "Test notification scheduled for 20:35", Toast.LENGTH_LONG).show()
    }
    
    private fun testWellnessTip() {
        if (!checkNotificationPermission()) {
            Toast.makeText(this, "Please grant notification permission first", Toast.LENGTH_SHORT).show()
            return
        }
        
        notificationManager.showWellnessTip()
        Toast.makeText(this, "💡 Wellness tip notification sent!", Toast.LENGTH_SHORT).show()
    }
    
    private fun showNotificationHistory() {
        val history = notificationManager.getRecentNotificationHistory(20)
        val stats = notificationManager.getNotificationHistoryStats()
        
        if (history.isEmpty()) {
            Toast.makeText(this, "No notification history found", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Create NotificationHistory instance outside of buildString
        val notificationHistory = NotificationHistory(this)
        
        val historyText = buildString {
            appendLine("📊 Notification History (Last 20)")
            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            
            // Show stats
            appendLine("📈 Statistics:")
            stats.forEach { (type, count) ->
                val emoji = when (type) {
                    "habit_reminder" -> "🎯"
                    "hydration_reminder" -> "💧"
                    "sleep_reminder" -> "😴"
                    "exercise_reminder" -> "💪"
                    "mood_reminder" -> "😊"
                    "wellness_tip" -> "💡"
                    "test_notification" -> "🧪"
                    else -> "📱"
                }
                appendLine("$emoji ${type.replace("_", " ").replaceFirstChar { it.uppercase() }}: $count")
            }
            
            appendLine("\n📋 Recent Notifications:")
            history.take(10).forEach { notification ->
                val timeAgo = notificationHistory.getTimeAgo(notification.timestamp)
                val emoji = when (notification.type) {
                    "habit_reminder" -> "🎯"
                    "hydration_reminder" -> "💧"
                    "sleep_reminder" -> "😴"
                    "exercise_reminder" -> "💪"
                    "mood_reminder" -> "😊"
                    "wellness_tip" -> "💡"
                    "test_notification" -> "🧪"
                    else -> "📱"
                }
                appendLine("$emoji ${notification.title} - $timeAgo")
            }
        }
        
        // Show in a dialog
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("📊 Notification History")
            .setMessage(historyText)
            .setPositiveButton("Clear History") { _, _ ->
                notificationManager.clearNotificationHistory()
                Toast.makeText(this, "Notification history cleared", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Close", null)
            .show()
    }
}
