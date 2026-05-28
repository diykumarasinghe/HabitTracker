package com.sliit.habitapp

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sliit.habitapp.data.User

object UserManager {
    private const val PREFS_NAME = "UserPrefs"
    private const val KEY_CURRENT_USER = "current_user"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    
    private val gson = Gson()
    
    fun login(context: Context, user: User) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_CURRENT_USER, gson.toJson(user))
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }
    
    fun logout(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            remove(KEY_CURRENT_USER)
            putBoolean(KEY_IS_LOGGED_IN, false)
            apply()
        }
    }
    
    fun isLoggedIn(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }
    
    fun getCurrentUser(context: Context): User? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val userJson = prefs.getString(KEY_CURRENT_USER, null)
        return if (userJson != null) {
            try {
                gson.fromJson(userJson, User::class.java)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }
    
    fun updateUser(context: Context, user: User) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CURRENT_USER, gson.toJson(user)).apply()
    }
    
    fun createDefaultUser(email: String, name: String): User {
        return User(
            email = email,
            name = name,
            dailyWaterGoal = 2000,
            notificationEnabled = true,
            theme = "ocean"
        )
    }
}
