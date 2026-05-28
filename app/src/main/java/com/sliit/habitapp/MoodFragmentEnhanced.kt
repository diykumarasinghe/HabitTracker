package com.sliit.habitapp

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class MoodFragmentEnhanced : Fragment() {

    private lateinit var emojiContainer: LinearLayout
    private lateinit var btnAddEntry: MaterialButton
    private lateinit var btnShareSummary: MaterialButton
    private lateinit var btnMoodHistory: MaterialButton
    private lateinit var btnMoodInsights: View
    private lateinit var recyclerView: RecyclerView
    // private lateinit var lineChart: LineChart // Not needed in new layout
    private lateinit var etMoodNotes: EditText
    // private lateinit var tilMoodNotes: TextInputLayout // Not needed in new layout
    // These views are not in the new simplified layout
    // private lateinit var tvMoodDescription: TextView
    // private lateinit var tvAverageMood: TextView
    // private lateinit var tvMoodStreak: TextView
    // private lateinit var tvBestMood: TextView
    // private lateinit var tvGoalProgress: TextView
    // private lateinit var progressMoodGoal: ProgressBar
    // private lateinit var tvMoodTrend: TextView
    // private lateinit var tvMoodInsight: TextView
    
    private lateinit var moodAdapter: MoodAdapter
    private val moodEntries = mutableListOf<MoodEntry>()
    private val gson = Gson()
    private var selectedEmoji: String = "😃"
    private var selectedMoodValue: Int = 3

    // Enhanced mood data with descriptions
    private val moodData = mapOf(
        "😃" to MoodData(5, "Excellent", "You're feeling amazing! Keep up the positive energy!"),
        "🙂" to MoodData(4, "Good", "You're in a good mood today. That's wonderful!"),
        "😐" to MoodData(3, "Neutral", "You're feeling okay. Maybe try something that makes you happy?"),
        "😔" to MoodData(2, "Down", "You're feeling a bit low. Remember, it's okay to not be okay."),
        "😡" to MoodData(1, "Frustrated", "You're feeling frustrated. Take some deep breaths and be kind to yourself.")
    )

    data class MoodData(val value: Int, val label: String, val description: String)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_wellness, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupEnhancedEmojiSelector()
        setupRecyclerView()
        loadMoodEntries()
        updateWeeklyAverage()
        
        android.util.Log.d("MoodFragment", "Fragment initialized with selectedEmoji: '$selectedEmoji'")
        // setupChart() // Not needed in simplified layout
        // updateMoodStats() // Not needed in simplified layout
        // updateMoodInsights() // Not needed in simplified layout
        
        btnAddEntry.setOnClickListener {
            android.util.Log.d("MoodFragment", "Update mood button clicked!")
            android.util.Log.d("MoodFragment", "Current selectedEmoji: '$selectedEmoji'")
            android.util.Log.d("MoodFragment", "Current notes: '${etMoodNotes.text}'")
            
            addMoodEntry()
        }
        
        // Remove the other click listeners since they're all pointing to the same button
        // btnShareSummary.setOnClickListener { shareWeeklySummary() }
        // btnMoodHistory.setOnClickListener { showMoodHistoryDialog() }
        // btnMoodInsights.setOnClickListener { showDetailedInsights() }
    }

    private fun initViews(view: View) {
        emojiContainer = view.findViewById(R.id.emojiContainer)
        btnAddEntry = view.findViewById(R.id.btnUpdateMood)
        etMoodNotes = view.findViewById(R.id.etMoodNotes)
        recyclerView = view.findViewById(R.id.recyclerViewMoodHistory)
        
        // Debug: Check if views are found
        android.util.Log.d("MoodFragment", "initViews - emojiContainer: $emojiContainer")
        android.util.Log.d("MoodFragment", "initViews - btnAddEntry: $btnAddEntry")
        android.util.Log.d("MoodFragment", "initViews - etMoodNotes: $etMoodNotes")
        android.util.Log.d("MoodFragment", "initViews - recyclerView: $recyclerView")
        
        // Initialize other views as needed or set to dummy values
        btnShareSummary = btnAddEntry // Use same button for now
        btnMoodHistory = btnAddEntry // Use same button for now
        btnMoodInsights = btnAddEntry // Use same button for now
    }

    private fun setupEnhancedEmojiSelector() {
        val emojis = listOf("😃", "🙂", "😐", "😔", "😡")
        
        emojis.forEach { emoji ->
            val cardView = MaterialCardView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = 12
                }
                radius = 16f
                elevation = 4f
                setCardBackgroundColor(requireContext().getColor(R.color.wellness_surface))
                setOnClickListener {
                    android.util.Log.d("MoodFragment", "Emoji clicked: $emoji")
                    android.util.Log.d("MoodFragment", "Before selection - selectedEmoji: '$selectedEmoji'")
                    selectEmoji(emoji)
                    android.util.Log.d("MoodFragment", "After selection - selectedEmoji: '$selectedEmoji'")
                }
            }
            
            val textView = TextView(requireContext()).apply {
                text = emoji
                textSize = 32f
                gravity = android.view.Gravity.CENTER
                setPadding(16, 16, 16, 16)
            }
            
            cardView.addView(textView)
            emojiContainer.addView(cardView)
        }
        
        // Select the first emoji by default if none is selected
        if (selectedEmoji.isEmpty()) {
            selectedEmoji = "😃" // Default to happy
            android.util.Log.d("MoodFragment", "Setting default emoji: $selectedEmoji")
        }
        
        updateEmojiSelection()
    }

    private fun selectEmoji(emoji: String) {
        selectedEmoji = emoji
        selectedMoodValue = moodData[emoji]?.value ?: 3
        
        android.util.Log.d("MoodFragment", "Selected emoji: $emoji")
        
        // Animate selection
        animateEmojiSelection()
        updateMoodDescription()
    }

    private fun animateEmojiSelection() {
        for (i in 0 until emojiContainer.childCount) {
            val cardView = emojiContainer.getChildAt(i) as MaterialCardView
            val textView = cardView.getChildAt(0) as TextView
            
            if (textView.text.toString() == selectedEmoji) {
                // Animate selected emoji
                val scaleAnimator = ObjectAnimator.ofFloat(cardView, "scaleX", 1f, 1.2f, 1f)
                val scaleYAnimator = ObjectAnimator.ofFloat(cardView, "scaleY", 1f, 1.2f, 1f)
                scaleAnimator.duration = 300
                scaleYAnimator.duration = 300
                scaleAnimator.interpolator = AccelerateDecelerateInterpolator()
                scaleYAnimator.interpolator = AccelerateDecelerateInterpolator()
                scaleAnimator.start()
                scaleYAnimator.start()
                
                cardView.setCardBackgroundColor(requireContext().getColor(R.color.wellness_primary_light))
            } else {
                cardView.setCardBackgroundColor(requireContext().getColor(R.color.wellness_surface))
            }
        }
    }

    private fun updateEmojiSelection() {
        android.util.Log.d("MoodFragment", "updateEmojiSelection called with selectedEmoji: '$selectedEmoji'")
        android.util.Log.d("MoodFragment", "emojiContainer.childCount: ${emojiContainer.childCount}")
        
        for (i in 0 until emojiContainer.childCount) {
            val cardView = emojiContainer.getChildAt(i) as MaterialCardView
            val textView = cardView.getChildAt(0) as TextView
            val emojiText = textView.text.toString()
            
            android.util.Log.d("MoodFragment", "Checking emoji at index $i: '$emojiText'")
            
            if (emojiText == selectedEmoji) {
                cardView.setCardBackgroundColor(requireContext().getColor(R.color.wellness_primary_light))
                android.util.Log.d("MoodFragment", "Highlighted emoji: $emojiText")
            } else {
                cardView.setCardBackgroundColor(requireContext().getColor(R.color.wellness_surface))
            }
        }
    }

    private fun updateMoodDescription() {
        // Not needed in simplified layout
        // val moodInfo = moodData[selectedEmoji]
        // tvMoodDescription.text = moodInfo?.description ?: "Select your mood above"
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(moodEntries) { moodEntry ->
            android.util.Log.d("MoodFragment", "MoodAdapter callback called for: ${moodEntry.emoji}")
            showEditMoodDialog(moodEntry)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = moodAdapter
    }

    // Chart setup removed for simplified layout

    private fun loadMoodEntries() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("moodEntries", null)
        
        if (json != null) {
            val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
            val savedEntries: MutableList<MoodEntry> = gson.fromJson(json, type)
            moodEntries.clear()
            moodEntries.addAll(savedEntries.sortedByDescending { it.timestamp })
        } else {
            // Add sample data if no entries exist (for demo purposes)
            addSampleMoodEntries()
        }
        
        moodAdapter.notifyDataSetChanged()
        // updateChart() // Not needed in simplified layout
    }
    
    private fun addSampleMoodEntries() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(
            Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)
        )
        val twoDaysAgo = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(
            Date(System.currentTimeMillis() - 2 * 24 * 60 * 60 * 1000)
        )
        val threeDaysAgo = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(
            Date(System.currentTimeMillis() - 3 * 24 * 60 * 60 * 1000)
        )
        
        moodEntries.addAll(listOf(
            MoodEntry(emoji = "😡", date = today, timestamp = System.currentTimeMillis()),
            MoodEntry(emoji = "😐", date = yesterday, timestamp = System.currentTimeMillis() - 24 * 60 * 60 * 1000),
            MoodEntry(emoji = "😃", date = twoDaysAgo, timestamp = System.currentTimeMillis() - 2 * 24 * 60 * 60 * 1000),
            MoodEntry(emoji = "😔", date = threeDaysAgo, timestamp = System.currentTimeMillis() - 3 * 24 * 60 * 60 * 1000)
        ))
    }

    private fun addMoodEntry() {
        android.util.Log.d("MoodFragment", "addMoodEntry called with selectedEmoji: '$selectedEmoji'")
        
        // Validate that an emoji is selected (it should be by default)
        if (selectedEmoji.isEmpty() || selectedEmoji.isBlank()) {
            selectedEmoji = "😃" // Default to happy
            android.util.Log.d("MoodFragment", "No emoji selected, defaulting to happy")
            Toast.makeText(requireContext(), "Defaulting to happy mood 😃", Toast.LENGTH_SHORT).show()
        }
        
        try {
            // Ensure we have a valid emoji
            val finalEmoji = if (selectedEmoji.isNotEmpty() && selectedEmoji.isNotBlank()) {
                selectedEmoji
            } else {
                "😃" // Fallback to happy
            }
            
            android.util.Log.d("MoodFragment", "Using emoji: '$finalEmoji'")
            
            val newEntry = MoodEntry(
                emoji = finalEmoji,
                notes = etMoodNotes.text.toString().trim().takeIf { it.isNotEmpty() }
            )
            
            android.util.Log.d("MoodFragment", "Created new mood entry: ${newEntry.emoji} on ${newEntry.date}")
            
            moodEntries.add(0, newEntry)
            moodAdapter.notifyItemInserted(0)
            
            // Scroll to top to show the new entry
            recyclerView.scrollToPosition(0)
            
            saveMoodEntries()
            
            // Clear notes field
            etMoodNotes.text?.clear()
            
            // Show success message
            Toast.makeText(requireContext(), "Mood ${newEntry.emoji} added successfully!", Toast.LENGTH_SHORT).show()
            
            // Show success animation
            showSuccessAnimation()
            
            // Log for debugging
            android.util.Log.d("MoodFragment", "Successfully added mood entry: ${newEntry.emoji} on ${newEntry.date}")
            android.util.Log.d("MoodFragment", "Total mood entries: ${moodEntries.size}")
            
            // Update weekly average display
            updateWeeklyAverage()
        } catch (e: Exception) {
            android.util.Log.e("MoodFragment", "Error adding mood entry", e)
            Toast.makeText(requireContext(), "Error adding mood: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showSuccessAnimation() {
        val animator = ObjectAnimator.ofFloat(btnAddEntry, "scaleX", 1f, 1.1f, 1f)
        val animatorY = ObjectAnimator.ofFloat(btnAddEntry, "scaleY", 1f, 1.1f, 1f)
        animator.duration = 200
        animatorY.duration = 200
        animator.start()
        animatorY.start()
        
        Toast.makeText(requireContext(), "Mood recorded! 🎉", Toast.LENGTH_SHORT).show()
    }

    private fun saveMoodEntries() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val json = gson.toJson(moodEntries)
        sharedPrefs.edit().putString("moodEntries", json).apply()
    }
    
    private fun updateWeeklyAverage() {
        val last7Days = getLast7DaysMoodData()
        val average = if (last7Days.isNotEmpty()) {
            last7Days.average()
        } else {
            2.8 // Default value like in the image
        }
        
        // Update the weekly average in the header (it's hard-coded in layout)
        // For now, we'll just log it - in a real app you'd update a TextView
        android.util.Log.d("MoodFragment", "Weekly average: ${String.format("%.1f", average)}/5")
    }

    // Chart update removed for simplified layout

    private fun getLast7DaysMoodData(): List<Float> {
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<Float>()
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val dayMoods = moodEntries.filter { it.date == dateStr }
            val avgMood = if (dayMoods.isNotEmpty()) {
                dayMoods.map { it.moodValue.toFloat() }.average().toFloat()
            } else {
                3f // Neutral if no data
            }
            last7Days.add(avgMood)
        }
        
        return last7Days
    }

    // Mood stats removed for simplified layout

    private fun calculateMoodStreak(): Int {
        var streak = 0
        val calendar = Calendar.getInstance()
        
        for (i in 0 until 30) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val dayMoods = moodEntries.filter { it.date == dateStr }
            if (dayMoods.isNotEmpty()) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }

    private fun getPositiveDaysThisWeek(): Int {
        val calendar = Calendar.getInstance()
        val weekStart = calendar.apply {
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val weekStartStr = dateFormat.format(weekStart)
        
        val weekMoods = moodEntries.filter { it.date >= weekStartStr }
        val positiveDays = weekMoods.groupBy { it.date }
            .count { (_, moods) -> moods.any { it.moodValue >= 4 } }
        
        return positiveDays
    }

    // Mood insights removed for simplified layout

    private fun shareWeeklySummary() {
        val last7Days = getLast7DaysMoodData()
        val avgMood = if (last7Days.isNotEmpty()) {
            last7Days.average()
        } else 3.0
        
        val moodText = when {
            avgMood >= 4 -> "Excellent"
            avgMood >= 3 -> "Good"
            avgMood >= 2 -> "Okay"
            else -> "Challenging"
        }
        
        val streak = calculateMoodStreak()
        val positiveDays = getPositiveDaysThisWeek()
        
        val summary = """
            📊 My Weekly Mood Summary:
            
            Average Mood: $moodText (${String.format("%.1f", avgMood)}/5)
            Tracking Streak: $streak days
            Positive Days: $positiveDays/5
            
            Tracked with Wellness Tracker app! 💚
        """.trimIndent()
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, summary)
            type = "text/plain"
        }
        
        startActivity(Intent.createChooser(shareIntent, "Share Weekly Summary"))
    }

    private fun showMoodHistoryDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_mood_history, null)
        
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerViewHistory)
        val adapter = MoodAdapter(moodEntries)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Mood History")
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun showDetailedInsights() {
        val insights = generateDetailedInsights()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Detailed Mood Insights")
            .setMessage(insights)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun generateDetailedInsights(): String {
        val last7Days = getLast7DaysMoodData()
        if (last7Days.isEmpty()) return "No mood data available yet."
        
        val avgMood = last7Days.average()
        val bestDay = last7Days.maxOrNull() ?: 0f
        val worstDay = last7Days.minOrNull() ?: 0f
        val streak = calculateMoodStreak()
        val positiveDays = getPositiveDaysThisWeek()
        
        return """
            📈 Your Mood Analytics:
            
            • Average Mood: ${String.format("%.1f", avgMood)}/5
            • Best Day: ${String.format("%.1f", bestDay)}/5
            • Most Challenging Day: ${String.format("%.1f", worstDay)}/5
            • Tracking Streak: $streak days
            • Positive Days This Week: $positiveDays/5
            
            💡 Tips:
            ${if (avgMood < 3) "• Try to engage in activities that bring you joy\n• Consider talking to someone about your feelings" else "• You're doing great! Keep up the positive habits"}
        """.trimIndent()
    }
    
    private fun showEditMoodDialog(moodEntry: MoodEntry) {
        android.util.Log.d("MoodFragment", "showEditMoodDialog called for mood: ${moodEntry.emoji}")
        
        // First, let's try a simple test dialog to see if the issue is with the layout
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Mood Entry")
            .setMessage("Current mood: ${moodEntry.emoji}\nNotes: ${moodEntry.notes ?: "No notes"}")
            .setPositiveButton("Update") { _, _ ->
                android.util.Log.d("MoodFragment", "Simple update clicked")
                Toast.makeText(requireContext(), "Update clicked!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Delete") { _, _ ->
                android.util.Log.d("MoodFragment", "Simple delete clicked")
                deleteMoodEntry(moodEntry)
            }
            .setNeutralButton("Cancel", null)
            .show()
            
        return // Skip the complex dialog for now
        
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_mood, null)
        
        val emojiContainer = dialogView.findViewById<LinearLayout>(R.id.emojiContainer)
        val etMoodNotes = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etMoodNotes)
        val btnCancel = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancel)
        val btnDelete = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnDelete)
        val btnUpdate = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnUpdate)
        
        // Debug: Check if views are found
        android.util.Log.d("MoodFragment", "Dialog views - emojiContainer: $emojiContainer")
        android.util.Log.d("MoodFragment", "Dialog views - etMoodNotes: $etMoodNotes")
        android.util.Log.d("MoodFragment", "Dialog views - btnCancel: $btnCancel")
        android.util.Log.d("MoodFragment", "Dialog views - btnDelete: $btnDelete")
        android.util.Log.d("MoodFragment", "Dialog views - btnUpdate: $btnUpdate")
        
        // Set current values
        etMoodNotes.setText(moodEntry.notes?.ifEmpty { getDefaultNoteForMood(moodEntry.emoji) } ?: getDefaultNoteForMood(moodEntry.emoji))
        
        // Setup emoji selector
        var selectedEmoji = moodEntry.emoji
        android.util.Log.d("MoodFragment", "Initial selectedEmoji: $selectedEmoji")
        
        setupEditEmojiSelector(emojiContainer, selectedEmoji) { emoji ->
            selectedEmoji = emoji
            android.util.Log.d("MoodFragment", "Emoji selected in dialog: $emoji")
        }
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()
        
        btnCancel.setOnClickListener {
            android.util.Log.d("MoodFragment", "Cancel button clicked")
            dialog.dismiss()
        }
        
        btnDelete.setOnClickListener {
            android.util.Log.d("MoodFragment", "Delete button clicked")
            showDeleteConfirmation(moodEntry) {
                dialog.dismiss()
            }
        }
        
        btnUpdate.setOnClickListener {
            android.util.Log.d("MoodFragment", "Update button clicked")
            android.util.Log.d("MoodFragment", "Selected emoji: $selectedEmoji")
            android.util.Log.d("MoodFragment", "Notes: ${etMoodNotes.text}")
            
            val updatedEntry = moodEntry.copy(
                emoji = selectedEmoji,
                notes = etMoodNotes.text.toString().trim().takeIf { it.isNotEmpty() },
                timestamp = System.currentTimeMillis() // Update timestamp
            )
            
            android.util.Log.d("MoodFragment", "Updated entry: $updatedEntry")
            updateMoodEntry(updatedEntry)
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    private fun setupEditEmojiSelector(container: LinearLayout, selectedEmoji: String, onEmojiSelected: (String) -> Unit) {
        android.util.Log.d("MoodFragment", "setupEditEmojiSelector called with selectedEmoji: $selectedEmoji")
        container.removeAllViews()
        
        val emojis = listOf("😃", "🙂", "😐", "😔", "😡")
        
        emojis.forEach { emoji ->
            val cardView = MaterialCardView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = 12
                }
                radius = 16f
                elevation = 4f
                setCardBackgroundColor(
                    if (emoji == selectedEmoji) 
                        requireContext().getColor(R.color.wellness_primary_light)
                    else 
                        requireContext().getColor(R.color.wellness_surface)
                )
                setOnClickListener {
                    android.util.Log.d("MoodFragment", "Emoji clicked in edit dialog: $emoji")
                    onEmojiSelected(emoji)
                    setupEditEmojiSelector(container, emoji, onEmojiSelected)
                }
            }
            
            val textView = TextView(requireContext()).apply {
                text = emoji
                textSize = 32f
                gravity = android.view.Gravity.CENTER
                setPadding(16, 16, 16, 16)
            }
            
            cardView.addView(textView)
            container.addView(cardView)
        }
    }
    
    private fun getDefaultNoteForMood(emoji: String): String {
        return when (emoji) {
            "😃" -> "Amazing day! Got promoted at work"
            "🙂" -> "Had a productive day at work!"
            "😐" -> "Average day, nothing special"
            "😔" -> "Feeling a bit down today"
            "😡" -> "Had a productive day at work!"
            else -> "Mood recorded"
        }
    }
    
    private fun updateMoodEntry(entry: MoodEntry) {
        android.util.Log.d("MoodFragment", "updateMoodEntry called for entry: $entry")
        val index = moodEntries.indexOfFirst { it.id == entry.id }
        android.util.Log.d("MoodFragment", "Found entry at index: $index")
        
        if (index >= 0) {
            moodEntries[index] = entry
            moodAdapter.notifyItemChanged(index)
            saveMoodEntries()
            updateWeeklyAverage()
            Toast.makeText(requireContext(), "Mood updated successfully! 🎉", Toast.LENGTH_SHORT).show()
            android.util.Log.d("MoodFragment", "Mood entry updated successfully")
        } else {
            android.util.Log.e("MoodFragment", "Entry not found for update: ${entry.id}")
            Toast.makeText(requireContext(), "Error: Entry not found", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showDeleteConfirmation(moodEntry: MoodEntry, onDeleted: () -> Unit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                deleteMoodEntry(moodEntry)
                onDeleted()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun deleteMoodEntry(entry: MoodEntry) {
        android.util.Log.d("MoodFragment", "deleteMoodEntry called for entry: $entry")
        val index = moodEntries.indexOfFirst { it.id == entry.id }
        android.util.Log.d("MoodFragment", "Found entry at index: $index")
        
        if (index >= 0) {
            moodEntries.removeAt(index)
            moodAdapter.notifyItemRemoved(index)
            saveMoodEntries()
            updateWeeklyAverage()
            Toast.makeText(requireContext(), "Mood entry deleted", Toast.LENGTH_SHORT).show()
            android.util.Log.d("MoodFragment", "Mood entry deleted successfully")
        } else {
            android.util.Log.e("MoodFragment", "Entry not found for deletion: ${entry.id}")
            Toast.makeText(requireContext(), "Error: Entry not found", Toast.LENGTH_SHORT).show()
        }
    }
}
