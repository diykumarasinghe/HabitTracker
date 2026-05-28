package com.sliit.habitapp

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sliit.habitapp.data.WellnessDatabase
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

object AnalyticsDataManager {
    private const val PREFS_NAME = "AnalyticsPrefs"
    private const val KEY_HABIT_DATA = "habit_data"
    private const val KEY_MOOD_DATA = "mood_data"
    private const val KEY_HYDRATION_DATA = "hydration_data"
    private const val KEY_SLEEP_DATA = "sleep_data"
    
    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    // Data classes for analytics
    data class HabitRecord(
        val date: String,
        val habitName: String,
        val completed: Boolean,
        val streak: Int
    )
    
    data class MoodRecord(
        val date: String,
        val mood: Int, // 1-5 scale
        val notes: String = ""
    )
    
    data class HydrationRecord(
        val date: String,
        val amount: Int, // in ml
        val goal: Int = 2000
    )
    
    data class SleepRecord(
        val date: String,
        val hours: Double,
        val quality: Int // 1-5 scale
    )
    
    // Analytics summary data
    data class AnalyticsSummary(
        val totalHabits: Int,
        val completedHabits: Int,
        val currentStreak: Int,
        val averageMood: Double,
        val totalWaterIntake: Int,
        val averageSleep: Double,
        val weeklyProgress: List<WeeklyProgress>,
        val topHabits: List<HabitPerformance>,
        val moodTrend: List<MoodTrend>,
        val hydrationTrend: List<HydrationTrend>
    )
    
    data class WeeklyProgress(
        val week: String,
        val completionRate: Double,
        val habitsCompleted: Int,
        val totalHabits: Int
    )
    
    data class HabitPerformance(
        val habitName: String,
        val completionRate: Double,
        val streak: Int,
        val totalDays: Int
    )
    
    data class MoodTrend(
        val date: String,
        val mood: Double,
        val dayOfWeek: String
    )
    
    data class HydrationTrend(
        val date: String,
        val amount: Int,
        val goal: Int,
        val percentage: Double
    )
    
    // Save habit completion
    fun saveHabitCompletion(context: Context, habitName: String, completed: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = dateFormat.format(Date())
        
        val existingData = getHabitData(context)
        val newRecord = HabitRecord(today, habitName, completed, 0)
        
        // Update or add record
        val updatedData = existingData.filter { !(it.date == today && it.habitName == habitName) } + newRecord
        
        prefs.edit().putString(KEY_HABIT_DATA, gson.toJson(updatedData)).apply()
    }
    
    // Save mood data
    fun saveMoodData(context: Context, mood: Int, notes: String = "") {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = dateFormat.format(Date())
        
        val existingData = getMoodData(context)
        val newRecord = MoodRecord(today, mood, notes)
        
        val updatedData = existingData.filter { it.date != today } + newRecord
        prefs.edit().putString(KEY_MOOD_DATA, gson.toJson(updatedData)).apply()
    }
    
    // Save hydration data
    fun saveHydrationData(context: Context, amount: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = dateFormat.format(Date())
        
        val existingData = getHydrationData(context)
        val todayRecord = existingData.find { it.date == today }
        
        val newAmount = (todayRecord?.amount ?: 0) + amount
        val newRecord = HydrationRecord(today, newAmount)
        
        val updatedData = existingData.filter { it.date != today } + newRecord
        prefs.edit().putString(KEY_HYDRATION_DATA, gson.toJson(updatedData)).apply()
    }
    
    // Save sleep data
    fun saveSleepData(context: Context, hours: Double, quality: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = dateFormat.format(Date())
        
        val existingData = getSleepData(context)
        val newRecord = SleepRecord(today, hours, quality)
        
        val updatedData = existingData.filter { it.date != today } + newRecord
        prefs.edit().putString(KEY_SLEEP_DATA, gson.toJson(updatedData)).apply()
    }
    
