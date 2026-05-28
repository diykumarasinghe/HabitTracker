package com.sliit.habitapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sliit.habitapp.data.MealPlan
import com.sliit.habitapp.data.MealType

class MealPlanAdapter(
    private var mealPlans: List<MealPlan>,
    private val onItemClick: (MealPlan) -> Unit
) : RecyclerView.Adapter<MealPlanAdapter.MealPlanViewHolder>() {

    class MealPlanViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvTotalCalories: TextView = itemView.findViewById(R.id.tvTotalCalories)
        val tvMealsCount: TextView = itemView.findViewById(R.id.tvMealsCount)
        val tvCompletionStatus: TextView = itemView.findViewById(R.id.tvCompletionStatus)
        val tvMealsList: TextView = itemView.findViewById(R.id.tvMealsList)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MealPlanViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_meal_plan, parent, false)
        return MealPlanViewHolder(view)
    }

    override fun onBindViewHolder(holder: MealPlanViewHolder, position: Int) {
        val mealPlan = mealPlans[position]
        
        holder.tvDate.text = formatDate(mealPlan.date)
        holder.tvTotalCalories.text = "${mealPlan.totalCalories} cal"
        holder.tvMealsCount.text = "${mealPlan.meals.size} meals"
        
        val completedMeals = mealPlan.meals.count { it.isCompleted }
        val totalMeals = mealPlan.meals.size
        holder.tvCompletionStatus.text = "$completedMeals/$totalMeals completed"
        
        val mealsText = mealPlan.meals.joinToString("\n") { meal ->
            val status = if (meal.isCompleted) "✅" else "⏳"
            "$status ${meal.mealType.icon} ${meal.mealType.displayName} (${meal.actualCalories}/${meal.targetCalories} cal)"
        }
        holder.tvMealsList.text = mealsText
        
        holder.itemView.setOnClickListener {
            onItemClick(mealPlan)
        }
    }

    override fun getItemCount(): Int = mealPlans.size

    fun updateData(newMealPlans: List<MealPlan>) {
        mealPlans = newMealPlans
        notifyDataSetChanged()
    }

    private fun formatDate(dateStr: String): String {
        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val outputFormat = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
        return try {
            val date = inputFormat.parse(dateStr)
            outputFormat.format(date ?: java.util.Date())
        } catch (e: Exception) {
            dateStr
        }
    }
}

