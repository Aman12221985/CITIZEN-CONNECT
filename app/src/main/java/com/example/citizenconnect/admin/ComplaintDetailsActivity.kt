package com.example.smartcitizenconnect.admin

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.admin.viewmodel.ComplaintDetailsViewModel
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.data.model.User as Officer
import com.example.smartcitizenconnect.databinding.ActivityComplaintDetailsAdminBinding

class ComplaintDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintDetailsAdminBinding
    private val viewModel: ComplaintDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintDetailsAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val complaintId = intent.getStringExtra("complaint_id")

        setupSpinners()
        observeViewModel()

        complaintId?.let {
            viewModel.fetchComplaint(it)
        }
        viewModel.fetchOfficers()

        binding.updateButton.setOnClickListener {
            val complaintId = intent.getStringExtra("complaint_id")
            val status = binding.statusSpinner.text.toString()
            val priority = binding.prioritySpinner.text.toString()
            val assignedTo = binding.assignOfficerSpinner.text.toString()

            // Validate inputs
            if (status.isEmpty()) {
                Toast.makeText(this, "Please select a status", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (priority.isEmpty()) {
                Toast.makeText(this, "Please select a priority", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updates = mutableMapOf<String, Any>()
            updates["status"] = status
            updates["priority"] = priority
            updates["updatedAt"] = com.google.firebase.firestore.FieldValue.serverTimestamp()

            // Only add assignedTo if an officer is selected
            if (assignedTo.isNotEmpty() && assignedTo != "Unassigned") {
                viewModel.officers.value?.let { officers ->
                    // Parse the selected officer from "Name - ID (Category)" format
                    // Extract ID from the middle part
                    val officerIdMatch = assignedTo.substringAfter(" - ").substringBefore(" (")
                    val selectedOfficer = officers.find { it.id == officerIdMatch }
                    selectedOfficer?.let {
                        updates["assignedTo"] = it.id
                        Log.d(TAG, "Assigning to officer: ${it.name} (ID: ${it.id})")
                    }
                }
            }

            if (complaintId != null) {
                Log.d(TAG, "Updating complaint $complaintId with updates: $updates")
                viewModel.updateComplaint(complaintId, updates)
            } else {
                Toast.makeText(this, "Error: Complaint ID is missing", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.complaint.observe(this) { complaint ->
            complaint?.let {
                Log.d(TAG, "Displaying complaint: ${it.title}")
                binding.complaintTitle.text = it.title
                binding.complaintDescription.text = it.description
                
                // Handle image visibility
                if (!it.photoUrl.isNullOrEmpty()) {
                    binding.imageCard.visibility = android.view.View.VISIBLE
                    Glide.with(this)
                        .load(it.photoUrl)
                        .centerCrop()
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_error)
                        .into(binding.complaintImage)
                } else {
                    binding.imageCard.visibility = android.view.View.GONE
                }
                
                binding.statusSpinner.setText(it.status, false)
                binding.prioritySpinner.setText(it.priority, false)

                // Display assigned officer with name, ID and category
                viewModel.officers.value?.let { officers ->
                    val assignedOfficer = officers.find { officer -> officer.id == it.assignedTo }
                    assignedOfficer?.let { officer ->
                        val displayText = "${officer.name} - ${officer.id} (${officer.category ?: "General"})"
                        binding.assignOfficerSpinner.setText(displayText, false)
                    }
                }
            }
        }

        viewModel.officers.observe(this) { officers ->
            Log.d(TAG, "Received ${officers.size} officers")
            // Show officer name with ID and category
            val officerDisplayList = officers.map { 
                "${it.name} - ${it.id} (${it.category ?: "General"})"
            }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, officerDisplayList)
            binding.assignOfficerSpinner.setAdapter(adapter)
        }

        viewModel.error.observe(this) { errorMessage ->
            errorMessage?.let {
                Log.e(TAG, "Error: $it")
                Toast.makeText(this, "Error: $it", Toast.LENGTH_LONG).show()
            }
        }

        viewModel.updateSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Complaint updated successfully!", Toast.LENGTH_SHORT).show()
                // Refresh the complaint data
                intent.getStringExtra("complaint_id")?.let { id ->
                    viewModel.fetchComplaint(id)
                }
            }
        }
    }

    companion object {
        private const val TAG = "ComplaintDetailsActivity"
    }

    private fun setupSpinners() {
        val statuses = arrayOf("Pending", "In Progress", "Resolved", "Rejected")
        val priorities = arrayOf("Low", "Medium", "High", "Urgent")

        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statuses)
        binding.statusSpinner.setAdapter(statusAdapter)

        val priorityAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        binding.prioritySpinner.setAdapter(priorityAdapter)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
