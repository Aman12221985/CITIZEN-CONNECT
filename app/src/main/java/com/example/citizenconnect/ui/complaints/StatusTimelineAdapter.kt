package com.example.smartcitizenconnect.ui.complaints

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.utils.DateUtils

/**
 * Adapter for status timeline items
 */
class StatusTimelineAdapter(
    private val timelineItems: List<StatusTimelineItem>
) : RecyclerView.Adapter<StatusTimelineAdapter.TimelineViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimelineViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_status_timeline, parent, false)
        return TimelineViewHolder(view)
    }

    override fun onBindViewHolder(holder: TimelineViewHolder, position: Int) {
        holder.bind(timelineItems[position], position == timelineItems.size - 1)
    }

    override fun getItemCount(): Int = timelineItems.size

    inner class TimelineViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
        private val indicatorCircle: View = itemView.findViewById(R.id.indicatorCircle)
        private val verticalLine: View = itemView.findViewById(R.id.verticalLine)

        fun bind(item: StatusTimelineItem, isLast: Boolean) {
            tvStatus.text = item.status
            tvDescription.text = item.description
            tvTimestamp.text = DateUtils.getRelativeTimeString(item.timestamp)

            // Hide vertical line for last item
            verticalLine.visibility = if (isLast) View.GONE else View.VISIBLE

            // Set indicator color based on completion status
            val color = if (item.isCompleted) {
                ContextCompat.getColor(itemView.context, R.color.primary)
            } else {
                ContextCompat.getColor(itemView.context, R.color.secondary)
            }
            
            indicatorCircle.setBackgroundColor(color)
        }
    }
}

/**
 * Data class for status timeline items
 */
data class StatusTimelineItem(
    val status: String,
    val description: String,
    val timestamp: Long,
    val isCompleted: Boolean
)

