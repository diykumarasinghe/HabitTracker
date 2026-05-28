package com.sliit.habitapp

import java.text.SimpleDateFormat
import java.util.*

data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val emoji: String,
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val time: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String? = null
) {
    val moodValue: Int
        get() = when (emoji) {
            "😃" -> 5 // Excited
            "🙂" -> 4 // Happy
            "😐" -> 3 // Neutral
            "😔" -> 2 // Sad
            "😡" -> 1 // Angry
            else -> 3
        }
}
