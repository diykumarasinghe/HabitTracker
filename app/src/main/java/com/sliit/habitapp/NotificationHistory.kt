package com.sliit.habitapp

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class NotificationHistory(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("notification_history", Context.MODE_PRIVATE)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    
    companion object {
        private const val KEY_HISTORY = "notification_history"
        private const val MAX_HISTORY_SIZE = 50 // Keep only last 50 notifications
    }
    
    data class NotificationLog(
        val id: String,
        val type: String,
        val title: String,
        val message: String,
        val timestamp: Long,
        val wasClicked: Boolean = false
    )
    
    fun logNotification(type: String, title: String, message: String) {
        val notificationLog = NotificationLog(
            id = UUID.randomUUID().toString(),
            type = type,
            title = title,
            message = message,
            timestamp = System.currentTimeMillis()
        )
        
        val history = getHistory().toMutableList()
        history.add(0, notificationLog) // Add to beginning
        
        // Keep only the most recent notifications
        if (history.size > MAX_HISTORY_SIZE) {
            history.removeAt(history.size - 1)
        }
        
        saveHistory(history)
    }
    
    fun markAsClicked(notificationId: String) {
        val history = getHistory().toMutableList()
        val index = history.indexOfFirst { it.id == notificationId }
        if (index != -1) {
            history[index] = history[index].copy(wasClicked = true)
            saveHistory(history)
        }
    }
    
    fun getHistory(): List<NotificationLog> {
        val historyJson = prefs.getString(KEY_HISTORY, "[]") ?: "[]"
        return try {
            val jsonArray = JSONArray(historyJson)
            val history = mutableListOf<NotificationLog>()
            
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                history.add(
                    NotificationLog(
                        id = jsonObject.getString("id"),
                        type = jsonObject.getString("type"),
                        title = jsonObject.getString("title"),
                        message = jsonObject.getString("message"),
                        timestamp = jsonObject.getLong("timestamp"),
                        wasClicked = jsonObject.optBoolean("wasClicked", false)
                    )
                )
            }
            history
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun getHistoryByType(type: String): List<NotificationLog> {
        return getHistory().filter { it.type == type }
    }
    
    fun getRecentHistory(limit: Int = 10): List<NotificationLog> {
        return getHistory().take(limit)
    }
    
    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }
    
    fun getHistoryStats(): Map<String, Int> {
        val history = getHistory()
        val stats = mutableMapOf<String, Int>()
        
        history.forEach { notification ->
            stats[notification.type] = stats.getOrDefault(notification.type, 0) + 1
        }
        
        return stats
    }
    
    private fun saveHistory(history: List<NotificationLog>) {
        val jsonArray = JSONArray()
        
        history.forEach { notification ->
            val jsonObject = JSONObject().apply {
                put("id", notification.id)
                put("type", notification.type)
                put("title", notification.title)
                put("message", notification.message)
                put("timestamp", notification.timestamp)
                put("wasClicked", notification.wasClicked)
            }
            jsonArray.put(jsonObject)
        }
        
        prefs.edit().putString(KEY_HISTORY, jsonArray.toString()).apply()
    }
    
    fun getFormattedTimestamp(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }
    
    fun getTimeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        
        return when {
            diff < 60000 -> "Just now"
            diff < 3600000 -> "${diff / 60000} minutes ago"
            diff < 86400000 -> "${diff / 3600000} hours ago"
            diff < 604800000 -> "${diff / 86400000} days ago"
            else -> getFormattedTimestamp(timestamp)
        }
    }
}
