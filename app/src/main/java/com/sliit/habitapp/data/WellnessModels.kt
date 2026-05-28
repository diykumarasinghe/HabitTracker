package com.sliit.habitapp.data

import java.text.SimpleDateFormat
import java.util.*

// Enhanced Habit Model with CRUD capabilities
data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val category: HabitCategory = HabitCategory.HEALTH,
    val priority: HabitPriority = HabitPriority.MEDIUM,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val targetValue: Int = 1, // How many times per frequency period
    val unit: String = "times", // times, minutes, glasses, etc.
    val isActive: Boolean = true,
    val reminderTime: String? = null, // HH:mm format
    val streakCount: Int = 0,
    val bestStreak: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val color: String = "#4CAF50"
)

data class User(
    val id: String = UUID.randomUUID().toString(),
    val email: String,
    val name: String,
    val profileImage: String? = null,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val height: Int? = null, // in cm
    val weight: Int? = null, // in kg
    val dailyWaterGoal: Int = 2000, // in ml
    val notificationEnabled: Boolean = true,
    val theme: String = "ocean",
    val createdAt: Long = System.currentTimeMillis(),
    val lastLogin: Long = System.currentTimeMillis()
)

data class HabitEntry(
    val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val timestamp: Long = System.currentTimeMillis(),
    val completedValue: Int = 1,
    val notes: String = "",
    val mood: Int = 3, // 1-5 scale
    val difficulty: Int = 3 // 1-5 scale
)

enum class HabitCategory(val displayName: String, val color: String) {
    HEALTH("Health", "#4CAF50"),
    FITNESS("Fitness", "#2196F3"),
    MENTAL("Mental", "#9C27B0"),
    SOCIAL("Social", "#FF5722"),
    LEARNING("Learning", "#FF9800"),
    PRODUCTIVITY("Productivity", "#607D8B"),
    CREATIVE("Creative", "#E91E63"),
    SPIRITUAL("Spiritual", "#795548"),
    PERSONAL("Personal", "#FF6B35")
}

enum class HabitPriority(val displayName: String, val level: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    CRITICAL("Critical", 4)
}

enum class HabitFrequency(val displayName: String, val days: Int) {
    DAILY("Daily", 1),
    WEEKLY("Weekly", 7),
    MONTHLY("Monthly", 30),
    CUSTOM("Custom", 1)
}

// Enhanced Mood Model
data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val timestamp: Long = System.currentTimeMillis(),
    val moodValue: Int, // 1-5 scale
    val emoji: String = "😐",
    val energy: Int = 3, // 1-5 scale
    val stress: Int = 3, // 1-5 scale
    val sleep: Int = 3, // 1-5 scale
    val notes: String = "",
    val tags: List<String> = emptyList(),
    val weather: String? = null,
    val activities: List<String> = emptyList()
) {
    fun getMoodText(): String {
        return when (moodValue) {
            5 -> "Excellent"
            4 -> "Good"
            3 -> "Neutral"
            2 -> "Bad"
            1 -> "Terrible"
            else -> "Unknown"
        }
    }
}

// Sleep Tracking Model
data class SleepEntry(
    val id: String = UUID.randomUUID().toString(),
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val bedtime: String, // HH:mm format
    val wakeTime: String, // HH:mm format
    val totalSleepHours: Double,
    val sleepQuality: Int = 3, // 1-5 scale
    val deepSleepHours: Double = 0.0,
    val lightSleepHours: Double = 0.0,
    val remSleepHours: Double = 0.0,
    val awakeMinutes: Int = 0,
    val notes: String = "",
    val sleepAids: List<String> = emptyList(),
    val disturbances: List<String> = emptyList()
)

// Exercise Tracking Model
data class ExerciseEntry(
    val id: String = UUID.randomUUID().toString(),
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val timestamp: Long = System.currentTimeMillis(),
    val exerciseType: ExerciseType,
    val duration: Int, // in minutes
    val intensity: ExerciseIntensity,
    val caloriesBurned: Int? = null,
    val distance: Double? = null, // in km
    val notes: String = "",
    val heartRateAvg: Int? = null,
    val heartRateMax: Int? = null,
    val mood: Int = 3 // 1-5 scale
)

enum class ExerciseType(val displayName: String, val color: String) {
    CARDIO("Cardio", "#F44336"),
    STRENGTH("Strength Training", "#FF5722"),
    FLEXIBILITY("Flexibility", "#FF9800"),
    BALANCE("Balance", "#FFC107"),
    SPORTS("Sports", "#4CAF50"),
    YOGA("Yoga", "#9C27B0"),
    PILATES("Pilates", "#2196F3"),
    DANCE("Dance", "#E91E63"),
    WALKING("Walking", "#607D8B"),
    RUNNING("Running", "#795548"),
    CYCLING("Cycling", "#FF6B35"),
    SWIMMING("Swimming", "#00BCD4"),
    OTHER("Other", "#9E9E9E")
}

