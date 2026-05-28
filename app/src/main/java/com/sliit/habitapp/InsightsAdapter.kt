package com.sliit.habitapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class InsightsAdapter(
    private val insights: List<DashboardFragment.Insight>
) : RecyclerView.Adapter<InsightsAdapter.InsightViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InsightViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_insight, parent, false)
        return InsightViewHolder(view)
    }

    override fun onBindViewHolder(holder: InsightViewHolder, position: Int) {
        val insight = insights[position]
        holder.bind(insight)
    }

    override fun getItemCount(): Int = insights.size

    inner class InsightViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val insightCard: MaterialCardView = itemView.findViewById(R.id.insightCard)
        private val tvIcon: TextView = itemView.findViewById(R.id.tvIcon)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)

        fun bind(insight: DashboardFragment.Insight) {
            tvIcon.text = insight.icon
            tvTitle.text = insight.title
            tvMessage.text = insight.message
            
            // Set card color based on insight type
            val cardColor = when (insight.type) {
                DashboardFragment.InsightType.SUCCESS -> ContextCompat.getColor(itemView.context, R.color.wellness_success_light)
                DashboardFragment.InsightType.INFO -> ContextCompat.getColor(itemView.context, R.color.wellness_info_light)
                DashboardFragment.InsightType.WARNING -> ContextCompat.getColor(itemView.context, R.color.wellness_warning_light)
                DashboardFragment.InsightType.ERROR -> ContextCompat.getColor(itemView.context, R.color.wellness_error_light)
            }
            insightCard.setCardBackgroundColor(cardColor)
            
            // Set title color based on insight type
            val titleColor = when (insight.type) {
                DashboardFragment.InsightType.SUCCESS -> ContextCompat.getColor(itemView.context, R.color.wellness_success)
                DashboardFragment.InsightType.INFO -> ContextCompat.getColor(itemView.context, R.color.wellness_info)
                DashboardFragment.InsightType.WARNING -> ContextCompat.getColor(itemView.context, R.color.wellness_warning)
                DashboardFragment.InsightType.ERROR -> ContextCompat.getColor(itemView.context, R.color.wellness_error)
            }
            tvTitle.setTextColor(titleColor)
        }
    }
}
