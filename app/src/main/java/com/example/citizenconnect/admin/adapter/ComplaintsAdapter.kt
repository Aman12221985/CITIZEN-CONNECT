package com.example.smartcitizenconnect.admin.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.databinding.ItemComplaintAdminBinding

class ComplaintsAdapter(private var complaints: List<Complaint>) : RecyclerView.Adapter<ComplaintsAdapter.ComplaintViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val binding = ItemComplaintAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ComplaintViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        holder.bind(complaints[position])
    }

    override fun getItemCount() = complaints.size

    fun updateComplaints(newComplaints: List<Complaint>) {
        complaints = newComplaints
        notifyDataSetChanged()
    }

    inner class ComplaintViewHolder(private val binding: ItemComplaintAdminBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(complaint: Complaint) {
            binding.complaintTitle.text = complaint.title
            if (complaint.id.length >= 8) {
                binding.complaintId.text = "#${complaint.id.substring(0, 8)}"
            } else {
                binding.complaintId.text = "#${complaint.id}"
            }
            binding.complaintStatusChip.text = complaint.status
            binding.complaintPriorityChip.text = complaint.priority
            binding.complaintCategoryChip.text = complaint.category
            binding.complaintDate.text = complaint.createdAt?.toDate()?.let { android.text.format.DateFormat.getDateFormat(itemView.context).format(it) }
            binding.complaintAssignedTo.text = complaint.assignedTo ?: "Unassigned"

            binding.viewComplaintButton.setOnClickListener {
                val context = it.context
                val intent = Intent(context, com.example.smartcitizenconnect.admin.ComplaintDetailsActivity::class.java)
                intent.putExtra("complaint_id", complaint.id)
                context.startActivity(intent)
            }
        }
    }
}
