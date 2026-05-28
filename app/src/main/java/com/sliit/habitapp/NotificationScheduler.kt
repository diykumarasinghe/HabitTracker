package com.sliit.habitapp

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.*

class NotificationScheduler(private val context: Context) {
    
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    
    fun scheduleNotification(
        notificationType: String,
        title: String,
        message: String,
        hour: Int,
        minute: Int,
        notificationId: Int
    ) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_NOTIFICATION_TYPE, notificationType)
            putExtra(NotificationReceiver.EXTRA_TITLE, title)
            putExtra(NotificationReceiver.EXTRA_MESSAGE, message)
            putExtra(NotificationReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            
            // If the time has already passed today, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
    
    fun scheduleRepeatingNotification(
        notificationType: String,
        title: String,
        message: String,
        hour: Int,
        minute: Int,
        notificationId: Int
    ) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_NOTIFICATION_TYPE, notificationType)
            putExtra(NotificationReceiver.EXTRA_TITLE, title)
            putExtra(NotificationReceiver.EXTRA_MESSAGE, message)
            putExtra(NotificationReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            
            // If the time has already passed today, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        
        try {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY, // Repeat daily
                pendingIntent
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
    
    fun cancelNotification(notificationId: Int) {
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
    
    fun cancelAllNotifications() {
        // Cancel all notification types
        cancelNotification(1001) // Habit reminder
        cancelNotification(1002) // Hydration reminder
        cancelNotification(1003) // Sleep reminder
        cancelNotification(1004) // Exercise reminder
        cancelNotification(1005) // Mood reminder
    }
    
    fun scheduleAllNotifications(prefs: android.content.SharedPreferences) {
        // Schedule habit reminders
        if (prefs.getBoolean("habit_reminders", true)) {
            val habitTime = prefs.getString("habit_reminder_time", "09:00") ?: "09:00"
            val (hour, minute) = parseTime(habitTime)
            scheduleRepeatingNotification(
                NotificationReceiver.TYPE_HABIT_REMINDER,
                "Habit Reminder",
                "Time to complete your daily habits!",
                hour,
                minute,
                1001
            )
        }
        
        // Schedule hydration reminders
        if (prefs.getBoolean("hydration_reminders", true)) {
            val hydrationTime = prefs.getString("hydration_reminder_time", "10:00") ?: "10:00"
            val (hour, minute) = parseTime(hydrationTime)
            scheduleRepeatingNotification(
                NotificationReceiver.TYPE_HYDRATION_REMINDER,
                "Hydration Reminder",
                "Don't forget to drink water!",
                hour,
                minute,
                1002
            )
        }
        
        // Schedule sleep reminders
        if (prefs.getBoolean("sleep_reminders", true)) {
            val sleepTime = prefs.getString("sleep_reminder_time", "22:00") ?: "22:00"
            val (hour, minute) = parseTime(sleepTime)
            scheduleRepeatingNotification(
                NotificationReceiver.TYPE_SLEEP_REMINDER,
                "Sleep Reminder",
                "Time to wind down and prepare for sleep!",
                hour,
                minute,
                1003
            )
        }
        
        // Schedule exercise reminders
        if (prefs.getBoolean("exercise_reminders", true)) {
            val exerciseTime = prefs.getString("exercise_reminder_time", "18:00") ?: "18:00"
            val (hour, minute) = parseTime(exerciseTime)
            scheduleRepeatingNotification(
                NotificationReceiver.TYPE_EXERCISE_REMINDER,
                "Exercise Reminder",
                "Time for your daily workout!",
                hour,
                minute,
                1004
            )
        }
        
        // Schedule mood reminders
        if (prefs.getBoolean("mood_reminders", true)) {
            val moodTime = prefs.getString("mood_reminder_time", "20:00") ?: "20:00"
            val (hour, minute) = parseTime(moodTime)
            scheduleRepeatingNotification(
                NotificationReceiver.TYPE_MOOD_REMINDER,
                "Mood Check-in",
                "How are you feeling today?",
                hour,
                minute,
                1005
            )
        }
    }
    
    private fun parseTime(timeString: String): Pair<Int, Int> {
        val parts = timeString.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        return Pair(hour, minute)
    }
}