enum class ExerciseIntensity(val displayName: String, val level: Int) {
    VERY_LIGHT("Very Light", 1),
    LIGHT("Light", 2),
    MODERATE("Moderate", 3),
    VIGOROUS("Vigorous", 4),
    MAXIMUM("Maximum", 5)
}

// Enhanced Nutrition Tracking Model
data class NutritionEntry(
    val id: String = UUID.randomUUID().toString(),
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val timestamp: Long = System.currentTimeMillis(),
    val mealType: MealType,
    val foodItems: List<FoodItem>,
    val totalCalories: Int,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,
    val totalFiber: Double = 0.0,
    val totalSugar: Double = 0.0,
    val totalSodium: Double = 0.0,
    val notes: String = "",
    val mood: Int = 3, // 1-5 scale
    val imagePath: String? = null
)

// Enhanced Food Item Model
data class FoodItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val brand: String = "",
    val quantity: Double,
    val unit: String,
    val calories: Int,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
    val sugar: Double = 0.0,
    val sodium: Double = 0.0,
    val category: FoodCategory = FoodCategory.OTHER,
    val barcode: String? = null,
    val imagePath: String? = null,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// Food Database Model
data class FoodDatabase(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val brand: String = "",
    val category: FoodCategory = FoodCategory.OTHER,
    val caloriesPer100g: Int,
    val proteinPer100g: Double = 0.0,
    val carbsPer100g: Double = 0.0,
    val fatPer100g: Double = 0.0,
    val fiberPer100g: Double = 0.0,
    val sugarPer100g: Double = 0.0,
    val sodiumPer100g: Double = 0.0,
    val barcode: String? = null,
    val imagePath: String? = null,
    val isVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// Food Categories
enum class FoodCategory(val displayName: String, val color: String, val icon: String) {
    FRUITS("Fruits", "#10B981", "🍎"),
    VEGETABLES("Vegetables", "#10B981", "🥬"),
    GRAINS("Grains", "#F59E0B", "🌾"),
    PROTEIN("Protein", "#EF4444", "🥩"),
    DAIRY("Dairy", "#FBBF24", "🥛"),
    NUTS_SEEDS("Nuts & Seeds", "#8B5CF6", "🥜"),
    BEVERAGES("Beverages", "#0EA5E9", "🥤"),
    SNACKS("Snacks", "#F97316", "🍿"),
    DESSERTS("Desserts", "#EC4899", "🍰"),
    CONDIMENTS("Condiments", "#64748B", "🧂"),
    FAST_FOOD("Fast Food", "#EF4444", "🍔"),
    OTHER("Other", "#94A3B8", "🍽️")
}

enum class MealType(val displayName: String, val icon: String, val color: String) {
    BREAKFAST("Breakfast", "🌅", "#F59E0B"),
    LUNCH("Lunch", "☀️", "#10B981"),
    DINNER("Dinner", "🌙", "#6366F1"),
    SNACK("Snack", "🍎", "#8B5CF6"),
    PRE_WORKOUT("Pre-Workout", "💪", "#EF4444"),
    POST_WORKOUT("Post-Workout", "🏃", "#F97316")
}

// Meal Planning Model
data class MealPlan(
    val id: String = UUID.randomUUID().toString(),
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val meals: List<PlannedMeal>,
    val totalCalories: Int = 0,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class PlannedMeal(
    val id: String = UUID.randomUUID().toString(),
    val mealType: MealType,
    val plannedFoods: List<PlannedFood>,
    val targetCalories: Int = 0,
    val actualCalories: Int = 0,
    val isCompleted: Boolean = false,
    val scheduledTime: String? = null // HH:mm format
)

data class PlannedFood(
    val id: String = UUID.randomUUID().toString(),
    val foodDatabaseId: String,
    val foodName: String,
    val plannedQuantity: Double,
    val unit: String,
    val actualQuantity: Double = 0.0,
    val isCompleted: Boolean = false
)

// Food Goals and Targets
data class NutritionGoal(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "default",
    val dailyCalories: Int = 2000,
    val dailyProtein: Double = 150.0, // grams
    val dailyCarbs: Double = 250.0, // grams
    val dailyFat: Double = 65.0, // grams
    val dailyFiber: Double = 25.0, // grams
    val dailySugar: Double = 50.0, // grams
    val dailySodium: Double = 2300.0, // mg
    val waterGoal: Int = 2000, // ml
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// Food Search and Favorites
data class FoodSearchResult(
    val food: FoodDatabase,
    val relevanceScore: Double = 0.0,
    val isFavorite: Boolean = false
)

data class FavoriteFood(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "default",
    val foodDatabaseId: String,
    val foodName: String,
    val addedAt: Long = System.currentTimeMillis()
)

// Barcode Scanning
data class BarcodeResult(
    val barcode: String,
    val foodName: String?,
    val brand: String?,
    val nutritionInfo: FoodDatabase?,
    val isFound: Boolean = false,
    val errorMessage: String? = null
)

// Enhanced Hydration Model
data class HydrationEntry(
    val id: String = UUID.randomUUID().toString(),
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val timestamp: Long = System.currentTimeMillis(),
    val amount: Int, // in ml
    val goal: Int = 2000, // daily goal in ml
    val percentage: Int = 0, // percentage of goal achieved
    val drinkType: DrinkType = DrinkType.WATER,
    val notes: String = ""
)

enum class DrinkType(val displayName: String, val color: String) {
    WATER("Water", "#00BCD4"),
    TEA("Tea", "#4CAF50"),
    COFFEE("Coffee", "#795548"),
    JUICE("Juice", "#FF9800"),
    SODA("Soda", "#F44336"),
    SPORTS_DRINK("Sports Drink", "#2196F3"),
    ENERGY_DRINK("Energy Drink", "#FF5722"),
    MILK("Milk", "#FFFFFF"),
    OTHER("Other", "#9E9E9E")
}

// Goals and Targets
data class WellnessGoal(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val category: GoalCategory,
    val targetValue: Double,
    val currentValue: Double = 0.0,
    val unit: String,
    val deadline: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val milestones: List<GoalMilestone> = emptyList()
)

data class GoalMilestone(
    val id: String = UUID.randomUUID().toString(),
    val goalId: String,
    val title: String,
    val targetValue: Double,
    val currentValue: Double = 0.0,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

enum class GoalCategory(val displayName: String, val color: String) {
    HABIT("Habit", "#4CAF50"),
    FITNESS("Fitness", "#2196F3"),
    NUTRITION("Nutrition", "#FF9800"),
    SLEEP("Sleep", "#9C27B0"),
    MOOD("Mood", "#FF5722"),
    WEIGHT("Weight", "#607D8B"),
    MEDITATION("Meditation", "#795548"),
    LEARNING("Learning", "#E91E63"),
    PRODUCTIVITY("Productivity", "#FF6B35"),
    SOCIAL("Social", "#00BCD4")
}

// Statistics and Analytics
data class WellnessStats(
    val date: String,
    val habitsCompleted: Int = 0,
    val totalHabits: Int = 0,
    val averageMood: Double = 0.0,
    val totalSleepHours: Double = 0.0,
    val totalExerciseMinutes: Int = 0,
    val totalCaloriesBurned: Int = 0,
    val totalHydrationMl: Int = 0,
    val totalCaloriesConsumed: Int = 0,
    val streakDays: Int = 0,
    val wellnessScore: Int = 0 // 0-100
)

data class WeeklyReport(
    val weekStart: String,
    val weekEnd: String,
    val totalHabitsCompleted: Int,
    val totalHabitsPlanned: Int,
    val averageMood: Double,
    val totalSleepHours: Double,
    val totalExerciseMinutes: Int,
    val totalHydrationMl: Int,
    val totalCaloriesConsumed: Int,
    val totalCaloriesBurned: Int,
    val topPerformingHabits: List<String>,
    val areasForImprovement: List<String>,
    val weeklyInsights: List<String>
)

// Settings and Preferences
data class WellnessSettings(
    val userId: String = "default",
    val notificationsEnabled: Boolean = true,
    val habitRemindersEnabled: Boolean = true,
    val hydrationRemindersEnabled: Boolean = true,
    val sleepRemindersEnabled: Boolean = true,
    val defaultHabitReminderTime: String = "09:00",
    val defaultSleepReminderTime: String = "22:00",
    val defaultHydrationInterval: Int = 120, // minutes
    val dailyGoalCalories: Int = 2000,
    val dailyGoalWater: Int = 2000, // ml
    val dailyGoalSleep: Double = 8.0, // hours
    val weeklyGoalExercise: Int = 150, // minutes
    val theme: String = "light",
    val language: String = "en",
    val units: String = "metric", // metric or imperial
    val dataExportEnabled: Boolean = true,
    val analyticsEnabled: Boolean = true
)

// Progress Tracking
data class HabitProgress(
    val habitId: String,
    val date: String,
    val completedValue: Int,
    val targetValue: Int,
    val streakCount: Int,
    val isCompleted: Boolean
)

data class WellnessProgress(
    val date: String,
    val habitsProgress: List<HabitProgress>,
    val moodEntries: List<MoodEntry>,
    val sleepEntry: SleepEntry?,
    val exerciseEntries: List<ExerciseEntry>,
    val nutritionEntries: List<NutritionEntry>,
    val hydrationEntries: List<HydrationEntry>,
    val overallScore: Int = 0
)

// Export and Backup Models
data class WellnessDataExport(
    val exportDate: String,
    val exportVersion: String = "1.0",
    val userSettings: WellnessSettings,
    val habits: List<Habit>,
    val habitEntries: List<HabitEntry>,
    val moodEntries: List<MoodEntry>,
    val sleepEntries: List<SleepEntry>,
    val exerciseEntries: List<ExerciseEntry>,
    val nutritionEntries: List<NutritionEntry>,
    val hydrationEntries: List<HydrationEntry>,
    val goals: List<WellnessGoal>,
    val stats: List<WellnessStats>
)
