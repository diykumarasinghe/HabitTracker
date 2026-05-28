package com.sliit.habitapp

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
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sliit.habitapp.data.HydrationEntry
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private lateinit var progressIndicator: CircularProgressIndicator
    private lateinit var tvCurrentAmount: TextView
    private lateinit var tvGoalAmount: TextView
    private lateinit var tvPercentage: TextView
    private lateinit var btn250ml: MaterialButton
    private lateinit var btn500ml: MaterialButton
    private lateinit var btn750ml: MaterialButton
    private lateinit var btn1l: MaterialButton
    private lateinit var etCustomAmount: EditText
    private lateinit var btnAddCustom: MaterialButton
    private lateinit var rvTodayHistory: RecyclerView
    private lateinit var historyAdapter: SimpleHydrationAdapter

    private val gson = Gson()
    private var hydrationEntries = mutableListOf<HydrationEntry>()
    private var dailyGoal = 2000 // Default goal in ml

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        setupRecyclerView()
        loadHydrationData()
        setupClickListeners()
        updateProgress()
    }

    private fun initViews(view: View) {
        progressIndicator = view.findViewById(R.id.progressIndicator)
        tvCurrentAmount = view.findViewById(R.id.tvCurrentAmount)
        tvGoalAmount = view.findViewById(R.id.tvGoalAmount)
        tvPercentage = view.findViewById(R.id.tvPercentage)
        btn250ml = view.findViewById(R.id.btn250ml)
        btn500ml = view.findViewById(R.id.btn500ml)
        btn750ml = view.findViewById(R.id.btn750ml)
        btn1l = view.findViewById(R.id.btn1l)
        etCustomAmount = view.findViewById(R.id.etCustomAmount)
        btnAddCustom = view.findViewById(R.id.btnAddCustom)
        rvTodayHistory = view.findViewById(R.id.rvTodayHistory)
    }

    private fun setupRecyclerView() {
        historyAdapter = SimpleHydrationAdapter(hydrationEntries) { entry ->
            // Handle edit/delete if needed
        }
        rvTodayHistory.layoutManager = LinearLayoutManager(requireContext())
        rvTodayHistory.adapter = historyAdapter
    }

    private fun loadHydrationData() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", android.content.Context.MODE_PRIVATE)
        val hydrationHistoryJson = sharedPrefs.getString("hydration_history", null)
        
        if (hydrationHistoryJson != null) {
            try {
                val type = object : TypeToken<MutableList<HydrationEntry>>() {}.type
                val allEntries = gson.fromJson<MutableList<HydrationEntry>>(hydrationHistoryJson, type)
                
                // Filter today's entries
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                hydrationEntries.clear()
                hydrationEntries.addAll(allEntries.filter { it.date == today })
                
                historyAdapter.notifyDataSetChanged()
            } catch (e: Exception) {
                android.util.Log.e("HomeFragment", "Error loading hydration data: ${e.message}")
            }
        }
    }

    private fun setupClickListeners() {
        btn250ml.setOnClickListener { addHydration(250) }
        btn500ml.setOnClickListener { addHydration(500) }
        btn750ml.setOnClickListener { addHydration(750) }
        btn1l.setOnClickListener { addHydration(1000) }
        
        btnAddCustom.setOnClickListener {
            val customAmount = etCustomAmount.text.toString().toIntOrNull()
            if (customAmount != null && customAmount > 0) {
                addHydration(customAmount)
                etCustomAmount.text.clear()
            } else {
                Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun addHydration(amount: Int) {
        val entry = HydrationEntry(
            amount = amount,
            goal = dailyGoal,
            percentage = 0
        )
        
        hydrationEntries.add(entry)
        saveHydrationData()
        historyAdapter.notifyDataSetChanged()
        updateProgress()
        
        Toast.makeText(requireContext(), "Added ${amount}ml", Toast.LENGTH_SHORT).show()
    }

    private fun saveHydrationData() {
        val sharedPrefs = requireContext().getSharedPreferences("WellnessPrefs", android.content.Context.MODE_PRIVATE)
        val allEntriesJson = sharedPrefs.getString("hydration_history", null)
        
        val allEntries = if (allEntriesJson != null) {
            try {
                val type = object : TypeToken<MutableList<HydrationEntry>>() {}.type
                gson.fromJson<MutableList<HydrationEntry>>(allEntriesJson, type)
            } catch (e: Exception) {
                mutableListOf()
            }
        } else {
            mutableListOf()
        }
        
        // Update today's entries
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        allEntries.removeAll { it.date == today }
        allEntries.addAll(hydrationEntries)
        
        val json = gson.toJson(allEntries)
        sharedPrefs.edit().putString("hydration_history", json).apply()
    }

    private fun updateProgress() {
        val totalAmount = hydrationEntries.sumOf { it.amount }
        val percentage = if (dailyGoal > 0) {
            ((totalAmount.toFloat() / dailyGoal) * 100).toInt()
        } else {
            0
        }
        
        tvCurrentAmount.text = "${totalAmount} ml"
        tvGoalAmount.text = "of ${dailyGoal} ml"
        tvPercentage.text = "${percentage}%"
        
        progressIndicator.progress = percentage
    }

    // Simple adapter for hydration history
    inner class SimpleHydrationAdapter(
        private val entries: List<HydrationEntry>,
        private val onItemClick: (HydrationEntry) -> Unit = {}
    ) : RecyclerView.Adapter<SimpleHydrationAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvAmount: TextView = view.findViewById(R.id.tvAmount)
            val tvTime: TextView = view.findViewById(R.id.tvTime)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_simple_hydration, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val entry = entries[position]
            holder.tvAmount.text = "${entry.amount} ml"
            
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            holder.tvTime.text = timeFormat.format(Date(entry.timestamp))
            
            holder.itemView.setOnClickListener {
                onItemClick(entry)
            }
        }

        override fun getItemCount() = entries.size
    }
}
