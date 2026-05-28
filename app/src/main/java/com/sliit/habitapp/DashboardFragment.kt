package com.sliit.habitapp

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.sliit.habitapp.data.*
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {
    
    private lateinit var tvWellnessScore: TextView
    private lateinit var progressBarWellness: ProgressBar
    private lateinit var tvHabitsCompleted: TextView
    private lateinit var tvAvgMood: TextView
    private lateinit var tvSleepHours: TextView
    private lateinit var tvExerciseMinutes: TextView
    private lateinit var tvHydrationMl: TextView
    private lateinit var lineChart: LineChart
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnRefresh: MaterialButton
    private lateinit var btnTestNotification: MaterialButton
    private lateinit var tvLastUpdate: TextView
    
    private lateinit var wellnessDatabase: WellnessDatabase
    private lateinit var insightsAdapter: InsightsAdapter
    private val insightsList = mutableListOf<Insight>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupDatabase()
        setupRecyclerView()
        setupChart()
        loadDashboardData()
        animateViews()
        
        btnRefresh.setOnClickListener {
            loadDashboardData()
            animateRefresh()
        }
        
        btnTestNotification.setOnClickListener {
            val notificationManager = NotificationManager(requireContext())
            notificationManager.createNotificationChannel()
            notificationManager.showTestNotification()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh data when fragment becomes visible
        loadDashboardData()
    }
    
    private fun initViews(view: View) {
        tvWellnessScore = view.findViewById(R.id.tvWellnessScore)
        progressBarWellness = view.findViewById(R.id.progressBarWellness)
        tvHabitsCompleted = view.findViewById(R.id.tvHabitsCompleted)
        tvAvgMood = view.findViewById(R.id.tvAvgMood)
        tvSleepHours = view.findViewById(R.id.tvSleepHours)
        tvExerciseMinutes = view.findViewById(R.id.tvExerciseMinutes)
        tvHydrationMl = view.findViewById(R.id.tvHydrationMl)
        lineChart = view.findViewById(R.id.lineChart)
        recyclerView = view.findViewById(R.id.recyclerView)
        btnRefresh = view.findViewById(R.id.btnRefresh)
        btnTestNotification = view.findViewById(R.id.btnTestNotification)
        tvLastUpdate = view.findViewById(R.id.tvLastUpdate)
    }
    
    private fun setupDatabase() {
        wellnessDatabase = WellnessDatabase(requireContext())
    }
    
    private fun setupRecyclerView() {
        insightsAdapter = InsightsAdapter(insightsList)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = insightsAdapter
    }
    
    private fun setupChart() {
        lineChart.description.isEnabled = false
        lineChart.setTouchEnabled(true)
        lineChart.isDragEnabled = true
        lineChart.setScaleEnabled(true)
        lineChart.setPinchZoom(true)
        
        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        
        lineChart.axisLeft.setDrawGridLines(false)
        lineChart.axisRight.isEnabled = false
        lineChart.legend.isEnabled = false
    }
    
    private fun loadDashboardData() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val stats = wellnessDatabase.getWellnessStats(today)
        
        updateWellnessScore(stats)
        updateQuickStats(stats)
        updateChart()
        generateInsights(stats)
        updateLastUpdateTime()
    }
    
    
    private fun updateWellnessScore(stats: WellnessStats) {
        val score = stats.wellnessScore
        tvWellnessScore.text = "$score/100"
        progressBarWellness.progress = score
        
        // Update score color based on value
        val scoreColor = when {
            score >= 80 -> requireContext().getColor(R.color.wellness_success)
            score >= 60 -> requireContext().getColor(R.color.wellness_warning)
            else -> requireContext().getColor(R.color.wellness_error)
        }
        tvWellnessScore.setTextColor(scoreColor)
    }
    
    private fun updateQuickStats(stats: WellnessStats) {
        // Habits completed
        if (stats.totalHabits > 0) {
            tvHabitsCompleted.text = "${stats.habitsCompleted}/${stats.totalHabits}"
        } else {
            tvHabitsCompleted.text = "No habits set"
        }
        
        // Average mood
        val moodText = if (stats.averageMood > 0) {
            String.format("%.1f/5.0", stats.averageMood)
        } else {
            "No mood data"
        }
        tvAvgMood.text = moodText
        
        // Sleep hours
        if (stats.totalSleepHours > 0) {
            tvSleepHours.text = String.format("%.1f hrs", stats.totalSleepHours)
        } else {
            tvSleepHours.text = "No sleep data"
        }
        
        // Exercise minutes
        if (stats.totalExerciseMinutes > 0) {
            tvExerciseMinutes.text = "${stats.totalExerciseMinutes} min"
        } else {
            tvExerciseMinutes.text = "No exercise data"
        }
        
        // Hydration
        if (stats.totalHydrationMl > 0) {
            tvHydrationMl.text = "${stats.totalHydrationMl} ml"
        } else {
            tvHydrationMl.text = "No hydration data"
        }
    }
    
    private fun updateChart() {
        val last7Days = getLast7DaysWellnessData()
        
        if (last7Days.isEmpty() || last7Days.all { it == 0 }) {
            // Show empty state
            lineChart.clear()
            lineChart.invalidate()
            return
        }
        
        val entries = mutableListOf<Entry>()
        last7Days.forEachIndexed { index, score ->
            entries.add(Entry(index.toFloat(), score.toFloat()))
        }
        
        val dataSet = LineDataSet(entries, "Wellness Score").apply {
            color = requireContext().getColor(R.color.wellness_primary)
            setCircleColor(requireContext().getColor(R.color.wellness_primary))
            lineWidth = 3f
            circleRadius = 4f
            setDrawFilled(true)
            fillColor = requireContext().getColor(R.color.wellness_primary_20)
            fillAlpha = 100
        }
        
        val lineData = LineData(dataSet)
        lineChart.data = lineData
        lineChart.invalidate()
    }
    
    private fun getLast7DaysWellnessData(): List<Int> {
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<Int>()
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val stats = wellnessDatabase.getWellnessStats(dateStr)
            last7Days.add(stats.wellnessScore)
        }
        
        return last7Days
    }
    
    private fun generateInsights(stats: WellnessStats) {
        insightsList.clear()
        
        // Check if we have any data at all
        val hasAnyData = stats.totalHabits > 0 || stats.averageMood > 0 || stats.totalSleepHours > 0 || 
                        stats.totalExerciseMinutes > 0 || stats.totalHydrationMl > 0
        
        if (!hasAnyData) {
            insightsList.add(Insight(
                type = InsightType.INFO,
                title = "Welcome to Wellness Tracker!",
                message = "Start tracking your habits, mood, sleep, and exercise to see personalized insights here.",
                icon = "🌟"
            ))
            insightsAdapter.notifyDataSetChanged()
            return
        }
        
        // Habit insights
        if (stats.totalHabits > 0) {
            val habitRate = (stats.habitsCompleted.toDouble() / stats.totalHabits) * 100
            when {
                habitRate >= 80 -> {
                    insightsList.add(Insight(
                        type = InsightType.SUCCESS,
                        title = "Excellent Habit Completion!",
                        message = "You've completed ${stats.habitsCompleted} out of ${stats.totalHabits} habits today. Keep up the great work!",
                        icon = "🎯"
                    ))
                }
                habitRate >= 60 -> {
                    insightsList.add(Insight(
                        type = InsightType.INFO,
                        title = "Good Progress",
                        message = "You've completed ${stats.habitsCompleted} out of ${stats.totalHabits} habits. Try to be more consistent.",
                        icon = "📈"
                    ))
                }
                else -> {
                    insightsList.add(Insight(
                        type = InsightType.WARNING,
                        title = "Focus on Habits",
                        message = "You've only completed ${stats.habitsCompleted} out of ${stats.totalHabits} habits today. Consider reducing the number of habits.",
                        icon = "⚠️"
                    ))
                }
            }
        }
        
        // Mood insights
        if (stats.averageMood > 0) {
            when {
                stats.averageMood >= 4 -> {
                    insightsList.add(Insight(
                        type = InsightType.SUCCESS,
                        title = "Great Mood!",
                        message = "Your mood is excellent today (${String.format("%.1f", stats.averageMood)}/5). Whatever you're doing, keep it up!",
                        icon = "😊"
                    ))
                }
                stats.averageMood >= 3 -> {
                    insightsList.add(Insight(
                        type = InsightType.INFO,
                        title = "Good Mood",
                        message = "Your mood is good today. Consider what activities boost your mood.",
                        icon = "🙂"
                    ))
                }
                else -> {
                    insightsList.add(Insight(
                        type = InsightType.WARNING,
                        title = "Mood Could Be Better",
                        message = "Your mood seems low today. Try adding more mood-boosting activities or consider talking to someone.",
                        icon = "😔"
                    ))
                }
            }
        }
        
        // Sleep insights
        if (stats.totalSleepHours > 0) {
            val settings = wellnessDatabase.getSettings()
            val sleepGoal = settings.dailyGoalSleep
            val sleepRatio = stats.totalSleepHours / sleepGoal
            
            when {
                sleepRatio >= 1.0 -> {
                    insightsList.add(Insight(
                        type = InsightType.SUCCESS,
                        title = "Great Sleep!",
                        message = "You got ${String.format("%.1f", stats.totalSleepHours)} hours of sleep. You're meeting your sleep goal!",
                        icon = "😴"
                    ))
                }
                sleepRatio >= 0.8 -> {
                    insightsList.add(Insight(
                        type = InsightType.INFO,
                        title = "Good Sleep",
                        message = "You got ${String.format("%.1f", stats.totalSleepHours)} hours of sleep. Try to maintain a consistent sleep schedule.",
                        icon = "🌙"
                    ))
                }
                else -> {
                    insightsList.add(Insight(
                        type = InsightType.WARNING,
                        title = "Need More Sleep",
                        message = "You only got ${String.format("%.1f", stats.totalSleepHours)} hours of sleep. Prioritize getting more rest.",
                        icon = "😴"
                    ))
                }
            }
        } else {
            insightsList.add(Insight(
                type = InsightType.INFO,
                title = "Track Your Sleep",
                message = "Start logging your sleep to get personalized sleep insights and improve your wellness score.",
                icon = "🌙"
            ))
        }
        
        // Exercise insights
        if (stats.totalExerciseMinutes > 0) {
            val settings = wellnessDatabase.getSettings()
            val weeklyGoal = settings.weeklyGoalExercise
            val dailyGoal = weeklyGoal / 7
            val exerciseRatio = stats.totalExerciseMinutes.toDouble() / dailyGoal
            
            when {
                exerciseRatio >= 1.0 -> {
                    insightsList.add(Insight(
                        type = InsightType.SUCCESS,
                        title = "Excellent Exercise!",
                        message = "You exercised for ${stats.totalExerciseMinutes} minutes today. You're meeting your daily goal!",
                        icon = "💪"
                    ))
                }
                exerciseRatio >= 0.5 -> {
                    insightsList.add(Insight(
                        type = InsightType.INFO,
                        title = "Good Exercise",
                        message = "You exercised for ${stats.totalExerciseMinutes} minutes today. Try to increase duration or intensity.",
                        icon = "🏃"
                    ))
                }
                else -> {
                    insightsList.add(Insight(
                        type = InsightType.WARNING,
                        title = "Need More Exercise",
                        message = "You only exercised for ${stats.totalExerciseMinutes} minutes today. Try to incorporate more movement.",
                        icon = "🚶"
                    ))
                }
            }
        } else {
            insightsList.add(Insight(
                type = InsightType.INFO,
                title = "Start Exercising",
                message = "Log your exercise activities to track your fitness progress and improve your wellness score.",
                icon = "💪"
            ))
        }
        
        // Hydration insights
        if (stats.totalHydrationMl > 0) {
            val settings = wellnessDatabase.getSettings()
            val hydrationGoal = settings.dailyGoalWater
            val hydrationRatio = stats.totalHydrationMl.toDouble() / hydrationGoal
            
            when {
                hydrationRatio >= 1.0 -> {
                    insightsList.add(Insight(
                        type = InsightType.SUCCESS,
                        title = "Great Hydration!",
                        message = "You drank ${stats.totalHydrationMl}ml of water today. You're meeting your hydration goal!",
                        icon = "💧"
                    ))
                }
                hydrationRatio >= 0.7 -> {
                    insightsList.add(Insight(
                        type = InsightType.INFO,
                        title = "Good Hydration",
                        message = "You drank ${stats.totalHydrationMl}ml of water today. Try to drink a bit more.",
                        icon = "🥤"
                    ))
                }
                else -> {
                    insightsList.add(Insight(
                        type = InsightType.WARNING,
                        title = "Need More Water",
                        message = "You only drank ${stats.totalHydrationMl}ml of water today. Make sure to drink more throughout the day.",
                        icon = "💧"
                    ))
                }
            }
        } else {
            insightsList.add(Insight(
                type = InsightType.INFO,
                title = "Track Your Hydration",
                message = "Start logging your water intake to stay hydrated and improve your wellness score.",
                icon = "💧"
            ))
        }
        
        insightsAdapter.notifyDataSetChanged()
    }
    
    private fun updateLastUpdateTime() {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        tvLastUpdate.text = "Last updated: ${timeFormat.format(Date())}"
    }
    
    private fun animateViews() {
        val view = requireView()
        
        // Animate header card
        val headerCard = view.findViewById<MaterialCardView>(R.id.cardHeader)
        headerCard?.let {
            it.alpha = 0f
            it.translationY = -100f
            it.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(800L)
                .start()
        }
        
        // Animate wellness score card
        val wellnessCard = view.findViewById<MaterialCardView>(R.id.cardWellnessScore)
        wellnessCard?.let {
            it.alpha = 0f
            it.scaleX = 0.8f
            it.scaleY = 0.8f
            it.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1000L)
                .setStartDelay(200L)
                .start()
        }
        
        // Animate stats cards with staggered animation
        val statsCards = listOf(
            view.findViewById<MaterialCardView>(R.id.cardHabits),
            view.findViewById<MaterialCardView>(R.id.cardMood),
            view.findViewById<MaterialCardView>(R.id.cardSleep),
            view.findViewById<MaterialCardView>(R.id.cardExercise)
        )
        
        statsCards.forEachIndexed { index, card ->
            card?.let {
                it.alpha = 0f
                it.translationY = 50f
                it.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(600L)
                    .setStartDelay((400 + (index * 100)).toLong())
                    .start()
            }
        }
        
        // Animate chart card
        val chartCard = view.findViewById<MaterialCardView>(R.id.cardChart)
        chartCard?.let {
            it.alpha = 0f
            it.translationX = 100f
            it.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(800L)
                .setStartDelay(800L)
                .start()
        }
    }
    
    private fun animateRefresh() {
        val refreshButton = btnRefresh
        val animatorSet = AnimatorSet()
        
        val scaleX = ObjectAnimator.ofFloat(refreshButton, "scaleX", 1f, 1.2f, 1f)
        val scaleY = ObjectAnimator.ofFloat(refreshButton, "scaleY", 1f, 1.2f, 1f)
        val rotation = ObjectAnimator.ofFloat(refreshButton, "rotation", 0f, 360f)
        
        animatorSet.playTogether(scaleX, scaleY, rotation)
        animatorSet.duration = 600L
        animatorSet.start()
    }
    
    data class Insight(
        val type: InsightType,
        val title: String,
        val message: String,
        val icon: String
    )
    
    enum class InsightType {
        SUCCESS, INFO, WARNING, ERROR
    }
}
