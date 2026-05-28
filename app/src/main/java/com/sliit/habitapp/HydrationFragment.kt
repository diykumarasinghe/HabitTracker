package com.sliit.habitapp

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.work.*
import com.google.gson.Gson
import java.util.concurrent.TimeUnit

class HydrationFragment : Fragment() {

    private lateinit var switchEnable: Switch
    private lateinit var spinnerInterval: Spinner
    private lateinit var btnSave: Button
    private lateinit var tvStatus: TextView
    
    private lateinit var workManager: WorkManager
    private val gson = Gson()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hydration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupSpinner()
        loadSettings()
        
        workManager = WorkManager.getInstance(requireContext())
        
        btnSave.setOnClickListener {
            saveSettings()
        }
        
        switchEnable.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                startHydrationReminders()
            } else {
                stopHydrationReminders()
            }
        }
    }

    private fun initViews(view: View) {
        switchEnable = view.findViewById(R.id.switchEnable)
        spinnerInterval = view.findViewById(R.id.spinnerInterval)
        btnSave = view.findViewById(R.id.btnSave)
        tvStatus = view.findViewById(R.id.tvStatus)
    }

    private fun setupSpinner() {
        val intervals = arrayOf("1 hour", "2 hours", "3 hours", "Custom (30 min)")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, intervals)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerInterval.adapter = adapter
    }

    private fun loadSettings() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("hydrationSettings", null)
        
        if (json != null) {
            val settings: HydrationSettings = gson.fromJson(json, HydrationSettings::class.java)
            switchEnable.isChecked = settings.isEnabled
            
            val intervalIndex = when (settings.intervalMinutes) {
                60 -> 0
                120 -> 1
                180 -> 2
                else -> 3
            }
            spinnerInterval.setSelection(intervalIndex)
        }
        
        updateStatus()
    }

    private fun saveSettings() {
        val intervalMinutes = when (spinnerInterval.selectedItemPosition) {
            0 -> 60
            1 -> 120
            2 -> 180
            else -> 30
        }
        
        val settings = HydrationSettings(
            isEnabled = switchEnable.isChecked,
            intervalMinutes = intervalMinutes
        )
        
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", Context.MODE_PRIVATE)
        val json = gson.toJson(settings)
        sharedPrefs.edit().putString("hydrationSettings", json).apply()
        
        updateStatus()
        
        if (settings.isEnabled) {
            startHydrationReminders()
        } else {
            stopHydrationReminders()
        }
    }

    private fun startHydrationReminders() {
        stopHydrationReminders() // Stop existing work first
        
        val intervalMinutes = when (spinnerInterval.selectedItemPosition) {
            0 -> 60L
            1 -> 120L
            2 -> 180L
            else -> 30L
        }
        
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(true)
            .build()
        
        if (intervalMinutes >= 15) {
            // Use PeriodicWorkRequest for intervals >= 15 minutes
            val hydrationWork = PeriodicWorkRequestBuilder<HydrationWorker>(
                intervalMinutes, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .addTag("hydration_reminder")
                .build()
            
            workManager.enqueueUniquePeriodicWork(
                "hydration_reminder",
                ExistingPeriodicWorkPolicy.UPDATE,
                hydrationWork
            )
        } else {
            // Use OneTimeWorkRequest for shorter intervals
            val hydrationWork = OneTimeWorkRequestBuilder<HydrationWorker>()
                .setConstraints(constraints)
                .addTag("hydration_reminder")
                .build()
            
            workManager.enqueueUniqueWork(
                "hydration_reminder",
                ExistingWorkPolicy.REPLACE,
                hydrationWork
            )
        }
    }

    private fun stopHydrationReminders() {
        workManager.cancelUniqueWork("hydration_reminder")
    }

    private fun updateStatus() {
        val status = if (switchEnable.isChecked) {
            val interval = spinnerInterval.selectedItem.toString()
            "Hydration reminders enabled - $interval"
        } else {
            "Hydration reminders disabled"
        }
        tvStatus.text = status
    }
}
