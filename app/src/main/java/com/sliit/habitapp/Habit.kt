package com.sliit.habitapp

import java.text.SimpleDateFormat
import java.util.*

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    var isCompleted: Boolean = false,
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
)

data class HabitProgress(
    val date: String,
    val completedHabits: Int,
    val totalHabits: Int
) {
    val percentage: Int
        get() = if (totalHabits > 0) (completedHabits * 100) / totalHabits else 0
}
