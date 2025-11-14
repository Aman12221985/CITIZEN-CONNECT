package com.example.smartcitizenconnect.ui.complaints

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.databinding.ActivityComplaintDetailsBinding
import com.example.smartcitizenconnect.utils.DateUtils
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

/**
 * Activity for displaying detailed complaint information
 */
class ComplaintDetailsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityComplaintDetailsBinding
    private val viewModel: ComplaintDetailsViewModel by viewModels {
        ComplaintDetailsViewModel.Factory(this)
    }
    
    private var complaintId: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        complaintId = intent.getStringExtra("complaint_id")
        
        setupToolbar()
        setupClickListeners()
        observeViewModel()
        
        complaintId?.let { id ->
            viewModel.loadComplaint(id)
        } ?: showError("Invalid complaint ID")
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupClickListeners() {
        binding.btnRetry.setOnClickListener {
            complaintId?.let { id ->
                viewModel.loadComplaint(id)
            }
        }
        
        binding.btnAddComment.setOnClickListener {
            showAddCommentDialog()
        }
    }
    
    private fun observeViewModel() {
        // Observe complaint data
        viewModel.complaint.observe(this, Observer { complaint ->
            complaint?.let {
                displayComplaint(it)
            }
        })
        
        // Observe comments
        viewModel.comments.observe(this, Observer { comments ->
            setupComments(comments)
        })
        
        // Observe loading state
        viewModel.isLoading.observe(this, Observer { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        })
        
        // Observe error state
        viewModel.error.observe(this, Observer { error ->
            if (error != null) {
                showError(error)
            } else {
                hideError()
            }
        })
    }
    
    private fun displayComplaint(complaint: Complaint) {
        // Set title
        binding.toolbar.title = complaint.title
        binding.tvTitle.text = complaint.title
        
        // Set description
        binding.tvDescription.text = complaint.description
        
        // Set category
        binding.tvCategory.text = complaint.category
        
    // Set created date
    binding.tvCreatedAt.text = DateUtils.getDetailedRelativeTimeString(complaint.createdAt?.toDate()?.time ?: 0L)
        
        // Set location
        binding.tvLocation.text = complaint.location?.address ?: "Location not available"
        
    // Set status chip
    setupStatusChip(complaint.status)

    // Set priority chip
    setupPriorityChip(complaint.priority)
        
        // Set image
        setupImage(complaint.photoUrl)
        
        // Setup status timeline
        setupStatusTimeline(complaint)
    }
    
    private fun setupStatusChip(status: String) {
        binding.statusChip.text = status.replaceFirstChar { 
            if (it.isLowerCase()) it.titlecase() else it.toString() 
        }
        
    val backgroundColor = when (status.lowercase(Locale.getDefault())) {
            "pending" -> R.color.status_pending
            "in progress" -> R.color.status_in_progress
            "resolved" -> R.color.status_resolved
            "rejected" -> R.color.status_rejected
            else -> R.color.secondary
        }
        
        binding.statusChip.setChipBackgroundColorResource(backgroundColor)
    }
    
    private fun setupPriorityChip(priority: String?) {
        binding.priorityChip.text = priority?.replaceFirstChar { 
            if (it.isLowerCase()) it.titlecase() else it.toString() 
        } ?: "Medium"
        
    val backgroundColor = when (priority?.lowercase(Locale.getDefault())) {
            "high" -> R.color.priority_high
            "medium" -> R.color.priority_medium
            "low" -> R.color.priority_low
            else -> R.color.priority_medium
        }
        
        binding.priorityChip.setChipBackgroundColorResource(backgroundColor)
    }
    
    private fun setupImage(photoUrl: String?) {
        if (!photoUrl.isNullOrEmpty()) {
            binding.cardImage.visibility = View.VISIBLE
            
            Glide.with(this)
                .load(photoUrl)
                .apply(
                    RequestOptions()
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_placeholder)
                        .transform(RoundedCorners(8))
                )
                .into(binding.ivComplaintImage)
        } else {
            binding.cardImage.visibility = View.GONE
        }
    }
    
    private fun setupStatusTimeline(complaint: Complaint) {
        // Create status timeline items
        val timelineItems = mutableListOf<StatusTimelineItem>()

        // Add created status
        timelineItems.add(
            StatusTimelineItem(
                status = "Created",
                description = "Complaint was submitted",
                timestamp = complaint.createdAt?.toDate()?.time ?: 0L,
                isCompleted = true
            )
        )

        // Add current status (if not pending)
        if (complaint.status.lowercase(Locale.getDefault()) != "pending") {
            timelineItems.add(
                StatusTimelineItem(
                    status = complaint.status,
                    description = when (complaint.status.lowercase(Locale.getDefault())) {
                        "in progress" -> "Complaint is being reviewed"
                        "resolved" -> "Complaint has been resolved"
                        "rejected" -> "Complaint was rejected"
                        else -> "Status updated"
                    },
                    timestamp = complaint.updatedAt?.toDate()?.time ?: complaint.createdAt?.toDate()?.time ?: 0L,
                    isCompleted = true
                )
            )
        }

        // Setup RecyclerView
        val timelineAdapter = StatusTimelineAdapter(timelineItems)
        binding.rvStatusTimeline.apply {
            layoutManager = LinearLayoutManager(this@ComplaintDetailsActivity)
            adapter = timelineAdapter
        }
    }
    
    private fun setupComments(comments: List<com.example.smartcitizenconnect.data.model.Comment>) {
        if (comments.isNotEmpty()) {
            binding.rvComments.visibility = View.VISIBLE
            val commentsAdapter = CommentsAdapter(comments)
            binding.rvComments.apply {
                layoutManager = LinearLayoutManager(this@ComplaintDetailsActivity)
                adapter = commentsAdapter
            }
        } else {
            // Hide comments section if no comments
            binding.rvComments.visibility = View.GONE
        }
    }
    
    private fun showError(message: String) {
        binding.llErrorState.visibility = View.VISIBLE
        binding.tvErrorMessage.text = message
    }
    
    private fun hideError() {
        binding.llErrorState.visibility = View.GONE
    }
    
    private fun showAddCommentDialog() {
        val input = EditText(this).apply {
            hint = "Enter your comment"
            setPadding(50, 30, 50, 30)
        }
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Add Comment")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val commentText = input.text.toString().trim()
                if (commentText.isNotEmpty()) {
                    complaintId?.let { id ->
                        viewModel.addComment(id, commentText)
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

