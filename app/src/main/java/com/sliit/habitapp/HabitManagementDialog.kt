package com.sliit.habitapp

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.sliit.habitapp.data.*
import java.text.SimpleDateFormat
import java.util.*

class HabitManagementDialog : DialogFragment() {
    
    private lateinit var habit: com.sliit.habitapp.data.Habit
    private var isEditMode = false
    private lateinit var onSaveCallback: (com.sliit.habitapp.data.Habit) -> Unit
    private lateinit var onDeleteCallback: (com.sliit.habitapp.data.Habit) -> Unit
    
    // Views
    private lateinit var etTitle: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var etTargetValue: TextInputEditText
    private lateinit var etUnit: TextInputEditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerPriority: Spinner
    private lateinit var spinnerFrequency: Spinner
    private lateinit var switchActive: Switch
    private lateinit var etReminderTime: TextInputEditText
    
    companion object {
        fun newInstance(
            habit: com.sliit.habitapp.data.Habit? = null,
            onSave: (com.sliit.habitapp.data.Habit) -> Unit,
            onDelete: (com.sliit.habitapp.data.Habit) -> Unit
        ): HabitManagementDialog {
            val dialog = HabitManagementDialog()
            dialog.habit = habit ?: com.sliit.habitapp.data.Habit(title = "New Habit")
            dialog.isEditMode = habit != null
            dialog.onSaveCallback = onSave
            dialog.onDeleteCallback = onDelete
            return dialog
        }
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (isEditMode) "Edit Habit" else "Add New Habit")
            .setView(createDialogView())
            .setPositiveButton(if (isEditMode) "Update" else "Add") { _, _ ->
                saveHabit()
            }
            .setNegativeButton("Cancel", null)
            .apply {
                if (isEditMode) {
                    setNeutralButton("Delete") { _, _ ->
                        showDeleteConfirmation()
                    }
                }
            }
            .create()
    }
    
    private fun createDialogView(): View {
        val inflater = LayoutInflater.from(requireContext())
        val view = inflater.inflate(R.layout.dialog_habit_management, null)
        
        initViews(view)
        setupSpinners()
        populateFields()
        
        return view
    }
    
    private fun initViews(view: View) {
        etTitle = view.findViewById(R.id.etTitle)
        etDescription = view.findViewById(R.id.etDescription)
        etTargetValue = view.findViewById(R.id.etTargetValue)
        etUnit = view.findViewById(R.id.etUnit)
        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        spinnerPriority = view.findViewById(R.id.spinnerPriority)
        spinnerFrequency = view.findViewById(R.id.spinnerFrequency)
        switchActive = view.findViewById(R.id.switchActive)
        etReminderTime = view.findViewById(R.id.etReminderTime)
    }
    
    private fun setupSpinners() {
        // Category spinner
        val categories = HabitCategory.values()
        val categoryAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories.map { it.displayName }
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = categoryAdapter
        
        // Priority spinner
        val priorities = HabitPriority.values()
        val priorityAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            priorities.map { it.displayName }
        )
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPriority.adapter = priorityAdapter
        
        // Frequency spinner
        val frequencies = HabitFrequency.values()
        val frequencyAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            frequencies.map { it.displayName }
        )
        frequencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFrequency.adapter = frequencyAdapter
    }
    
    private fun populateFields() {
        if (isEditMode) {
            etTitle.setText(habit.title)
            etDescription.setText(habit.description)
            etTargetValue.setText(habit.targetValue.toString())
            etUnit.setText(habit.unit)
            switchActive.isChecked = habit.isActive
            etReminderTime.setText(habit.reminderTime ?: "")
            
            // Set spinner selections
            spinnerCategory.setSelection(HabitCategory.values().indexOf(habit.category))
            spinnerPriority.setSelection(HabitPriority.values().indexOf(habit.priority))
            spinnerFrequency.setSelection(HabitFrequency.values().indexOf(habit.frequency))
        }
    }
    
    private fun saveHabit() {
        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val targetValue = etTargetValue.text.toString().trim().toIntOrNull() ?: 1
        val unit = etUnit.text.toString().trim().ifEmpty { "times" }
        val reminderTime = etReminderTime.text.toString().trim().ifEmpty { null }
        
        if (title.isEmpty()) {
            etTitle.error = "Title is required"
            return
        }
        
        val updatedHabit = habit.copy(
            title = title,
            description = description,
            targetValue = targetValue,
            unit = unit,
            category = HabitCategory.values()[spinnerCategory.selectedItemPosition],
            priority = HabitPriority.values()[spinnerPriority.selectedItemPosition],
            frequency = HabitFrequency.values()[spinnerFrequency.selectedItemPosition],
            isActive = switchActive.isChecked,
            reminderTime = reminderTime,
            updatedAt = System.currentTimeMillis()
        )
        
        onSaveCallback(updatedHabit)
        dismiss()
    }
    
    private fun showDeleteConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.title}'? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                onDeleteCallback(habit)
                dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
