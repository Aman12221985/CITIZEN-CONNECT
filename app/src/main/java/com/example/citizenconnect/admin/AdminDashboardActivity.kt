package com.example.smartcitizenconnect.admin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.admin.adapter.ComplaintsAdapter
import com.example.smartcitizenconnect.admin.viewmodel.AdminViewModel
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.databinding.ActivityAdminDashboardBinding
import com.example.smartcitizenconnect.ui.auth.LoginActivity
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth

class AdminDashboardActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityAdminDashboardBinding
    private val viewModel: AdminViewModel by viewModels()
    private lateinit var complaintsAdapter: ComplaintsAdapter
    private lateinit var drawerToggle: ActionBarDrawerToggle
    private var currentTab = 0 // 0 = All, 1 = Assigned, 2 = Resolved

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        // Setup Navigation Drawer
        drawerToggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()

        binding.navigationView.setNavigationItemSelectedListener(this)

        setupRecyclerView()
        setupTabs()
        observeViewModel()
        setupFilters()
        setupSearch()

        viewModel.fetchComplaints()
        viewModel.fetchWards()
    }
    
    private fun setupTabs() {
        binding.tabs.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                updateHeaderText()
                filterComplaints()
            }

            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })
    }
    
    private fun updateHeaderText() {
        val headerText = when (currentTab) {
            0 -> "📝 All Complaints"
            1 -> "👤 Assigned Complaints"
            2 -> "✅ Resolved Complaints"
            else -> "📝 All Complaints"
        }
        binding.complaintsHeaderText.text = headerText
    }

    private fun setupRecyclerView() {
        complaintsAdapter = ComplaintsAdapter(emptyList())
        binding.complaintsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@AdminDashboardActivity)
            adapter = complaintsAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.complaints.observe(this) { complaints ->
            Log.d(TAG, "Received ${complaints.size} complaints in Activity")
            complaintsAdapter.updateComplaints(complaints)
            updateStats(complaints)
            filterComplaints()
            
            // Show/hide progress bar
            binding.progressBar.visibility = android.view.View.GONE
        }

        viewModel.wards.observe(this) {
            val wardNames = mutableListOf("All Wards")
            it?.let {
                wardNames.addAll(it.map { ward -> ward.name })
            }
            val wardAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, wardNames)
            binding.wardFilter.setAdapter(wardAdapter)
        }

        viewModel.error.observe(this) { errorMessage ->
            errorMessage?.let {
                Log.e(TAG, "Error: $it")
                Toast.makeText(this, "Error: $it", Toast.LENGTH_LONG).show()
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }

    companion object {
        private const val TAG = "AdminDashboardActivity"
    }

    private fun updateStats(complaints: List<Complaint>) {
        binding.totalComplaintsText.text = complaints.size.toString()
        binding.pendingComplaintsText.text = complaints.count { it.status.equals("Pending", ignoreCase = true) }.toString()
        binding.assignedComplaintsText.text = complaints.count { it.assignedTo != null }.toString()
        binding.inProgressComplaintsText.text = complaints.count { it.status.equals("In Progress", ignoreCase = true) }.toString()
        binding.resolvedComplaintsText.text = complaints.count { it.status.equals("Resolved", ignoreCase = true) }.toString()
    }

    private fun setupFilters() {
        val statuses = arrayOf("All Status", "Pending", "In Progress", "Resolved", "Rejected")
        val categories = arrayOf("All Categories", "Infrastructure", "Water Supply", "Electricity", "Roads", "Sanitation", "Environment", "Other")

        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statuses)
        binding.statusFilter.setAdapter(statusAdapter)

        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        binding.categoryFilter.setAdapter(categoryAdapter)

        binding.statusFilter.setOnItemClickListener { _, _, _, _ -> filterComplaints() }
        binding.categoryFilter.setOnItemClickListener { _, _, _, _ -> filterComplaints() }
        binding.wardFilter.setOnItemClickListener { _, _, _, _ -> filterComplaints() }
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener {
            filterComplaints()
        }
        
        // Setup refresh button
        binding.refreshButton.setOnClickListener {
            binding.progressBar.visibility = android.view.View.VISIBLE
            viewModel.fetchComplaints()
            Toast.makeText(this, "Refreshing complaints...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun filterComplaints() {
        val searchQuery = binding.searchEditText.text.toString().lowercase()
        val statusFilter = binding.statusFilter.text.toString()
        val categoryFilter = binding.categoryFilter.text.toString()
        val wardFilter = binding.wardFilter.text.toString()

        viewModel.complaints.value?.let { complaints ->
            var filteredList = complaints

            // Apply tab filter first
            when (currentTab) {
                1 -> {
                    // Assigned Complaints
                    filteredList = filteredList.filter { it.assignedTo != null }
                }
                2 -> {
                    // Resolved Complaints
                    filteredList = filteredList.filter { it.status.equals("Resolved", ignoreCase = true) }
                }
                // 0 = All, no additional filter needed
            }

            if (searchQuery.isNotEmpty()) {
                filteredList = filteredList.filter { it.title.lowercase().contains(searchQuery) || it.description.lowercase().contains(searchQuery) }
            }

            if (statusFilter.isNotEmpty() && statusFilter != "All Status") {
                filteredList = filteredList.filter { it.status.equals(statusFilter, ignoreCase = true) }
            }

            if (categoryFilter.isNotEmpty() && categoryFilter != "All Categories") {
                filteredList = filteredList.filter { it.category.equals(categoryFilter, ignoreCase = true) }
            }

            if (wardFilter.isNotEmpty() && wardFilter != "All Wards") {
                viewModel.wards.value?.let { wards ->
                    val selectedWard = wards.find { it.name == wardFilter }
                    selectedWard?.let {
                        filteredList = filteredList.filter { complaint -> complaint.wardId == it.id }
                    }
                }
            }

            complaintsAdapter.updateComplaints(filteredList)
            
            // Update count and show/hide empty state
            binding.complaintsCountText.text = "${filteredList.size} items"
            if (filteredList.isEmpty()) {
                binding.emptyState.visibility = android.view.View.VISIBLE
                binding.complaintsRecyclerView.visibility = android.view.View.GONE
            } else {
                binding.emptyState.visibility = android.view.View.GONE
                binding.complaintsRecyclerView.visibility = android.view.View.VISIBLE
            }
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_admin_dashboard -> {
                // Already on dashboard, just close drawer
            }
            R.id.nav_add_officer -> {
                val intent = Intent(this, com.example.smartcitizenconnect.officer.AddOfficerActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_back_to_citizen -> {
                // Go back to MainActivity (Citizen Portal)
                val intent = Intent(this, com.example.smartcitizenconnect.MainActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_admin_logout -> {
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            }
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}