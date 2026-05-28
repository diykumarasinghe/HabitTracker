package com.sliit.habitapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class ThemeAdapter(
    private val themes: List<ThemeManager.Theme>,
    private val onThemeSelected: (ThemeManager.Theme) -> Unit
) : RecyclerView.Adapter<ThemeAdapter.ThemeViewHolder>() {
    
    private var selectedTheme: ThemeManager.Theme? = null
    
    fun updateSelection(theme: ThemeManager.Theme) {
        selectedTheme = theme
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThemeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_theme, parent, false)
        return ThemeViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ThemeViewHolder, position: Int) {
        val theme = themes[position]
        holder.bind(theme, theme == selectedTheme)
    }
    
    override fun getItemCount(): Int = themes.size
    
    inner class ThemeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.cardTheme)
        private val textThemeName: TextView = itemView.findViewById(R.id.textThemeName)
        private val textThemeDescription: TextView = itemView.findViewById(R.id.textThemeDescription)
        
        fun bind(theme: ThemeManager.Theme, isSelected: Boolean) {
            textThemeName.text = theme.displayName
            textThemeDescription.text = getThemeDescription(theme)
            
            // Apply theme colors
            when (theme) {
                ThemeManager.Theme.OCEAN -> {
                    cardView.setCardBackgroundColor(itemView.context.getColor(R.color.ocean_surface))
                    textThemeName.setTextColor(itemView.context.getColor(R.color.ocean_primary))
                }
                ThemeManager.Theme.SUNSET -> {
                    cardView.setCardBackgroundColor(itemView.context.getColor(R.color.sunset_surface))
                    textThemeName.setTextColor(itemView.context.getColor(R.color.sunset_primary))
                }
                ThemeManager.Theme.FOREST -> {
                    cardView.setCardBackgroundColor(itemView.context.getColor(R.color.forest_surface))
                    textThemeName.setTextColor(itemView.context.getColor(R.color.forest_primary))
                }
                ThemeManager.Theme.NEON -> {
                    cardView.setCardBackgroundColor(itemView.context.getColor(R.color.neon_surface))
                    textThemeName.setTextColor(itemView.context.getColor(R.color.neon_primary))
                }
                ThemeManager.Theme.COSMIC -> {
                    cardView.setCardBackgroundColor(itemView.context.getColor(R.color.cosmic_surface))
                    textThemeName.setTextColor(itemView.context.getColor(R.color.cosmic_primary))
                }
            }
            
            // Selection state
            cardView.strokeWidth = if (isSelected) 4 else 0
            cardView.strokeColor = if (isSelected) {
                itemView.context.getColor(R.color.wellness_primary)
            } else {
                itemView.context.getColor(android.R.color.transparent)
            }
            
            cardView.setOnClickListener {
                onThemeSelected(theme)
            }
        }
        
        private fun getThemeDescription(theme: ThemeManager.Theme): String {
            return when (theme) {
                ThemeManager.Theme.OCEAN -> "Calming blue tones for focus"
                ThemeManager.Theme.SUNSET -> "Warm orange and pink vibes"
                ThemeManager.Theme.FOREST -> "Natural green energy"
                ThemeManager.Theme.NEON -> "Bold purple and pink neon"
                ThemeManager.Theme.COSMIC -> "Modern indigo and teal"
            }
        }
    }
}
