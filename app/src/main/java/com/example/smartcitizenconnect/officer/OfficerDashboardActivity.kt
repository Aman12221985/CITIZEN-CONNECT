package com.example.smartcitizenconnect.officer

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.databinding.ActivityOfficerDashboardBinding
import com.example.smartcitizenconnect.MainActivity
import com.google.android.material.navigation.NavigationView
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth

class OfficerDashboardActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityOfficerDashboardBinding
    private val viewModel: OfficerViewModel by viewModels()
    private lateinit var complaintsAdapter: OfficerComplaintsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOfficerDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check if officer is logged in
        val prefs = getSharedPreferences("OfficerPrefs", MODE_PRIVATE)
        val isOfficerLoggedIn = prefs.getBoolean("isOfficerLoggedIn", false)
        val officerName = prefs.getString("officerName", "Officer")

        if (!isOfficerLoggedIn) {
            // Redirect to officer login if not logged in via officer portal
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser == null) {
                finish()
                return
            }
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Officer Dashboard"
        
        // Set up navigation drawer
        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        
        binding.navigationView.setNavigationItemSelectedListener(this)
        
        // Update navigation header
        val headerView = binding.navigationView.getHeaderView(0)
        val officerId = prefs.getString("officerId", "")
        headerView.findViewById<TextView>(R.id.nav_officer_name).text = officerName
        headerView.findViewById<TextView>(R.id.nav_officer_id).text = "ID: $officerId"
        
        // Set context and officer ID in ViewModel
        viewModel.setContext(this)
        viewModel.setOfficerId(officerId ?: "")

        setupRecyclerView()
        setupTabs()
        setupRefreshButton()
        observeViewModel()

        // Load assigned complaints by default
        viewModel.fetchAssignedComplaints()
    }
    
    private fun setupRefreshButton() {
        binding.refreshButton.setOnClickListener {
            when (binding.tabLayout.selectedTabPosition) {
                0 -> viewModel.fetchAssignedComplaints()
                1 -> viewModel.fetchAllComplaints()
            }
            Toast.makeText(this, "Refreshing complaints...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupRecyclerView() {
        complaintsAdapter = OfficerComplaintsAdapter { complaint ->
            // Navigate to complaint details
            val intent = Intent(this, OfficerComplaintDetailsActivity::class.java)
            intent.putExtra("complaintId", complaint.id)
            startActivity(intent)
        }

        binding.complaintsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@OfficerDashboardActivity)
            adapter = complaintsAdapter
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> viewModel.fetchAssignedComplaints()
                    1 -> viewModel.fetchAllComplaints()
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun observeViewModel() {
        viewModel.complaints.observe(this) { complaints ->
            complaintsAdapter.updateComplaints(complaints)
            updateStats(complaints)

            // Show/hide empty state
            if (complaints.isEmpty()) {
                binding.emptyStateText.visibility = View.VISIBLE
                binding.complaintsRecyclerView.visibility = View.GONE
            } else {
                binding.emptyStateText.visibility = View.GONE
                binding.complaintsRecyclerView.visibility = View.VISIBLE
            }
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                // Only show error if it's not a permission issue (which we can't fix at officer level)
                if (!it.contains("PERMISSION_DENIED", ignoreCase = true)) {
                    Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateStats(complaints: List<com.example.smartcitizenconnect.data.model.Complaint>) {
        val total = complaints.size
        val pending = complaints.count { it.status.equals("Pending", ignoreCase = true) }
        val inProgress = complaints.count { it.status.equals("In Progress", ignoreCase = true) }
        val resolved = complaints.count { it.status.equals("Resolved", ignoreCase = true) }

        binding.totalComplaintsText.text = total.toString()
        binding.pendingComplaintsText.text = pending.toString()
        binding.inProgressComplaintsText.text = inProgress.toString()
        binding.resolvedComplaintsText.text = resolved.toString()
    }
    
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_officer_home -> {
                // Already on dashboard
            }
            R.id.nav_assigned_complaints -> {
                binding.tabLayout.getTabAt(0)?.select()
            }
            R.id.nav_all_complaints -> {
                binding.tabLayout.getTabAt(1)?.select()
            }
            R.id.nav_back_to_citizen -> {
                // Go back to citizen portal without logging out
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            }
            R.id.nav_officer_logout -> {
                logout()
            }
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }
    
    private fun logout() {
        // Clear officer session
        val prefs = getSharedPreferences("OfficerPrefs", MODE_PRIVATE)
        prefs.edit().clear().apply()
        
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when returning to activity
        when (binding.tabLayout.selectedTabPosition) {
            0 -> viewModel.fetchAssignedComplaints()
            1 -> viewModel.fetchAllComplaints()
        }
    }
}
