package com.sliit.habitapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.sliit.habitapp.data.Habit as WellnessHabit
import com.sliit.habitapp.data.HabitCategory
import com.sliit.habitapp.data.HabitPriority

class EnhancedHabitsAdapter(
    private val habits: MutableList<WellnessHabit>,
    private val onHabitChecked: (WellnessHabit, Boolean) -> Unit,
    private val onHabitEdit: (WellnessHabit) -> Unit,
    private val onHabitDelete: (WellnessHabit) -> Unit,
    private val onHabitView: (WellnessHabit) -> Unit
) : RecyclerView.Adapter<EnhancedHabitsAdapter.HabitViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit_wellness, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.bind(habit)
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabit(updatedHabit: WellnessHabit) {
        val index = habits.indexOfFirst { it.id == updatedHabit.id }
        if (index != -1) {
            habits[index] = updatedHabit
            notifyItemChanged(index)
        }
    }

    fun removeHabit(habit: WellnessHabit) {
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun addHabit(habit: WellnessHabit) {
        habits.add(habit)
        notifyItemInserted(habits.size - 1)
    }

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHabitTitle: TextView = itemView.findViewById(R.id.tvHabitTitle)
        private val tvHabitDescription: TextView = itemView.findViewById(R.id.tvHabitDescription)
        private val tvWeeklyProgress: TextView = itemView.findViewById(R.id.tvWeeklyProgress)
        private val tvWeeklyStatus: TextView = itemView.findViewById(R.id.tvWeeklyStatus)
        private val tvStreak: TextView = itemView.findViewById(R.id.tvStreak)
        private val progressBarWeekly: ProgressBar = itemView.findViewById(R.id.progressBarWeekly)
        private val btnMarkDone: Button = itemView.findViewById(R.id.btnMarkDone)
        private val ivEdit: ImageView = itemView.findViewById(R.id.ivEdit)
        private val ivDelete: ImageView = itemView.findViewById(R.id.ivDelete)

        fun bind(habit: WellnessHabit) {
            // Safe null handling for all fields
            tvHabitTitle.text = habit.title ?: "Untitled Habit"
            tvHabitDescription.text = habit.description?.ifEmpty { "No description" } ?: "No description"
            
            // Calculate weekly progress (mock data for now)
            val weeklyProgress = 40 // This should be calculated based on actual completion data
            tvWeeklyProgress.text = "$weeklyProgress%"
            progressBarWeekly.progress = weeklyProgress
            
            // Weekly status
            tvWeeklyStatus.text = "2 / 5 this week"
            
            // Streak (show only if > 0)
            if (habit.streakCount > 0) {
                tvStreak.text = "🔥 ${habit.streakCount} day streak"
                tvStreak.visibility = View.VISIBLE
            } else {
                tvStreak.visibility = View.GONE
            }

            // Set up click listeners
            btnMarkDone.setOnClickListener {
                onHabitChecked(habit, true)
            }

            ivEdit.setOnClickListener {
                onHabitEdit(habit)
            }

            ivDelete.setOnClickListener {
                onHabitDelete(habit)
            }

            // Make entire card clickable for viewing details
            itemView.setOnClickListener {
                onHabitView(habit)
            }
        }

        private fun getCategoryColor(category: HabitCategory): Int {
            return when (category) {
                HabitCategory.HEALTH -> R.color.habit_health
                HabitCategory.FITNESS -> R.color.habit_fitness
                HabitCategory.MENTAL -> R.color.habit_mental
                HabitCategory.SOCIAL -> R.color.habit_social
                HabitCategory.LEARNING -> R.color.habit_learning
                HabitCategory.PRODUCTIVITY -> R.color.habit_productivity
                HabitCategory.CREATIVE -> R.color.habit_creative
                HabitCategory.SPIRITUAL -> R.color.habit_spiritual
                HabitCategory.PERSONAL -> R.color.wellness_primary
            }
        }

        private fun getPriorityColor(priority: HabitPriority): Int {
            return when (priority) {
                HabitPriority.LOW -> R.color.wellness_success
                HabitPriority.MEDIUM -> R.color.wellness_warning
                HabitPriority.HIGH -> R.color.wellness_error
                HabitPriority.CRITICAL -> R.color.wellness_error
            }
        }
    }
}
