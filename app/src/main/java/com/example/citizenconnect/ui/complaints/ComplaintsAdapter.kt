package com.example.smartcitizenconnect.ui.complaints

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.utils.DateUtils
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*

/**
 * RecyclerView adapter for displaying complaints list
 */
class ComplaintsAdapter(
    private val onItemClick: (Complaint) -> Unit
) : ListAdapter<Complaint, ComplaintsAdapter.ComplaintViewHolder>(ComplaintDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_complaint, parent, false)
        return ComplaintViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ComplaintViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivThumbnail: ImageView = itemView.findViewById(R.id.ivThumbnail)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        private val tvCreatedAt: TextView = itemView.findViewById(R.id.tvCreatedAt)
        private val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        private val statusBadge: Chip = itemView.findViewById(R.id.statusBadge)
        private val priorityIndicator: View = itemView.findViewById(R.id.priorityIndicator)

        fun bind(complaint: Complaint) {
            // Set title
            tvTitle.text = complaint.title

            // Set description
            tvDescription.text = complaint.description

            // Set category
            tvCategory.text = complaint.category

            // Set created date
            tvCreatedAt.text = formatCreatedAt(complaint.createdAt?.toDate()?.time ?: 0L)

            // Set location
            tvLocation.text = complaint.location?.address ?: "Location not available"

            // Set status badge
            setupStatusBadge(complaint.status)

            // Set priority indicator
            setupPriorityIndicator(complaint.priority)

            // Load thumbnail image
            loadThumbnail(complaint.photoUrl)

            // Set click listener
            itemView.setOnClickListener {
                onItemClick(complaint)
            }
        }

        private fun setupStatusBadge(status: String) {
            statusBadge.text = status.replaceFirstChar { 
                if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
            }
            
            val (backgroundColor, textColor) = when (status.lowercase(Locale.getDefault())) {
                "pending" -> R.color.status_pending to android.R.color.white
                "in progress" -> R.color.status_in_progress to android.R.color.white
                "resolved" -> R.color.status_resolved to android.R.color.white
                "rejected" -> R.color.status_rejected to android.R.color.white
                else -> R.color.secondary to android.R.color.white
            }
            
            statusBadge.setChipBackgroundColorResource(backgroundColor)
            statusBadge.setTextColor(ContextCompat.getColor(itemView.context, textColor))
        }

        private fun setupPriorityIndicator(priority: String?) {
            val color = when (priority?.lowercase(Locale.getDefault())) {
                "high" -> R.color.priority_high
                "medium" -> R.color.priority_medium
                "low" -> R.color.priority_low
                else -> R.color.priority_medium
            }
            
            priorityIndicator.setBackgroundColor(
                ContextCompat.getColor(itemView.context, color)
            )
        }

        private fun loadThumbnail(photoUrl: String?) {
            if (!photoUrl.isNullOrEmpty()) {
                Glide.with(itemView.context)
                    .load(photoUrl)
                    .apply(
                        RequestOptions()
                            .placeholder(R.drawable.ic_image_placeholder)
                            .error(R.drawable.ic_image_placeholder)
                            .transform(RoundedCorners(8))
                    )
                    .into(ivThumbnail)
            } else {
                ivThumbnail.setImageResource(R.drawable.ic_image_placeholder)
            }
        }

        private fun formatCreatedAt(createdAt: Long): String {
            return DateUtils.getRelativeTimeString(createdAt)
        }
    }

    class ComplaintDiffCallback : DiffUtil.ItemCallback<Complaint>() {
        override fun areItemsTheSame(oldItem: Complaint, newItem: Complaint): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Complaint, newItem: Complaint): Boolean {
            return oldItem == newItem
        }
    }
}

