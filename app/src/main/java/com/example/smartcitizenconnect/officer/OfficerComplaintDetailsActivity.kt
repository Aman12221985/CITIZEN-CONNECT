package com.example.smartcitizenconnect.officer

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.databinding.ActivityOfficerComplaintDetailsBinding
import com.example.smartcitizenconnect.databinding.DialogAddCommentBinding
import com.example.smartcitizenconnect.data.model.Complaint
import com.google.firebase.firestore.FirebaseFirestore

class OfficerComplaintDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOfficerComplaintDetailsBinding
    private val viewModel: OfficerViewModel by viewModels()
    private val db = FirebaseFirestore.getInstance()
    private var complaintId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOfficerComplaintDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Complaint Details"
        
        // Set context in ViewModel
        viewModel.setContext(this)

        complaintId = intent.getStringExtra("complaintId")
        if (complaintId == null) {
            Toast.makeText(this, "Error: Invalid complaint", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadComplaintDetails()
        setupButtons()
    }

    private fun loadComplaintDetails() {
        complaintId?.let { id ->
            db.collection("complaints")
                .document(id)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error loading complaint: ${error.message}", error)
                        Toast.makeText(this, "Error loading complaint", Toast.LENGTH_SHORT).show()
                        return@addSnapshotListener
                    }

                    snapshot?.let { doc ->
                        val complaint = doc.toObject(Complaint::class.java)?.copy(id = doc.id)
                        complaint?.let { displayComplaint(it) }
                    }
                }
        }
    }

    private fun displayComplaint(complaint: Complaint) {
        binding.apply {
            complaintTitle.text = complaint.title
            complaintDescription.text = complaint.description
            complaintCategory.text = complaint.category
            complaintStatus.text = complaint.status
            complaintPriority.text = complaint.priority
            complaintLocation.text = complaint.location.address
            complaintDate.text = complaint.createdAt?.toDate()?.toString() ?: "N/A"

            // Load image if available
            if (complaint.photoUrl.isNotEmpty()) {
                complaintImage.visibility = View.VISIBLE
                Glide.with(this@OfficerComplaintDetailsActivity)
                    .load(complaint.photoUrl)
                    .error(R.drawable.ic_image_error)
                    .into(complaintImage)
            } else {
                complaintImage.visibility = View.GONE
            }

            // Status chip color
            when (complaint.status.lowercase()) {
                "pending" -> complaintStatus.setTextColor(getColor(android.R.color.holo_orange_light))
                "in progress" -> complaintStatus.setTextColor(getColor(android.R.color.holo_blue_light))
                "resolved" -> complaintStatus.setTextColor(getColor(android.R.color.holo_green_light))
                "rejected" -> complaintStatus.setTextColor(getColor(android.R.color.holo_red_light))
            }

            // Priority chip color
            when (complaint.priority.lowercase()) {
                "low" -> complaintPriority.setTextColor(getColor(android.R.color.holo_green_light))
                "medium" -> complaintPriority.setTextColor(getColor(android.R.color.holo_orange_light))
                "high", "urgent" -> complaintPriority.setTextColor(getColor(android.R.color.holo_red_light))
            }
        }

        loadComments()
    }

    private fun loadComments() {
        complaintId?.let { id ->
            db.collection("complaints")
                .document(id)
                .collection("comments")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error loading comments: ${error.message}", error)
                        return@addSnapshotListener
                    }

                    snapshot?.let { docs ->
                        val commentsText = StringBuilder()
                        docs.documents.forEach { doc ->
                            val userName = doc.getString("userName") ?: "Unknown"
                            val comment = doc.getString("text") ?: ""
                            val isOfficial = doc.getBoolean("isOfficial") ?: false
                            val prefix = if (isOfficial) "👮 Officer" else "👤 Citizen"
                            commentsText.append("$prefix $userName:\n$comment\n\n")
                        }

                        if (commentsText.isEmpty()) {
                            binding.commentsText.text = "No comments yet"
                        } else {
                            binding.commentsText.text = commentsText.toString()
                        }
                    }
                }
        }
    }

    private fun setupButtons() {
        binding.btnUpdateStatus.setOnClickListener {
            showUpdateStatusDialog()
        }

        binding.btnAddComment.setOnClickListener {
            showAddCommentDialog()
        }
    }

    private fun showUpdateStatusDialog() {
        val statuses = arrayOf("Pending", "In Progress", "Resolved", "Rejected")
        
        AlertDialog.Builder(this)
            .setTitle("Update Status")
            .setItems(statuses) { _, which ->
                val newStatus = statuses[which]
                updateComplaintStatus(newStatus)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateComplaintStatus(newStatus: String) {
        complaintId?.let { id ->
            viewModel.updateComplaintStatus(id, newStatus)
            Toast.makeText(this, "Status updated to $newStatus", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAddCommentDialog() {
        val dialogBinding = DialogAddCommentBinding.inflate(layoutInflater)
        
        AlertDialog.Builder(this)
            .setTitle("Add Comment")
            .setView(dialogBinding.root)
            .setPositiveButton("Add") { _, _ ->
                val comment = dialogBinding.commentInput.text.toString().trim()
                if (comment.isNotEmpty()) {
                    complaintId?.let { id ->
                        viewModel.addComment(id, comment)
                        Toast.makeText(this, "Comment added", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "OfficerComplaintDetails"
    }
}