    // Get analytics summary
    fun getAnalyticsSummary(context: Context): AnalyticsSummary {
        val habitData = getHabitData(context)
        val moodData = getMoodData(context)
        val hydrationData = getHydrationData(context)
        val sleepData = getSleepData(context)
        
        // Calculate totals
        val totalHabits = habitData.distinctBy { it.habitName }.size
        val completedHabits = habitData.count { it.completed }
        val currentStreak = calculateCurrentStreak(habitData)
        val averageMood = if (moodData.isNotEmpty()) moodData.map { it.mood }.average() else 0.0
        val totalWaterIntake = hydrationData.sumOf { it.amount }
        val averageSleep = if (sleepData.isNotEmpty()) sleepData.map { it.hours }.average() else 0.0
        
        // Weekly progress (last 4 weeks)
        val weeklyProgress = calculateWeeklyProgress(habitData)
        
        // Top performing habits
        val topHabits = calculateTopHabits(habitData)
        
        // Mood trend (last 7 days)
        val moodTrend = calculateMoodTrend(moodData)
        
        // Hydration trend (last 7 days)
        val hydrationTrend = calculateHydrationTrend(hydrationData)
        
        return AnalyticsSummary(
            totalHabits = totalHabits,
            completedHabits = completedHabits,
            currentStreak = currentStreak,
            averageMood = averageMood,
            totalWaterIntake = totalWaterIntake,
            averageSleep = averageSleep,
            weeklyProgress = weeklyProgress,
            topHabits = topHabits,
            moodTrend = moodTrend,
            hydrationTrend = hydrationTrend
        )
    }
    
