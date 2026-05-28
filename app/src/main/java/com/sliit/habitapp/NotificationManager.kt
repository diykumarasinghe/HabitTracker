package com.sliit.habitapp

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sliit.habitapp.data.Habit

class NotificationManager(private val context: Context) {
    
    private val notificationHistory = NotificationHistory(context)
    
    companion object {
        const val CHANNEL_ID = "wellness_notifications"
        const val CHANNEL_NAME = "Wellness Notifications"
        const val CHANNEL_DESCRIPTION = "Notifications for habit reminders and wellness tracking"
        
        const val NOTIFICATION_ID_HABIT = 1001
        const val NOTIFICATION_ID_TEST = 1002
        const val NOTIFICATION_ID_HYDRATION = 1003
        const val NOTIFICATION_ID_SLEEP = 1004
        const val NOTIFICATION_ID_EXERCISE = 1005
        const val NOTIFICATION_ID_MOOD = 1006
        const val NOTIFICATION_ID_WELLNESS_TIP = 1007
    }
    
    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // For older versions, check if notifications are enabled
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.areNotificationsEnabled()
        }
    }
    
    fun checkNotificationPermission(): Boolean {
        return hasNotificationPermission()
    }
    
    fun showHabitReminder(habit: Habit) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_habits)
            .setContentTitle("Habit Reminder")
            .setContentText("Time for: ${habit.title}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Don't forget to complete your habit: ${habit.title}\n\n${habit.description}"))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                try {
                    @SuppressLint("MissingPermission")
                    fun showNotification() {
                        notify(NOTIFICATION_ID_HABIT + habit.id.hashCode(), notification)
                        // Log to history
                        notificationHistory.logNotification(
                            "habit_reminder",
                            "Habit Reminder",
                            "Time for: ${habit.title}"
                        )
                    }
                    showNotification()
                } catch (e: SecurityException) {
                    // Handle permission issues gracefully
                    android.util.Log.e("NotificationManager", "Failed to show notification: ${e.message}")
                }
            }
        } else {
            android.util.Log.w("NotificationManager", "Notification permission not granted")
        }
    }
    
    fun showTestNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wellness_3)
            .setContentTitle("Test Notification")
            .setContentText("This is a test notification from WellnessTracker!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("🎉 Notifications are working perfectly!\n\nThis test notification was triggered instantly to verify the notification system."))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_TEST, notification)
                    // Log to history
                    notificationHistory.logNotification(
                        "test_notification",
                        "Test Notification",
                        "This is a test notification from WellnessTracker!"
                    )
                }
                showNotification()
            }
        }
    }
    
    fun showHydrationReminder() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_hydration)
            .setContentTitle("Hydration Reminder")
            .setContentText("Time to drink some water! 💧")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Stay hydrated! It's time to drink some water.\n\nProper hydration is essential for your wellness journey."))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_HYDRATION, notification)
                    // Log to history
                    notificationHistory.logNotification(
                        "hydration_reminder",
                        "Hydration Reminder",
                        "Time to drink some water! 💧"
                    )
                }
                showNotification()
            }
        }
    }
    
    fun showSleepReminder() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wellness_1)
            .setContentTitle("Sleep Reminder")
            .setContentText("Time to wind down for better sleep 😴")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Good sleep is crucial for your wellness. Time to start winding down for a restful night.\n\nTry to get 7-9 hours of quality sleep."))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_SLEEP, notification)
                    // Log to history
                    notificationHistory.logNotification(
                        "sleep_reminder",
                        "Sleep Reminder",
                        "Time to wind down for better sleep 😴"
                    )
                }
                showNotification()
            }
        }
    }
    
    fun showExerciseReminder() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wellness_2)
            .setContentTitle("Exercise Reminder")
            .setContentText("Time to get moving! 💪")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Your body needs movement! Time for some exercise.\n\nEven a 10-minute walk can boost your energy and mood."))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_EXERCISE, notification)
                    // Log to history
                    notificationHistory.logNotification(
                        "exercise_reminder",
                        "Exercise Reminder",
                        "Time to get moving! 💪"
                    )
                }
                showNotification()
            }
        }
    }
    
    fun showMoodReminder() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_mood)
            .setContentTitle("Mood Check-in")
            .setContentText("How are you feeling today? 😊")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Take a moment to check in with yourself.\n\nTracking your mood helps you understand your emotional patterns."))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_MOOD, notification)
                    // Log to history
                    notificationHistory.logNotification(
                        "mood_reminder",
                        "Mood Check-in",
                        "How are you feeling today? 😊"
                    )
                }
                showNotification()
            }
        }
    }
    
    fun showWellnessTip() {
        val tips = listOf(
            "💧 Stay hydrated! Your body needs water to function properly.",
            "😴 Get 7-9 hours of sleep for optimal health and mood.",
            "🚶‍♀️ Take a 5-minute walk every hour to boost circulation.",
            "🧘‍♀️ Practice deep breathing for 2 minutes to reduce stress.",
            "🍎 Eat a piece of fruit for a healthy energy boost.",
            "📱 Take a break from screens every 30 minutes.",
            "🌞 Get some sunlight to boost your vitamin D levels.",
            "💪 Do 10 push-ups or squats to get your blood flowing."
        )
        
        val randomTip = tips.random()
        
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wellness_1)
            .setContentTitle("Wellness Tip")
            .setContentText(randomTip)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(randomTip))
            .build()
        
        if (hasNotificationPermission()) {
            with(NotificationManagerCompat.from(context)) {
                @SuppressLint("MissingPermission")
                fun showNotification() {
                    notify(NOTIFICATION_ID_WELLNESS_TIP, notification)
                    // Log to history
                    notificationHistory.logNotification(
                        "wellness_tip",
                        "Wellness Tip",
                        randomTip
                    )
                }
                showNotification()
            }
        }
    }
    
    fun showAllTestNotifications() {
        android.util.Log.d("NotificationManager", "Showing all test notifications...")
        showTestNotification()
        showHydrationReminder()
        showSleepReminder()
        showExerciseReminder()
        showMoodReminder()
        showWellnessTip()
        android.util.Log.d("NotificationManager", "All test notifications completed")
    }
    
    fun showSimpleTestNotification() {
        android.util.Log.d("NotificationManager", "Showing simple test notification...")
        
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            9999,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle("Test Notification")
            .setContentText("This is a simple test notification")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        android.util.Log.d("NotificationManager", "Notification created, checking permission...")
        
        if (hasNotificationPermission()) {
            android.util.Log.d("NotificationManager", "Permission granted, showing notification...")
            with(NotificationManagerCompat.from(context)) {
                try {
                    @SuppressLint("MissingPermission")
                    fun showNotification() {
                        notify(9999, notification)
                        android.util.Log.d("NotificationManager", "Simple test notification sent successfully")
                    }
                    showNotification()
                } catch (e: SecurityException) {
                    android.util.Log.e("NotificationManager", "SecurityException: ${e.message}", e)
                } catch (e: Exception) {
                    android.util.Log.e("NotificationManager", "Exception: ${e.message}", e)
                }
            }
        } else {
            android.util.Log.w("NotificationManager", "Notification permission not granted")
        }
    }
    
    fun cancelAllNotifications() {
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancelAll()
    }
    
    fun getNotificationHistory() = notificationHistory.getHistory()
    fun getRecentNotificationHistory(limit: Int = 10) = notificationHistory.getRecentHistory(limit)
    fun getNotificationHistoryStats() = notificationHistory.getHistoryStats()
    fun clearNotificationHistory() = notificationHistory.clearHistory()
}

class NotificationReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "wellness_notifications"
        const val CHANNEL_NAME = "Wellness Notifications"
        const val CHANNEL_DESCRIPTION = "Notifications for habit reminders and wellness tracking"

        const val EXTRA_NOTIFICATION_TYPE = "notification_type"
        const val EXTRA_TITLE = "title"
        const val EXTRA_MESSAGE = "message"
        const val EXTRA_NOTIFICATION_ID = "notification_id"

        // Notification types
        const val TYPE_HABIT_REMINDER = "habit_reminder"
        const val TYPE_HYDRATION_REMINDER = "hydration_reminder"
        const val TYPE_SLEEP_REMINDER = "sleep_reminder"
        const val TYPE_EXERCISE_REMINDER = "exercise_reminder"
        const val TYPE_MOOD_REMINDER = "mood_reminder"
        const val TYPE_WELLNESS_TIP = "wellness_tip"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val notificationType = intent.getStringExtra(EXTRA_NOTIFICATION_TYPE) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Wellness Reminder"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Time for your wellness activity!"
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1000)

        createNotificationChannel(context)
        showNotification(context, notificationType, title, message, notificationId)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(
        context: Context,
        notificationType: String,
        title: String,
        message: String,
        notificationId: Int
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val iconRes = when (notificationType) {
            TYPE_HABIT_REMINDER -> R.drawable.ic_habits
            TYPE_HYDRATION_REMINDER -> R.drawable.ic_wellness_1
            TYPE_SLEEP_REMINDER -> R.drawable.ic_wellness_3
            TYPE_EXERCISE_REMINDER -> R.drawable.ic_wellness_2
            TYPE_MOOD_REMINDER -> R.drawable.ic_mood
            TYPE_WELLNESS_TIP -> R.drawable.ic_wellness_1
            else -> R.drawable.ic_notifications
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .build()

        with(NotificationManagerCompat.from(context)) {
            try {
                notify(notificationId, notification)
            } catch (e: SecurityException) {
                // Handle permission issues
                e.printStackTrace()
            }
        }
    }
}