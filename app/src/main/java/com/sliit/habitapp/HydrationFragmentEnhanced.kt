package com.sliit.habitapp

import android.animation.ObjectAnimator
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class HydrationFragmentEnhanced : Fragment() {

    private lateinit var tvCurrentIntake: TextView
    private lateinit var tvGoal: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var tvWeeklyAvg: TextView
    private lateinit var btnAdd250: MaterialButton
    private lateinit var btnAdd500: MaterialButton
    private lateinit var btnAdd750: MaterialButton
    private lateinit var btnAdd1000: MaterialButton
    private lateinit var btnAdjustMinus: MaterialButton
    private lateinit var btnAdjustPlus: MaterialButton
    private lateinit var etCustomAmount: EditText
    private lateinit var recyclerViewHistory: RecyclerView
    
    private lateinit var historyAdapter: HydrationHistoryAdapter
    private val hydrationHistory = mutableListOf<HydrationEntry>()
    private val gson = Gson()
    
    private var currentIntake = 0 // in ml
    private var dailyGoal = 2000 // in ml
    
    data class HydrationEntry(
        val id: String = UUID.randomUUID().toString(),
        val date: String,
        val amount: Int,
        val goal: Int,
        val percentage: Int
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hydration_wellness, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupRecyclerView()
        loadHydrationData()
        updateUI()
        setupClickListeners()
    }

    private fun initViews(view: View) {
        tvCurrentIntake = view.findViewById(R.id.tvCurrentIntake)
        tvGoal = view.findViewById(R.id.tvGoal)
        progressBar = view.findViewById(R.id.progressBar)
        tvProgress = view.findViewById(R.id.tvProgress)
        tvWeeklyAvg = view.findViewById(R.id.tvWeeklyAvg)
        btnAdd250 = view.findViewById(R.id.btnAdd250)
        btnAdd500 = view.findViewById(R.id.btnAdd500)
        btnAdd750 = view.findViewById(R.id.btnAdd750)
        btnAdd1000 = view.findViewById(R.id.btnAdd1000)
        btnAdjustMinus = view.findViewById(R.id.btnAdjustMinus)
        btnAdjustPlus = view.findViewById(R.id.btnAdjustPlus)
        etCustomAmount = view.findViewById(R.id.etCustomAmount)
        recyclerViewHistory = view.findViewById(R.id.recyclerViewHistory)
    }

    private fun setupRecyclerView() {
        historyAdapter = HydrationHistoryAdapter(hydrationHistory) { hydrationEntry ->
            android.util.Log.d("HydrationFragment", "HydrationAdapter callback called for: ${hydrationEntry.date}")
            showEditHydrationDialog(hydrationEntry)
        }
        recyclerViewHistory.layoutManager = LinearLayoutManager(requireContext())
        recyclerViewHistory.adapter = historyAdapter
    }

    private fun setupClickListeners() {
        btnAdd250.setOnClickListener { addWater(250) }
        btnAdd500.setOnClickListener { addWater(500) }
        btnAdd750.setOnClickListener { addWater(750) }
        btnAdd1000.setOnClickListener { addWater(1000) }
        
        btnAdjustMinus.setOnClickListener {
            val customAmount = etCustomAmount.text.toString().toIntOrNull() ?: 100
            if (currentIntake >= customAmount) {
                currentIntake -= customAmount
                saveAndUpdateUI()
            }
        }
        
        btnAdjustPlus.setOnClickListener {
            val customAmount = etCustomAmount.text.toString().toIntOrNull() ?: 100
            addWater(customAmount)
        }
    }

    private fun addWater(amount: Int) {
        currentIntake += amount
        saveAndUpdateUI()
        animateProgress()
        
        // Show success message
        Toast.makeText(requireContext(), "+${amount}ml added! 💧", Toast.LENGTH_SHORT).show()
    }

    private fun animateProgress() {
        val percentage = ((currentIntake.toFloat() / dailyGoal) * 100).toInt().coerceAtMost(100)
        val animator = ObjectAnimator.ofInt(progressBar, "progress", progressBar.progress, percentage)
        animator.duration = 500
        animator.start()
    }

    private fun saveAndUpdateUI() {
        saveTodayIntake()
        updateUI()
        updateHistoryIfNeeded()
    }

    private fun updateUI() {
        val intakeInL = currentIntake / 1000.0
        val goalInL = dailyGoal / 1000.0
        
        tvCurrentIntake.text = String.format(Locale.getDefault(), "%.1fL", intakeInL)
        tvGoal.text = String.format(Locale.getDefault(), "of %.1fL goal", goalInL)
        
        val percentage = ((currentIntake.toFloat() / dailyGoal) * 100).toInt().coerceAtMost(100)
        progressBar.progress = percentage
        tvProgress.text = "$percentage%"
        
        // Update weekly average
        val weeklyAvg = calculateWeeklyAverage()
        tvWeeklyAvg.text = String.format(Locale.getDefault(), "%.1fL", weeklyAvg)
    }

    private fun loadHydrationData() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        
        // Load today's intake
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        currentIntake = sharedPrefs.getInt("hydration_$today", 0)
        
        // Load daily goal
        dailyGoal = sharedPrefs.getInt("hydration_goal", 2000)
        
        // Load history
        val historyJson = sharedPrefs.getString("hydration_history", null)
        if (historyJson != null) {
            try {
                val type = object : TypeToken<MutableList<HydrationEntry>>() {}.type
                val savedHistory: MutableList<HydrationEntry> = gson.fromJson(historyJson, type)
                hydrationHistory.clear()
                hydrationHistory.addAll(savedHistory.sortedByDescending { it.date })
            } catch (e: Exception) {
                // Handle migration for old entries without ID
                android.util.Log.d("HydrationFragment", "Migrating old hydration data")
                hydrationHistory.clear()
            }
        }
        
        historyAdapter.notifyDataSetChanged()
    }

    private fun saveTodayIntake() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        sharedPrefs.edit { putInt("hydration_$today", currentIntake) }
    }

    private fun updateHistoryIfNeeded() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val percentage = ((currentIntake.toFloat() / dailyGoal) * 100).toInt().coerceAtMost(100)
        
        // Update or add today's entry
        val existingIndex = hydrationHistory.indexOfFirst { it.date == today }
        val todayEntry = HydrationEntry(
            id = UUID.randomUUID().toString(),
            date = today,
            amount = currentIntake,
            goal = dailyGoal,
            percentage = percentage
        )
        
        if (existingIndex >= 0) {
            hydrationHistory[existingIndex] = todayEntry
        } else {
            hydrationHistory.add(0, todayEntry)
        }
        
        // Keep only last 30 days
        if (hydrationHistory.size > 30) {
            hydrationHistory.removeAt(hydrationHistory.size - 1)
        }
        
        // Save history
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val historyJson = gson.toJson(hydrationHistory)
        sharedPrefs.edit { putString("hydration_history", historyJson) }
        
        historyAdapter.notifyDataSetChanged()
    }

    private fun calculateWeeklyAverage(): Double {
        val calendar = Calendar.getInstance()
        var totalIntake = 0.0
        var daysCount = 0
        
        for (i in 0 until 7) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            
            val dayEntry = hydrationHistory.find { it.date == dateStr }
            if (dayEntry != null) {
                totalIntake += dayEntry.amount / 1000.0
                daysCount++
            }
        }
        
        return if (daysCount > 0) totalIntake / daysCount else 0.0
    }

    // Inner class for RecyclerView Adapter
    inner class HydrationHistoryAdapter(
        private val entries: List<HydrationEntry>,
        private val onHydrationClick: (HydrationEntry) -> Unit = {}
    ) : RecyclerView.Adapter<HydrationHistoryAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvDate: TextView = view.findViewById(R.id.tvDate)
            val tvAmount: TextView = view.findViewById(R.id.tvAmount)
            val progressBar: ProgressBar = view.findViewById(R.id.progressBar)
            val tvPercentage: TextView = view.findViewById(R.id.tvPercentage)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_hydration_history, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val entry = entries[position]
            
            // Set click listener for the entire item
            holder.itemView.setOnClickListener {
                android.util.Log.d("HydrationAdapter", "Hydration item clicked: ${entry.date}")
                android.widget.Toast.makeText(holder.itemView.context, "Hydration clicked: ${entry.date}", android.widget.Toast.LENGTH_SHORT).show()
                onHydrationClick(entry)
            }
            
            // Make sure the item view is clickable
            holder.itemView.isClickable = true
            holder.itemView.isFocusable = true
            
            // Format date
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
            val date = inputFormat.parse(entry.date)
            holder.tvDate.text = if (entry.date == SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) {
                "Today"
            } else {
                outputFormat.format(date ?: Date())
            }
            
            holder.tvAmount.text = String.format(Locale.getDefault(), "%.1fL / %.1fL", entry.amount / 1000.0, entry.goal / 1000.0)
            holder.progressBar.progress = entry.percentage
            holder.tvPercentage.text = "${entry.percentage}%"
        }

        override fun getItemCount() = entries.size
    }
    
    private fun showEditHydrationDialog(hydrationEntry: HydrationEntry) {
        android.util.Log.d("HydrationFragment", "showEditHydrationDialog called for: ${hydrationEntry.date}")
        
        // Simple test dialog first
        AlertDialog.Builder(requireContext())
            .setTitle("Edit Hydration Entry")
            .setMessage("Date: ${hydrationEntry.date}\nAmount: ${hydrationEntry.amount}ml\nGoal: ${hydrationEntry.goal}ml")
            .setPositiveButton("Update") { _: android.content.DialogInterface, _: Int ->
                android.util.Log.d("HydrationFragment", "Simple update clicked")
                Toast.makeText(requireContext(), "Update clicked!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Delete") { _: android.content.DialogInterface, _: Int ->
                android.util.Log.d("HydrationFragment", "Simple delete clicked")
                deleteHydrationEntry(hydrationEntry)
            }
            .setNeutralButton("Cancel", null)
            .show()
    }
    
    private fun deleteHydrationEntry(entry: HydrationEntry) {
        android.util.Log.d("HydrationFragment", "deleteHydrationEntry called for: ${entry.date}")
        val index = hydrationHistory.indexOfFirst { it.id == entry.id }
        android.util.Log.d("HydrationFragment", "Found entry at index: $index")
        
        if (index >= 0) {
            hydrationHistory.removeAt(index)
            historyAdapter.notifyItemRemoved(index)
            saveHydrationHistory()
            updateUI()
            Toast.makeText(requireContext(), "Hydration entry deleted", Toast.LENGTH_SHORT).show()
            android.util.Log.d("HydrationFragment", "Hydration entry deleted successfully")
        } else {
            android.util.Log.e("HydrationFragment", "Entry not found for deletion: ${entry.id}")
            Toast.makeText(requireContext(), "Error: Entry not found", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun saveHydrationHistory() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val json = gson.toJson(hydrationHistory)
        sharedPrefs.edit { putString("hydration_history", json) }
    }
}
