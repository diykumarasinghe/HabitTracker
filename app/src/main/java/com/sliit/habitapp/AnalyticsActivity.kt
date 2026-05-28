package com.sliit.habitapp

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.LinearProgressIndicator
import java.text.DecimalFormat

// Extension function to convert dp to pixels
fun Int.dpToPx(): Int = (this * android.content.res.Resources.getSystem().displayMetrics.density).toInt()

class AnalyticsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var topHabitsRecyclerView: RecyclerView
    private lateinit var analyticsAdapter: AnalyticsAdapter
    private lateinit var topHabitsAdapter: TopHabitsAdapter
    private lateinit var tvTotalHabits: TextView
    private lateinit var tvCompletionRate: TextView
    private lateinit var tvStreakDays: TextView
    private lateinit var tvAverageMood: TextView
    private lateinit var tvOverallProgress: TextView
    private lateinit var progressOverall: LinearProgressIndicator
    private lateinit var weeklyProgressContainer: LinearLayout
    private lateinit var moodTrendContainer: LinearLayout
    private lateinit var hydrationTrendContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analytics)
        
        // Set up action bar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "📊 Analytics"
        
        initViews()
        setupRecyclerViews()
        loadRealAnalyticsData()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewAnalytics)
        topHabitsRecyclerView = findViewById(R.id.recyclerViewTopHabits)
        tvTotalHabits = findViewById(R.id.tvTotalHabits)
        tvCompletionRate = findViewById(R.id.tvCompletionRate)
        tvStreakDays = findViewById(R.id.tvStreakDays)
        tvAverageMood = findViewById(R.id.tvAverageMood)
        tvOverallProgress = findViewById(R.id.tvOverallProgress)
        progressOverall = findViewById(R.id.progressOverall)
        weeklyProgressContainer = findViewById(R.id.weeklyProgressContainer)
        moodTrendContainer = findViewById(R.id.moodTrendContainer)
        hydrationTrendContainer = findViewById(R.id.hydrationTrendContainer)
    }

    private fun setupRecyclerViews() {
        // Setup detailed analytics recycler view
        analyticsAdapter = AnalyticsAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = analyticsAdapter
        
        // Setup top habits recycler view
        topHabitsAdapter = TopHabitsAdapter()
        topHabitsRecyclerView.layoutManager = LinearLayoutManager(this)
        topHabitsRecyclerView.adapter = topHabitsAdapter
    }

    private fun loadRealAnalyticsData() {
        // Use real analytics data from WellnessDatabase
        val summary = AnalyticsDataManager.getRealAnalyticsSummary(this)
        
        // Update summary cards with real data
        tvTotalHabits.text = summary.totalHabits.toString()
        tvCompletionRate.text = "${DecimalFormat("#").format((summary.completedHabits.toDouble() / summary.totalHabits.coerceAtLeast(1)) * 100)}%"
        tvStreakDays.text = summary.currentStreak.toString()
        tvAverageMood.text = DecimalFormat("#.#").format(summary.averageMood)
        
        // Update overall progress
        val overallProgress = (summary.completedHabits.toDouble() / summary.totalHabits.coerceAtLeast(1)) * 100
        tvOverallProgress.text = "${DecimalFormat("#").format(overallProgress)}%"
        progressOverall.progress = overallProgress.toInt()
        
        // Create weekly progress chart
        createWeeklyProgressChart(summary.weeklyProgress)
        
        // Create mood trend chart
        createMoodTrendChart(summary.moodTrend)
        
        // Create hydration trend chart
        createHydrationTrendChart(summary.hydrationTrend)
        
        // Update top habits
        topHabitsAdapter.updateData(summary.topHabits)
        
        // Update detailed analytics
        val analyticsData = listOf(
            AnalyticsItem("Habit Completion Rate", "${DecimalFormat("#").format(overallProgress)}%", "Your overall habit completion rate"),
            AnalyticsItem("Current Streak", "${summary.currentStreak} days", "Your longest current streak"),
            AnalyticsItem("Average Mood", "${DecimalFormat("#.#").format(summary.averageMood)}/5", "Your average mood over time"),
            AnalyticsItem("Total Water Intake", "${summary.totalWaterIntake}ml", "Total water consumed recently"),
            AnalyticsItem("Average Sleep", "${DecimalFormat("#.#").format(summary.averageSleep)} hours", "Your average sleep duration"),
            AnalyticsItem("Active Habits", "${summary.totalHabits} habits", "Total habits you're tracking")
        )
        
        analyticsAdapter.updateData(analyticsData)
    }
    
    private fun createWeeklyProgressChart(weeklyProgress: List<AnalyticsDataManager.WeeklyProgress>) {
        weeklyProgressContainer.removeAllViews()
        
        val maxProgress = weeklyProgress.maxOfOrNull { it.completionRate } ?: 100.0
        
        weeklyProgress.forEach { week ->
            val barContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                gravity = android.view.Gravity.CENTER_HORIZONTAL
            }
            
            // Progress bar
            val progressBar = View(this).apply {
                val height = ((week.completionRate / maxProgress) * 80).toInt().coerceAtLeast(10)
                layoutParams = LinearLayout.LayoutParams(
                    16.dpToPx(),
                    height
                )
                setBackgroundColor(ContextCompat.getColor(this@AnalyticsActivity, R.color.wellness_primary))
            }
            
            // Week label
            val weekLabel = TextView(this).apply {
                text = week.week
                textSize = 10f
                setTextColor(ContextCompat.getColor(this@AnalyticsActivity, R.color.wellness_text_secondary))
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 4
                }
            }
            
            // Progress percentage
            val progressLabel = TextView(this).apply {
                text = "${DecimalFormat("#").format(week.completionRate)}%"
                textSize = 8f
                setTextColor(ContextCompat.getColor(this@AnalyticsActivity, R.color.wellness_secondary))
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 2
                }
            }
            
            barContainer.addView(progressBar)
            barContainer.addView(weekLabel)
            barContainer.addView(progressLabel)
            weeklyProgressContainer.addView(barContainer)
        }
    }
    
    private fun createMoodTrendChart(moodTrend: List<AnalyticsDataManager.MoodTrend>) {
        moodTrendContainer.removeAllViews()
        
        val maxMood = moodTrend.maxOfOrNull { it.mood } ?: 5.0
        
        moodTrend.forEach { mood ->
            val barContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                gravity = android.view.Gravity.CENTER_HORIZONTAL
            }
            
            // Mood bar
            val moodBar = View(this).apply {
                val height = ((mood.mood / maxMood) * 50).toInt().coerceAtLeast(5)
                layoutParams = LinearLayout.LayoutParams(
                    16.dpToPx(),
                    height
                )
                
                val color = when {
                    mood.mood >= 4 -> ContextCompat.getColor(this@AnalyticsActivity, R.color.wellness_primary)
                    mood.mood >= 3 -> ContextCompat.getColor(this@AnalyticsActivity, R.color.wellness_secondary)
                    else -> ContextCompat.getColor(this@AnalyticsActivity, R.color.wellness_accent)
                }
                setBackgroundColor(color)
            }
            
            // Day label
            val dayLabel = TextView(this).apply {
                text = mood.dayOfWeek
                textSize = 8f
                setTextColor(ContextCompat.getColor(this@AnalyticsActivity, R.color.wellness_text_secondary))
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 4
                }
            }
            
            barContainer.addView(moodBar)
            barContainer.addView(dayLabel)
            moodTrendContainer.addView(barContainer)
        }
    }
    
    private fun createHydrationTrendChart(hydrationTrend: List<AnalyticsDataManager.HydrationTrend>) {
        hydrationTrendContainer.removeAllViews()
        
        val maxHydration = hydrationTrend.maxOfOrNull { it.percentage } ?: 100.0
        
        hydrationTrend.forEach { hydration ->
            val barContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                gravity = android.view.Gravity.CENTER_HORIZONTAL
            }
            
            // Hydration bar
            val hydrationBar = View(this).apply {
                val height = ((hydration.percentage / maxHydration) * 50).toInt().coerceAtLeast(5)
                layoutParams = LinearLayout.LayoutParams(
                    16.dpToPx(),
                    height
                )
                setBackgroundColor(ContextCompat.getColor(this@AnalyticsActivity, R.color.wellness_secondary))
            }
            
            // Day label
            val dayLabel = TextView(this).apply {
                text = "${DecimalFormat("#").format(hydration.percentage)}%"
                textSize = 8f
                setTextColor(ContextCompat.getColor(this@AnalyticsActivity, R.color.wellness_text_secondary))
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 4
                }
            }
            
            barContainer.addView(hydrationBar)
            barContainer.addView(dayLabel)
            hydrationTrendContainer.addView(barContainer)
        }
    }
}

