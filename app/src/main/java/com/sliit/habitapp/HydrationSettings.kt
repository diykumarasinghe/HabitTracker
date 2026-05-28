package com.sliit.habitapp

data class HydrationSettings(
    val isEnabled: Boolean = false,
    val intervalMinutes: Int = 60,
    val customIntervalMinutes: Int = 30
)