    // Helper methods
    private fun getHabitData(context: Context): List<HabitRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_HABIT_DATA, null) ?: return emptyList()
        return try {
            gson.fromJson(json, object : TypeToken<List<HabitRecord>>() {}.type)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun getMoodData(context: Context): List<MoodRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_MOOD_DATA, null) ?: return emptyList()
        return try {
            gson.fromJson(json, object : TypeToken<List<MoodRecord>>() {}.type)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun getHydrationData(context: Context): List<HydrationRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_HYDRATION_DATA, null) ?: return emptyList()
        return try {
            gson.fromJson(json, object : TypeToken<List<HydrationRecord>>() {}.type)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun getSleepData(context: Context): List<SleepRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_SLEEP_DATA, null) ?: return emptyList()
        return try {
            gson.fromJson(json, object : TypeToken<List<SleepRecord>>() {}.type)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun calculateCurrentStreak(habitData: List<HabitRecord>): Int {
        val today = dateFormat.format(Date())
        val calendar = Calendar.getInstance()
        var streak = 0
        
        for (i in 0..30) { // Check last 30 days
            val date = dateFormat.format(calendar.time)
            val dayHabits = habitData.filter { it.date == date }
            
            if (dayHabits.isEmpty()) break
            
            val allCompleted = dayHabits.all { it.completed }
            if (allCompleted) {
                streak++
            } else {
                break
            }
            
            calendar.add(Calendar.DAY_OF_MONTH, -1)
        }
        
        return streak
    }
    
    private fun calculateWeeklyProgress(habitData: List<HabitRecord>): List<WeeklyProgress> {
        val calendar = Calendar.getInstance()
        val weeks = mutableListOf<WeeklyProgress>()
        
        for (week in 0..3) { // Last 4 weeks
            calendar.add(Calendar.WEEK_OF_YEAR, -week)
            val weekStart = calendar.clone() as Calendar
            weekStart.add(Calendar.DAY_OF_WEEK, -6)
            
            val weekHabits = habitData.filter { record ->
                val recordDate = dateFormat.parse(record.date)
                recordDate != null && recordDate >= weekStart.time && recordDate <= calendar.time
            }
            
            val totalHabits = weekHabits.distinctBy { "${it.date}_${it.habitName}" }.size
            val completedHabits = weekHabits.count { it.completed }
            val completionRate = if (totalHabits > 0) (completedHabits.toDouble() / totalHabits) * 100 else 0.0
            
            weeks.add(WeeklyProgress(
                week = "Week ${4 - week}",
                completionRate = completionRate,
                habitsCompleted = completedHabits,
                totalHabits = totalHabits
            ))
        }
        
        return weeks.reversed()
    }
    
    private fun calculateTopHabits(habitData: List<HabitRecord>): List<HabitPerformance> {
        val habitGroups = habitData.groupBy { it.habitName }
        
        return habitGroups.map { (habitName, records) ->
            val totalDays = records.distinctBy { it.date }.size
            val completedDays = records.count { it.completed }
            val completionRate = if (totalDays > 0) (completedDays.toDouble() / totalDays) * 100 else 0.0
            val streak = calculateStreakForHabit(records)
            
            HabitPerformance(habitName, completionRate, streak, totalDays)
        }.sortedByDescending { it.completionRate }.take(5)
    }
    
    private fun calculateStreakForHabit(records: List<HabitRecord>): Int {
        val sortedRecords = records.sortedByDescending { it.date }
        var streak = 0
        
        for (record in sortedRecords) {
            if (record.completed) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }
    
    private fun calculateMoodTrend(moodData: List<MoodRecord>): List<MoodTrend> {
        val calendar = Calendar.getInstance()
        val days = mutableListOf<MoodTrend>()
        val dayNames = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        
        for (day in 0..6) { // Last 7 days
            val date = dateFormat.format(calendar.time)
            val dayMood = moodData.find { it.date == date }?.mood ?: 0
            val dayOfWeek = dayNames[calendar.get(Calendar.DAY_OF_WEEK) - 1]
            
            days.add(MoodTrend(date, dayMood.toDouble(), dayOfWeek))
            calendar.add(Calendar.DAY_OF_MONTH, -1)
        }
        
        return days.reversed()
    }
    
    private fun calculateHydrationTrend(hydrationData: List<HydrationRecord>): List<HydrationTrend> {
        val calendar = Calendar.getInstance()
        val days = mutableListOf<HydrationTrend>()
        
        for (day in 0..6) { // Last 7 days
            val date = dateFormat.format(calendar.time)
            val dayHydration = hydrationData.find { it.date == date }
            val amount = dayHydration?.amount ?: 0
            val goal = dayHydration?.goal ?: 2000
            val percentage = if (goal > 0) (amount.toDouble() / goal) * 100 else 0.0
            
            days.add(HydrationTrend(date, amount, goal, percentage))
            calendar.add(Calendar.DAY_OF_MONTH, -1)
        }
        
        return days.reversed()
    }
    
    // Generate sample data for demonstration
    fun generateSampleData(context: Context) {
        val calendar = Calendar.getInstance()
        val habits = listOf("Morning Exercise", "Read Books", "Meditation", "Drink Water", "Sleep Early")
        
        // Generate last 30 days of sample data
        for (day in 0..29) {
            calendar.add(Calendar.DAY_OF_MONTH, -day)
            val date = dateFormat.format(calendar.time)
            
            // Sample habit data
            habits.forEach { habit ->
                val completed = Random.nextInt(0, 100) > 30 // 70% completion rate
                saveHabitCompletion(context, habit, completed)
            }
            
            // Sample mood data
            val mood = Random.nextInt(1, 6)
            saveMoodData(context, mood, "Sample mood for $date")
            
            // Sample hydration data
            val waterAmount = Random.nextInt(800, 3001)
            saveHydrationData(context, waterAmount)
            
            // Sample sleep data
            val sleepHours = Random.nextDouble(6.0, 9.0)
            val sleepQuality = Random.nextInt(1, 6)
            saveSleepData(context, sleepHours, sleepQuality)
        }
    }
    
    // New method to get real analytics data from WellnessDatabase
    fun getRealAnalyticsSummary(context: Context): AnalyticsSummary {
        val wellnessDatabase = WellnessDatabase(context)
        val realHabits = wellnessDatabase.getActiveHabits()
        val realHabitEntries = wellnessDatabase.getHabitEntries()
        
        // Get additional data from analytics storage
        val moodData = getMoodData(context)
        val hydrationData = getHydrationData(context)
        val sleepData = getSleepData(context)
        
        // Calculate real analytics from actual habit data
        val totalHabits = realHabits.size
        val completedHabits = realHabitEntries.count { it.completedValue > 0 }
        
        // Calculate current streak from real habit entries
        val currentStreak = calculateRealStreak(realHabitEntries)
        
        val averageMood = moodData.map { it.mood }.average().takeIf { !it.isNaN() } ?: 0.0
        val totalWaterIntake = hydrationData.sumOf { it.amount }
        val averageSleep = sleepData.map { it.hours }.average().takeIf { !it.isNaN() } ?: 0.0
        
        // Calculate weekly progress from real data
        val weeklyProgress = calculateRealWeeklyProgress(realHabitEntries)
        
        // Calculate mood trend from real data
        val moodTrend = calculateRealMoodTrend(moodData)
        
        // Calculate hydration trend from real data
        val hydrationTrend = calculateRealHydrationTrend(hydrationData)
        
        // Calculate top habits from real data
        val topHabits = calculateRealTopHabits(realHabits, realHabitEntries)
        
        return AnalyticsSummary(
            totalHabits = totalHabits,
            completedHabits = completedHabits,
            currentStreak = currentStreak,
            averageMood = averageMood,
            totalWaterIntake = totalWaterIntake,
            averageSleep = averageSleep,
            weeklyProgress = weeklyProgress,
            moodTrend = moodTrend,
            hydrationTrend = hydrationTrend,
            topHabits = topHabits
        )
    }
    
    private fun calculateRealStreak(habitEntries: List<com.sliit.habitapp.data.HabitEntry>): Int {
        val calendar = Calendar.getInstance()
        var streak = 0
        
        // Check last 30 days for consecutive completions
        for (i in 0..29) {
            val date = dateFormat.format(calendar.time)
            val dayEntries = habitEntries.filter { it.date == date }
            
            if (dayEntries.isEmpty()) break
            
            val allCompleted = dayEntries.all { it.completedValue > 0 }
            if (allCompleted) {
                streak++
            } else {
                break
            }
            
            calendar.add(Calendar.DAY_OF_MONTH, -1)
        }
        
        return streak
    }
    
    private fun calculateRealWeeklyProgress(habitEntries: List<com.sliit.habitapp.data.HabitEntry>): List<WeeklyProgress> {
        val calendar = Calendar.getInstance()
        val weeks = mutableListOf<WeeklyProgress>()
        
        // Calculate last 4 weeks
        for (week in 0..3) {
            calendar.add(Calendar.WEEK_OF_YEAR, -week)
            val startOfWeek = calendar.time
            calendar.add(Calendar.DAY_OF_YEAR, 6)
            val endOfWeek = calendar.time
            calendar.add(Calendar.DAY_OF_YEAR, -6)
            
            val weekEntries = habitEntries.filter { entry ->
                val entryDate = dateFormat.parse(entry.date)
                entryDate != null && entryDate.after(startOfWeek) && entryDate.before(endOfWeek)
            }
            
            val totalEntries = weekEntries.size
            val completedEntries = weekEntries.count { it.completedValue > 0 }
            val completionRate = if (totalEntries > 0) (completedEntries.toDouble() / totalEntries) * 100 else 0.0
            
            weeks.add(WeeklyProgress(
                week = SimpleDateFormat("MMM dd", Locale.getDefault()).format(startOfWeek),
                completionRate = completionRate,
                habitsCompleted = completedEntries,
                totalHabits = totalEntries
            ))
        }
        
        return weeks.reversed()
    }
    
    private fun calculateRealMoodTrend(moodData: List<MoodRecord>): List<MoodTrend> {
        val calendar = Calendar.getInstance()
        val trend = mutableListOf<MoodTrend>()
        
        // Calculate last 7 days
        for (day in 0..6) {
            val date = dateFormat.format(calendar.time)
            val dayMoods = moodData.filter { it.date == date }
            val averageMood = if (dayMoods.isNotEmpty()) {
                dayMoods.map { it.mood }.average()
            } else {
                0.0
            }
            
            trend.add(MoodTrend(
                date = date,
                mood = averageMood,
                dayOfWeek = SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.time)
            ))
            
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        return trend.reversed()
    }
    
    private fun calculateRealHydrationTrend(hydrationData: List<HydrationRecord>): List<HydrationTrend> {
        val calendar = Calendar.getInstance()
        val trend = mutableListOf<HydrationTrend>()
        
        // Calculate last 7 days
        for (day in 0..6) {
            val date = dateFormat.format(calendar.time)
            val dayHydration = hydrationData.filter { it.date == date }
            val totalWater = dayHydration.sumOf { it.amount }
            val dailyGoal = 2000 // Default daily goal
            val percentage = if (dailyGoal > 0) (totalWater.toDouble() / dailyGoal) * 100 else 0.0
            
            trend.add(HydrationTrend(
                date = date,
                amount = totalWater,
                goal = dailyGoal,
                percentage = percentage.coerceAtMost(100.0)
            ))
            
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        return trend.reversed()
    }
    
    private fun calculateRealTopHabits(habits: List<com.sliit.habitapp.data.Habit>, habitEntries: List<com.sliit.habitapp.data.HabitEntry>): List<HabitPerformance> {
        return habits.map { habit ->
            val entries = habitEntries.filter { it.habitId == habit.id }
            val totalDays = entries.size
            val completedDays = entries.count { it.completedValue > 0 }
            val completionRate = if (totalDays > 0) (completedDays.toDouble() / totalDays) * 100 else 0.0
            
            // Calculate streak for this specific habit
            val streak = calculateHabitStreak(entries)
            
            HabitPerformance(
                habitName = habit.title,
                streak = streak,
                totalDays = totalDays,
                completionRate = completionRate
            )
        }.sortedByDescending { it.completionRate }
    }
    
    private fun calculateHabitStreak(entries: List<com.sliit.habitapp.data.HabitEntry>): Int {
        val calendar = Calendar.getInstance()
        var streak = 0
        
        // Check last 30 days for consecutive completions of this specific habit
        for (i in 0..29) {
            val date = dateFormat.format(calendar.time)
            val dayEntry = entries.find { it.date == date }
            
            if (dayEntry == null) break
            
            if (dayEntry.completedValue > 0) {
                streak++
            } else {
                break
            }
            
            calendar.add(Calendar.DAY_OF_MONTH, -1)
        }
        
        return streak
    }
}
