package com.example.smartcitizenconnect.officer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.databinding.ItemComplaintOfficerBinding

class OfficerComplaintsAdapter(
    private val onComplaintClick: (Complaint) -> Unit
) : RecyclerView.Adapter<OfficerComplaintsAdapter.ComplaintViewHolder>() {

    private var complaints: List<Complaint> = emptyList()

    fun updateComplaints(newComplaints: List<Complaint>) {
        complaints = newComplaints
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val binding = ItemComplaintOfficerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ComplaintViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        holder.bind(complaints[position])
    }

    override fun getItemCount(): Int = complaints.size

    inner class ComplaintViewHolder(
        private val binding: ItemComplaintOfficerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(complaint: Complaint) {
            binding.apply {
                complaintTitle.text = complaint.title
                complaintDescription.text = complaint.description
                complaintCategory.text = complaint.category
                complaintDate.text = complaint.createdAt?.toDate()?.toString() ?: "N/A"

                // Status chip styling
                complaintStatus.text = complaint.status
                when (complaint.status.lowercase()) {
                    "pending" -> {
                        complaintStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light)
                    }
                    "in progress" -> {
                        complaintStatus.setChipBackgroundColorResource(android.R.color.holo_blue_light)
                    }
                    "resolved" -> {
                        complaintStatus.setChipBackgroundColorResource(android.R.color.holo_green_light)
                    }
                    "rejected" -> {
                        complaintStatus.setChipBackgroundColorResource(android.R.color.holo_red_light)
                    }
                }

                // Priority chip styling
                complaintPriority.text = complaint.priority
                when (complaint.priority.lowercase()) {
                    "low" -> {
                        complaintPriority.setChipBackgroundColorResource(android.R.color.holo_green_light)
                    }
                    "medium" -> {
                        complaintPriority.setChipBackgroundColorResource(android.R.color.holo_orange_light)
                    }
                    "high", "urgent" -> {
                        complaintPriority.setChipBackgroundColorResource(android.R.color.holo_red_light)
                    }
                }

                root.setOnClickListener {
                    onComplaintClick(complaint)
                }
            }
        }
    }
}
