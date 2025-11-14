package com.example.smartcitizenconnect.ui.complaints

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.databinding.ActivityMyComplaintsBinding
import com.example.smartcitizenconnect.ui.report.ReportActivity
import com.google.android.material.chip.Chip

/**
 * Activity for displaying user's complaints
 */
class MyComplaintsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMyComplaintsBinding
    private val viewModel: MyComplaintsViewModel by viewModels {
        MyComplaintsViewModel.Factory(this)
    }
    
    private lateinit var complaintsAdapter: ComplaintsAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyComplaintsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        setupFilterChips()
        setupClickListeners()
        observeViewModel()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupRecyclerView() {
        complaintsAdapter = ComplaintsAdapter { complaint ->
            openComplaintDetails(complaint)
        }
        
        binding.rvComplaints.apply {
            layoutManager = LinearLayoutManager(this@MyComplaintsActivity)
            adapter = complaintsAdapter
        }
    }
    
    private fun setupFilterChips() {
        val filterChips = listOf(
            binding.chipAll,
            binding.chipPending,
            binding.chipInProgress,
            binding.chipResolved
        )
        
        filterChips.forEach { chip ->
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    // Uncheck other chips
                    filterChips.filter { it != chip }.forEach { it.isChecked = false }
                    
                    // Apply filter
                    val status = when (chip.id) {
                        R.id.chipAll -> "all"
                        R.id.chipPending -> "pending"
                        R.id.chipInProgress -> "in progress"
                        R.id.chipResolved -> "resolved"
                        else -> "all"
                    }
                    
                    viewModel.filterComplaints(status)
                }
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.fabAddComplaint.setOnClickListener {
            openReportActivity()
        }
        
        binding.btnSubmitComplaint.setOnClickListener {
            openReportActivity()
        }
        
        binding.btnRetry.setOnClickListener {
            viewModel.refreshComplaints()
        }
    }
    
    private fun observeViewModel() {
        // Observe filtered complaints
        viewModel.filteredComplaints.observe(this, Observer { complaints ->
            complaintsAdapter.submitList(complaints)
        })
        
        // Observe loading state
        viewModel.isLoading.observe(this, Observer { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        })
        
        // Observe error state
        viewModel.error.observe(this, Observer { error ->
            if (error != null) {
                showErrorState(error)
            } else {
                hideErrorState()
            }
        })
        
        // Observe empty state
        viewModel.isEmpty.observe(this, Observer { isEmpty ->
            if (isEmpty && viewModel.error.value == null) {
                showEmptyState()
            } else {
                hideEmptyState()
            }
        })
    }
    
    private fun openComplaintDetails(complaint: Complaint) {
        val intent = Intent(this, ComplaintDetailsActivity::class.java)
        intent.putExtra("complaint_id", complaint.id)
        startActivity(intent)
    }
    
    private fun openReportActivity() {
        val intent = Intent(this, ReportActivity::class.java)
        startActivity(intent)
    }
    
    private fun showEmptyState() {
        binding.llEmptyState.visibility = View.VISIBLE
        binding.rvComplaints.visibility = View.GONE
        binding.llErrorState.visibility = View.GONE
    }
    
    private fun hideEmptyState() {
        binding.llEmptyState.visibility = View.GONE
    }
    
    private fun showErrorState(error: String) {
        binding.llErrorState.visibility = View.VISIBLE
        binding.tvErrorMessage.text = error
        binding.rvComplaints.visibility = View.GONE
        binding.llEmptyState.visibility = View.GONE
    }
    
    private fun hideErrorState() {
        binding.llErrorState.visibility = View.GONE
        binding.rvComplaints.visibility = View.VISIBLE
    }
    
    override fun onResume() {
        super.onResume()
        Log.d("MyComplaintsActivity", "onResume called")
        // Refresh complaints when returning to this activity
        viewModel.refreshComplaints()
    }
}