class AnalyticsAdapter : RecyclerView.Adapter<AnalyticsAdapter.AnalyticsViewHolder>() {
    
    private var analyticsData = listOf<AnalyticsItem>()
    
    fun updateData(newData: List<AnalyticsItem>) {
        analyticsData = newData
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnalyticsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_analytics, parent, false)
        return AnalyticsViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: AnalyticsViewHolder, position: Int) {
        holder.bind(analyticsData[position])
    }
    
    override fun getItemCount(): Int = analyticsData.size
    
    class AnalyticsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.cardAnalytics)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvAnalyticsTitle)
        private val tvValue: TextView = itemView.findViewById(R.id.tvAnalyticsValue)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvAnalyticsDescription)
        
        fun bind(item: AnalyticsItem) {
            tvTitle.text = item.title
            tvValue.text = item.value
            tvDescription.text = item.description
        }
    }
}

data class AnalyticsItem(
    val title: String,
    val value: String,
    val description: String
)

class TopHabitsAdapter : RecyclerView.Adapter<TopHabitsAdapter.TopHabitViewHolder>() {
    
    private var habitsData = listOf<AnalyticsDataManager.HabitPerformance>()
    
    fun updateData(newData: List<AnalyticsDataManager.HabitPerformance>) {
        habitsData = newData
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopHabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_top_habit, parent, false)
        return TopHabitViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: TopHabitViewHolder, position: Int) {
        holder.bind(habitsData[position])
    }
    
    override fun getItemCount(): Int = habitsData.size
    
    class TopHabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHabitIcon: TextView = itemView.findViewById(R.id.tvHabitIcon)
        private val tvHabitName: TextView = itemView.findViewById(R.id.tvHabitName)
        private val tvStreak: TextView = itemView.findViewById(R.id.tvStreak)
        private val tvTotalDays: TextView = itemView.findViewById(R.id.tvTotalDays)
        private val tvCompletionRate: TextView = itemView.findViewById(R.id.tvCompletionRate)
        
        fun bind(habit: AnalyticsDataManager.HabitPerformance) {
            tvHabitName.text = habit.habitName
            tvStreak.text = "${habit.streak} days"
            tvTotalDays.text = "${habit.totalDays} days"
            tvCompletionRate.text = "${DecimalFormat("#").format(habit.completionRate)}%"
            
            // Set appropriate icon based on habit name
            val icon = when {
                habit.habitName.contains("Exercise", ignoreCase = true) -> "💪"
                habit.habitName.contains("Read", ignoreCase = true) -> "📚"
                habit.habitName.contains("Meditation", ignoreCase = true) -> "🧘"
                habit.habitName.contains("Water", ignoreCase = true) -> "💧"
                habit.habitName.contains("Sleep", ignoreCase = true) -> "😴"
                else -> "🎯"
            }
            tvHabitIcon.text = icon
        }
    }
}