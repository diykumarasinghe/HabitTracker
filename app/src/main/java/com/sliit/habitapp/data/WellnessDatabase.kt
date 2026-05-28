package com.sliit.habitapp.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class WellnessDatabase(private val context: Context) {
    
    private val sharedPrefs: SharedPreferences = context.getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    // Habit Management
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPrefs.edit().putString("habits", json).apply()
    }
    
    fun getHabits(): List<Habit> {
        val json = sharedPrefs.getString("habits", null)
        return if (json != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun getActiveHabits(): List<Habit> {
        return getHabits().filter { it.isActive }
    }
    
    fun saveHabit(habit: Habit) {
        val habits = getHabits().toMutableList()
        val existingIndex = habits.indexOfFirst { it.id == habit.id }
        
        if (existingIndex >= 0) {
            habits[existingIndex] = habit.copy(updatedAt = System.currentTimeMillis())
        } else {
            habits.add(habit)
        }
        
        saveHabits(habits)
    }
    
    fun deleteHabit(habitId: String) {
        val habits = getHabits().toMutableList()
        habits.removeAll { it.id == habitId }
        saveHabits(habits)
        
        // Also delete related entries
        deleteHabitEntries(habitId)
    }
    
    // Habit Entries Management
    fun saveHabitEntries(entries: List<HabitEntry>) {
        val json = gson.toJson(entries)
        sharedPrefs.edit().putString("habitEntries", json).apply()
    }
    
    fun getHabitEntries(): List<HabitEntry> {
        val json = sharedPrefs.getString("habitEntries", null)
        return if (json != null) {
            val type = object : TypeToken<List<HabitEntry>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun getHabitEntriesByHabit(habitId: String): List<HabitEntry> {
        return getHabitEntries().filter { it.habitId == habitId }
    }
    
    fun getHabitEntriesByDate(date: String): List<HabitEntry> {
        return getHabitEntries().filter { it.date == date }
    }
    
    fun saveHabitEntry(entry: HabitEntry) {
        val entries = getHabitEntries().toMutableList()
        val existingIndex = entries.indexOfFirst { it.id == entry.id }
        
        if (existingIndex >= 0) {
            entries[existingIndex] = entry
        } else {
            entries.add(entry)
        }
        
        saveHabitEntries(entries)
        updateHabitStreak(entry.habitId)
    }
    
    private fun deleteHabitEntries(habitId: String) {
        val entries = getHabitEntries().toMutableList()
        entries.removeAll { it.habitId == habitId }
        saveHabitEntries(entries)
    }
    
    private fun updateHabitStreak(habitId: String) {
        val habit = getHabits().find { it.id == habitId } ?: return
        val entries = getHabitEntriesByHabit(habitId).sortedByDescending { it.date }
        
        var streakCount = 0
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        for (entry in entries) {
            val entryDate = dateFormat.parse(entry.date) ?: continue
            calendar.time = entryDate
            
            val dayEntries = getHabitEntriesByDate(entry.date).filter { it.habitId == habitId }
            val completedValue = dayEntries.sumOf { it.completedValue }
            
            if (completedValue >= habit.targetValue) {
                streakCount++
            } else {
                break
            }
        }
        
        val updatedHabit = habit.copy(
            streakCount = streakCount,
            bestStreak = maxOf(habit.bestStreak, streakCount)
        )
        saveHabit(updatedHabit)
    }
    
    // Mood Management
    fun saveMoodEntries(entries: List<MoodEntry>) {
        val json = gson.toJson(entries)
        sharedPrefs.edit().putString("moodEntries", json).apply()
    }
    
    fun getMoodEntries(): List<MoodEntry> {
        val json = sharedPrefs.getString("moodEntries", null)
        return if (json != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun getMoodEntries(date: String): List<MoodEntry> {
        return getMoodEntries().filter { it.date == date }
    }
    
    fun saveMoodEntry(entry: MoodEntry) {
        val entries = getMoodEntries().toMutableList()
        val existingIndex = entries.indexOfFirst { it.id == entry.id }
        
        if (existingIndex >= 0) {
            entries[existingIndex] = entry
        } else {
            entries.add(entry)
        }
        
        saveMoodEntries(entries)
    }
    
    fun deleteMoodEntry(entryId: String) {
        val entries = getMoodEntries().toMutableList()
        entries.removeAll { it.id == entryId }
        saveMoodEntries(entries)
    }
    
    fun updateMoodEntry(entry: MoodEntry) {
        saveMoodEntry(entry) // saveMoodEntry already handles updates
    }
    
    // Sleep Management
    fun saveSleepEntries(entries: List<SleepEntry>) {
        val json = gson.toJson(entries)
        sharedPrefs.edit().putString("sleepEntries", json).apply()
    }
    
    fun getSleepEntries(): List<SleepEntry> {
        val json = sharedPrefs.getString("sleepEntries", null)
        return if (json != null) {
            val type = object : TypeToken<List<SleepEntry>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun getSleepEntry(date: String): SleepEntry? {
        return getSleepEntries().find { it.date == date }
    }
    
    fun saveSleepEntry(entry: SleepEntry) {
        val entries = getSleepEntries().toMutableList()
        val existingIndex = entries.indexOfFirst { it.id == entry.id }
        
        if (existingIndex >= 0) {
            entries[existingIndex] = entry
        } else {
            entries.add(entry)
        }
        
        saveSleepEntries(entries)
    }
    
    fun deleteSleepEntry(entryId: String) {
        val entries = getSleepEntries().toMutableList()
        entries.removeAll { it.id == entryId }
        saveSleepEntries(entries)
    }
    
    // Exercise Management
    fun saveExerciseEntries(entries: List<ExerciseEntry>) {
        val json = gson.toJson(entries)
        sharedPrefs.edit().putString("exerciseEntries", json).apply()
    }
    
    fun getExerciseEntries(): List<ExerciseEntry> {
        val json = sharedPrefs.getString("exerciseEntries", null)
        return if (json != null) {
            val type = object : TypeToken<List<ExerciseEntry>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun getExerciseEntries(date: String): List<ExerciseEntry> {
        return getExerciseEntries().filter { it.date == date }
    }
    
    fun saveExerciseEntry(entry: ExerciseEntry) {
        val entries = getExerciseEntries().toMutableList()
        val existingIndex = entries.indexOfFirst { it.id == entry.id }
        
        if (existingIndex >= 0) {
            entries[existingIndex] = entry
        } else {
            entries.add(entry)
        }
        
        saveExerciseEntries(entries)
    }
    
    fun deleteExerciseEntry(entryId: String) {
        val entries = getExerciseEntries().toMutableList()
        entries.removeAll { it.id == entryId }
        saveExerciseEntries(entries)
    }
    
    // Nutrition Management
    fun saveNutritionEntries(entries: List<NutritionEntry>) {
        val json = gson.toJson(entries)
        sharedPrefs.edit().putString("nutritionEntries", json).apply()
    }
    
    fun getNutritionEntries(): List<NutritionEntry> {
        val json = sharedPrefs.getString("nutritionEntries", null)
        return if (json != null) {
            val type = object : TypeToken<List<NutritionEntry>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun getNutritionEntries(date: String): List<NutritionEntry> {
        return getNutritionEntries().filter { it.date == date }
    }
    
    fun saveNutritionEntry(entry: NutritionEntry) {
        val entries = getNutritionEntries().toMutableList()
        val existingIndex = entries.indexOfFirst { it.id == entry.id }
        
        if (existingIndex >= 0) {
            entries[existingIndex] = entry
        } else {
            entries.add(entry)
        }
        
        saveNutritionEntries(entries)
    }
    
    fun deleteNutritionEntry(entryId: String) {
        val entries = getNutritionEntries().toMutableList()
        entries.removeAll { it.id == entryId }
        saveNutritionEntries(entries)
    }
    
    // Hydration Management
    fun saveHydrationEntries(entries: List<HydrationEntry>) {
        val json = gson.toJson(entries)
        sharedPrefs.edit().putString("hydrationEntries", json).apply()
    }
    
    fun getHydrationEntries(): List<HydrationEntry> {
        val json = sharedPrefs.getString("hydrationEntries", null)
        return if (json != null) {
            val type = object : TypeToken<List<HydrationEntry>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun getHydrationEntries(date: String): List<HydrationEntry> {
        return getHydrationEntries().filter { it.date == date }
    }
    
    fun saveHydrationEntry(entry: HydrationEntry) {
        val entries = getHydrationEntries().toMutableList()
        val existingIndex = entries.indexOfFirst { it.id == entry.id }
        
        if (existingIndex >= 0) {
            entries[existingIndex] = entry
        } else {
            entries.add(entry)
        }
        
        saveHydrationEntries(entries)
    }
    
    // Goals Management
    fun saveGoals(goals: List<WellnessGoal>) {
        val json = gson.toJson(goals)
        sharedPrefs.edit().putString("goals", json).apply()
    }
    
    fun getGoals(): List<WellnessGoal> {
        val json = sharedPrefs.getString("goals", null)
        return if (json != null) {
            val type = object : TypeToken<List<WellnessGoal>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun saveGoal(goal: WellnessGoal) {
        val goals = getGoals().toMutableList()
        val existingIndex = goals.indexOfFirst { it.id == goal.id }
        
        if (existingIndex >= 0) {
            goals[existingIndex] = goal.copy(updatedAt = System.currentTimeMillis())
        } else {
            goals.add(goal)
        }
        
        saveGoals(goals)
    }
    
    fun deleteGoal(goalId: String) {
        val goals = getGoals().toMutableList()
        goals.removeAll { it.id == goalId }
        saveGoals(goals)
    }
    
    // Settings Management
    fun saveSettings(settings: WellnessSettings) {
        val json = gson.toJson(settings)
        sharedPrefs.edit().putString("wellnessSettings", json).apply()
    }
    
    fun getSettings(): WellnessSettings {
        val json = sharedPrefs.getString("wellnessSettings", null)
        return if (json != null) {
            gson.fromJson(json, WellnessSettings::class.java)
        } else {
            WellnessSettings() // Default settings
        }
    }
    
    // Statistics and Analytics
    fun getWellnessStats(date: String): WellnessStats {
        val habits = getActiveHabits()
        val habitEntries = getHabitEntriesByDate(date)
        val moodEntries = getMoodEntries(date)
        val sleepEntry = getSleepEntry(date)
        val exerciseEntries = getExerciseEntries(date)
        val nutritionEntries = getNutritionEntries(date)
        val hydrationEntries = getHydrationEntries(date)
        
        val habitsCompleted = habitEntries.count { entry ->
            val habit = habits.find { it.id == entry.habitId }
            habit != null && entry.completedValue >= habit.targetValue
        }
        
        val averageMood = if (moodEntries.isNotEmpty()) {
            moodEntries.map { it.moodValue }.average()
        } else 0.0
        
        val totalSleepHours = sleepEntry?.totalSleepHours ?: 0.0
        val totalExerciseMinutes = exerciseEntries.sumOf { it.duration }
        val totalCaloriesBurned = exerciseEntries.sumOf { it.caloriesBurned ?: 0 }
        val totalHydrationMl = hydrationEntries.sumOf { it.amount }
        val totalCaloriesConsumed = nutritionEntries.sumOf { it.totalCalories }
        
        val wellnessScore = calculateWellnessScore(
            habitsCompleted, habits.size, averageMood, totalSleepHours,
            totalExerciseMinutes, totalHydrationMl
        )
        
        return WellnessStats(
            date = date,
            habitsCompleted = habitsCompleted,
            totalHabits = habits.size,
            averageMood = averageMood,
            totalSleepHours = totalSleepHours,
            totalExerciseMinutes = totalExerciseMinutes,
            totalCaloriesBurned = totalCaloriesBurned,
            totalHydrationMl = totalHydrationMl,
            totalCaloriesConsumed = totalCaloriesConsumed,
            wellnessScore = wellnessScore
        )
    }
    
    // Clear all data
    fun clearAllData() {
        val editor = sharedPrefs.edit()
        editor.clear()
        editor.apply()
    }
    
    private fun calculateWellnessScore(
        habitsCompleted: Int,
        totalHabits: Int,
        averageMood: Double,
        totalSleepHours: Double,
        totalExerciseMinutes: Int,
        totalHydrationMl: Int
    ): Int {
        var score = 0
        
        // Habit completion score (40 points max)
        if (totalHabits > 0) {
            val habitScore = (habitsCompleted.toDouble() / totalHabits) * 40
            score += habitScore.toInt()
        }
        
        // Mood score (20 points max)
        val moodScore = (averageMood / 5.0) * 20
        score += moodScore.toInt()
        
        // Sleep score (20 points max)
        val sleepScore = (totalSleepHours / 8.0) * 20
        score += minOf(sleepScore.toInt(), 20)
        
        // Exercise score (10 points max)
        val exerciseScore = (totalExerciseMinutes / 30.0) * 10
        score += minOf(exerciseScore.toInt(), 10)
        
        // Hydration score (10 points max)
        val hydrationScore = (totalHydrationMl / 2000.0) * 10
        score += minOf(hydrationScore.toInt(), 10)
        
        return minOf(score, 100)
    }
    
    // Data Export
    fun exportAllData(): WellnessDataExport {
        return WellnessDataExport(
            exportDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
            userSettings = getSettings(),
            habits = getHabits(),
            habitEntries = getHabitEntries(),
            moodEntries = getMoodEntries(),
            sleepEntries = getSleepEntries(),
            exerciseEntries = getExerciseEntries(),
            nutritionEntries = getNutritionEntries(),
            hydrationEntries = getHydrationEntries(),
            goals = getGoals(),
            stats = listOf() // Calculate stats for the export period
        )
    }
    
    // Data Import
    fun importData(data: WellnessDataExport) {
        saveHabits(data.habits)
        saveHabitEntries(data.habitEntries)
        saveMoodEntries(data.moodEntries)
        saveSleepEntries(data.sleepEntries)
        saveExerciseEntries(data.exerciseEntries)
        saveNutritionEntries(data.nutritionEntries)
        saveHydrationEntries(data.hydrationEntries)
        saveGoals(data.goals)
        saveSettings(data.userSettings)
    }
}
