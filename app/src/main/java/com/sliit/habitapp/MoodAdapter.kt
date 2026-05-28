package com.sliit.habitapp

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MoodAdapter(
    private val moodEntries: List<MoodEntry>,
    private val onMoodClick: (MoodEntry) -> Unit = {}
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_history, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val entry = moodEntries[position]
        holder.bind(entry)
    }

    override fun getItemCount(): Int = moodEntries.size

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMoodEmoji: TextView = itemView.findViewById(R.id.tvMoodEmoji)
        private val tvMoodDate: TextView = itemView.findViewById(R.id.tvMoodDate)
        private val tvMoodLabel: TextView = itemView.findViewById(R.id.tvMoodLabel)
        private val tvMoodNote: TextView = itemView.findViewById(R.id.tvMoodNote)

        fun bind(entry: MoodEntry) {
            // Set click listener for the entire item
            itemView.setOnClickListener {
                android.util.Log.d("MoodAdapter", "Mood item clicked: ${entry.emoji}")
                // Show a simple toast to confirm click is working
                android.widget.Toast.makeText(itemView.context, "Mood clicked: ${entry.emoji}", android.widget.Toast.LENGTH_SHORT).show()
                onMoodClick(entry)
            }
            
            // Also make sure the item view is clickable
            itemView.isClickable = true
            itemView.isFocusable = true
            tvMoodEmoji.text = entry.emoji
            
            // Format date
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(
                Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)
            )
            
            tvMoodDate.text = when (entry.date) {
                today -> "Today"
                yesterday -> "Yesterday"
                else -> {
                    // Format as "Fri, Sep 26" like in the image
                    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val outputFormat = SimpleDateFormat("E, MMM dd", Locale.getDefault())
                    try {
                        val date = inputFormat.parse(entry.date)
                        outputFormat.format(date ?: Date())
                    } catch (e: Exception) {
                        entry.date
                    }
                }
            }
            
            // Set mood label based on emoji
            val moodLabel = when (entry.emoji) {
                "😃" -> "Very Happy"
                "🙂" -> "Happy"  
                "😐" -> "Neutral"
                "😔" -> "Sad"
                "😡" -> "Very Sad"
                else -> "Neutral"
            }
            tvMoodLabel.text = moodLabel
            
            // Set mood-specific colors
            val (textColor, backgroundColor) = when (entry.emoji) {
                "😃" -> Pair("#10B981", "#D1FAE5") // Green
                "🙂" -> Pair("#6366F1", "#E0E7FF") // Blue
                "😐" -> Pair("#F59E0B", "#FEF3C7") // Yellow
                "😔" -> Pair("#F97316", "#FED7AA") // Orange
                "😡" -> Pair("#EF4444", "#FEE2E2") // Red
                else -> Pair("#64748B", "#F1F5F9") // Gray
            }
            
            tvMoodLabel.setTextColor(android.graphics.Color.parseColor(textColor))
            tvMoodLabel.background = createMoodLabelBackground(backgroundColor)
            
            // Set note - use actual notes or default based on emoji
            val noteText = if (entry.notes != null && entry.notes.isNotEmpty()) {
                entry.notes
            } else {
                when (entry.emoji) {
                    "😃" -> "Amazing day! Got promoted at work"
                    "🙂" -> "Had a productive day at work!"
                    "😐" -> "Average day, nothing special"
                    "😔" -> "Feeling a bit down today"
                    "😡" -> "Had a productive day at work!"
                    else -> "Mood recorded"
                }
            }
            tvMoodNote.text = noteText
            tvMoodNote.visibility = View.VISIBLE
        }
        
        private fun createMoodLabelBackground(backgroundColor: String): GradientDrawable {
            return GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(android.graphics.Color.parseColor(backgroundColor))
                cornerRadius = 12f
                setStroke(1, android.graphics.Color.parseColor("#E2E8F0"))
            }
        }
    }
}