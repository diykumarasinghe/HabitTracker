package com.sliit.habitapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class MoodFragment : Fragment() {

    private lateinit var emojiContainer: LinearLayout
    private lateinit var btnAddEntry: MaterialButton
    private lateinit var btnShareSummary: MaterialButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var lineChart: LineChart
    
    private lateinit var moodAdapter: MoodAdapter
    private val moodEntries = mutableListOf<MoodEntry>()
    private val gson = Gson()
    private var selectedEmoji: String = "😐"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupEmojiSelector()
        setupRecyclerView()
        setupChart()
        loadMoodEntries()
        
        btnAddEntry.setOnClickListener {
            addMoodEntry()
        }
        
        btnShareSummary.setOnClickListener {
            shareWeeklySummary()
        }
    }

    private fun initViews(view: View) {
        emojiContainer = view.findViewById(R.id.emojiContainer)
        btnAddEntry = view.findViewById(R.id.btnAddEntry)
        btnShareSummary = view.findViewById(R.id.btnShareSummary)
        recyclerView = view.findViewById(R.id.recyclerView)
        lineChart = view.findViewById(R.id.lineChart)
    }

    private fun setupEmojiSelector() {
        val emojis = listOf("😃", "🙂", "😐", "😔", "😡")
        
        emojis.forEach { emoji ->
            val button = Button(requireContext()).apply {
                text = emoji
                textSize = 24f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = 16
                }
                setOnClickListener {
                    selectedEmoji = emoji
                    updateEmojiSelection()
                }
            }
            emojiContainer.addView(button)
        }
        
        updateEmojiSelection()
    }

    private fun updateEmojiSelection() {
        for (i in 0 until emojiContainer.childCount) {
            val button = emojiContainer.getChildAt(i) as Button
            button.alpha = if (button.text.toString() == selectedEmoji) 1.0f else 0.5f
        }
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(moodEntries)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = moodAdapter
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

    private fun loadMoodEntries() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("moodEntries", null)
        
        if (json != null) {
            val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
            val savedEntries: MutableList<MoodEntry> = gson.fromJson(json, type)
            moodEntries.clear()
            moodEntries.addAll(savedEntries.sortedByDescending { it.timestamp })
        }
        
        moodAdapter.notifyDataSetChanged()
        updateChart()
    }

    private fun addMoodEntry() {
        val newEntry = MoodEntry(emoji = selectedEmoji)
        moodEntries.add(0, newEntry) // Add to beginning for most recent first
        moodAdapter.notifyItemInserted(0)
        saveMoodEntries()
        updateChart()
    }

    private fun saveMoodEntries() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val json = gson.toJson(moodEntries)
        sharedPrefs.edit().putString("moodEntries", json).apply()
    }

    private fun updateChart() {
        val last7Days = getLast7DaysMoodData()
        if (last7Days.isEmpty()) return
        
        val entries = mutableListOf<Entry>()
        last7Days.forEachIndexed { index, moodValue ->
            entries.add(Entry(index.toFloat(), moodValue.toFloat()))
        }
        
        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.wellness_primary)
            setCircleColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.wellness_primary))
            lineWidth = 2f
            circleRadius = 4f
            setDrawFilled(true)
            fillColor = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.wellness_primary)
            fillAlpha = 50
        }
        
        val lineData = LineData(dataSet)
        lineChart.data = lineData
        lineChart.invalidate()
    }

    private fun getLast7DaysMoodData(): List<Int> {
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<Int>()
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val dayMoods = moodEntries.filter { it.date == dateStr }
            val avgMood = if (dayMoods.isNotEmpty()) {
                dayMoods.map { it.moodValue }.average().toInt()
            } else {
                3 // Neutral if no data
            }
            last7Days.add(avgMood)
        }
        
        return last7Days
    }

    private fun shareWeeklySummary() {
        val last7Days = getLast7DaysMoodData()
        val avgMood = if (last7Days.isNotEmpty()) {
            last7Days.average()
        } else 3.0
        
        val moodText = when {
            avgMood >= 4 -> "Great"
            avgMood >= 3 -> "Good"
            avgMood >= 2 -> "Okay"
            else -> "Challenging"
        }
        
        val summary = "My weekly mood summary: $moodText (Average: ${String.format("%.1f", avgMood)}/5)\n\nTracked with Wellness Tracker app! 💚"
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, summary)
            type = "text/plain"
        }
        
        startActivity(Intent.createChooser(shareIntent, "Share Weekly Summary"))
    }
}
