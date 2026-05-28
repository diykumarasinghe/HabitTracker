package com.sliit.habitapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.sliit.habitapp.data.*
import java.text.SimpleDateFormat
import java.util.*

class HabitsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddHabit: Button
    private lateinit var tvActiveHabits: TextView
    private lateinit var tvTotalCompletions: TextView
    private lateinit var tvAvgProgress: TextView
    
    private lateinit var habitsAdapter: EnhancedHabitsAdapter
    private lateinit var wellnessDatabase: WellnessDatabase
    private val habitsList = mutableListOf<com.sliit.habitapp.data.Habit>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits_wellness, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            initViews(view)
            setupDatabase()
            setupRecyclerView()
            loadHabits()
            updateProgress()
            
            btnAddHabit.setOnClickListener {
                showAddHabitDialog()
            }
        } catch (e: Exception) {
            android.util.Log.e("HabitsFragment", "Error in onViewCreated: ${e.message}")
            // Show error message to user
            Toast.makeText(requireContext(), "Error loading habits: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun setupDatabase() {
        wellnessDatabase = WellnessDatabase(requireContext())
    }

    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.recyclerViewHabits)
        btnAddHabit = view.findViewById(R.id.btnAddHabit)
        tvActiveHabits = view.findViewById(R.id.tvActiveHabits)
        tvTotalCompletions = view.findViewById(R.id.tvTotalCompletions)
        tvAvgProgress = view.findViewById(R.id.tvAvgProgress)
    }

    private fun setupRecyclerView() {
        habitsAdapter = EnhancedHabitsAdapter(
            habitsList,
            onHabitChecked = { habit, isChecked ->
                toggleHabitCompletion(habit)
            },
            onHabitEdit = { habit ->
                showEditHabitDialog(habit)
            },
            onHabitDelete = { habit ->
                showDeleteHabitDialog(habit)
            },
            onHabitView = { habit ->
                // View habit details - could show a detail dialog
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = habitsAdapter
    }

    private fun loadHabits() {
        habitsList.clear()
        habitsList.addAll(wellnessDatabase.getHabits())
        habitsAdapter.notifyDataSetChanged()
    }

    private fun toggleHabitCompletion(habit: com.sliit.habitapp.data.Habit) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        // Get existing entry for today
        val existingEntries = wellnessDatabase.getHabitEntriesByDate(today)
        val todayEntry = existingEntries.find { it.habitId == habit.id }
        
        if (todayEntry != null) {
            // Toggle completion
            val newValue = if (todayEntry.completedValue >= habit.targetValue) 0 else habit.targetValue
            val updatedEntry = todayEntry.copy(completedValue = newValue)
            wellnessDatabase.saveHabitEntry(updatedEntry)
        } else {
            // Create new entry
            val newEntry = HabitEntry(
                habitId = habit.id,
                date = today,
                completedValue = habit.targetValue,
                notes = "Completed"
            )
            wellnessDatabase.saveHabitEntry(newEntry)
        }
        
        updateProgress()
    }

    // Removed old saveHabits method as we're now using WellnessDatabase

    private fun updateProgress() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val todayEntries = wellnessDatabase.getHabitEntriesByDate(today)
        val activeHabits = wellnessDatabase.getActiveHabits()
        
        val completedCount = todayEntries.count { entry ->
            val habit = activeHabits.find { it.id == entry.habitId }
            habit != null && entry.completedValue >= habit.targetValue
        }
        val totalCount = activeHabits.size
        
        val percentage = if (totalCount > 0) (completedCount * 100) / totalCount else 0
        
        // Update stats cards
        tvActiveHabits.text = totalCount.toString()
        tvTotalCompletions.text = completedCount.toString()
        tvAvgProgress.text = "$percentage%"
    }

    private fun showAddHabitDialog() {
        val dialog = HabitManagementDialog.newInstance(
            habit = null,
            onSave = { habit ->
                wellnessDatabase.saveHabit(habit)
                loadHabits()
                updateProgress()
            },
            onDelete = { }
        )
        dialog.show(parentFragmentManager, "AddHabitDialog")
    }
    
    private fun showEditHabitDialog(habit: com.sliit.habitapp.data.Habit) {
        val dialog = HabitManagementDialog.newInstance(
            habit = habit,
            onSave = { updatedHabit ->
                wellnessDatabase.saveHabit(updatedHabit)
                loadHabits()
                updateProgress()
            },
            onDelete = { }
        )
        dialog.show(parentFragmentManager, "EditHabitDialog")
    }
    
    private fun showDeleteHabitDialog(habit: com.sliit.habitapp.data.Habit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                wellnessDatabase.deleteHabit(habit.id)
                loadHabits()
                updateProgress()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetTodayHabits() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Reset Today's Habits")
            .setMessage("Are you sure you want to uncheck all habits for today?")
            .setPositiveButton("Reset") { _, _ ->
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val todayEntries = wellnessDatabase.getHabitEntriesByDate(today)
                todayEntries.forEach { entry ->
                    val resetEntry = entry.copy(completedValue = 0)
                    wellnessDatabase.saveHabitEntry(resetEntry)
                }
                updateProgress()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
