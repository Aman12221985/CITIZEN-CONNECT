package com.example.smartcitizenconnect

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.lifecycle.lifecycleScope
import com.example.smartcitizenconnect.databinding.ActivityMainBinding
import com.example.smartcitizenconnect.ui.auth.LoginActivity
import com.example.smartcitizenconnect.ui.complaints.MyComplaintsActivity
import com.example.smartcitizenconnect.ui.report.ReportActivity
import com.example.smartcitizenconnect.utils.AuthUtils
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {
    
    private lateinit var binding: ActivityMainBinding
    
    companion object {
        private const val TAG = "MainActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        checkAuthState()
    }
    
    private fun setupUI() {
        // Set up toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Citizen Connect"
        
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
        
        // Set up welcome message and navigation header
        val currentUser = AuthUtils.getCurrentFirebaseUser()
        if (currentUser != null) {
            lifecycleScope.launch {
                val userName = AuthUtils.getUserName(currentUser.uid)
                val userEmail = currentUser.email
                val userRole = AuthUtils.getUserRole(currentUser.uid)
                
                // Update main screen welcome
                binding.tvWelcome.text = "👋 Welcome, ${userName ?: "Citizen"}!"
                
                // Update navigation header
                val headerView = binding.navigationView.getHeaderView(0)
                headerView.findViewById<TextView>(R.id.nav_user_name).text = userName ?: "Citizen"
                headerView.findViewById<TextView>(R.id.nav_user_email).text = userEmail ?: "citizen@email.com"
                
                // Show/hide Admin Dashboard menu item based on role
                val adminMenuItem = binding.navigationView.menu.findItem(R.id.nav_admin_dashboard)
                adminMenuItem?.isVisible = userRole == "admin"
                
                // Show/hide Officer Portal based on officer email
                checkIfOfficer(userEmail)
            }
        }
        
        // Set up card click listeners
        binding.btnSubmitComplaint.setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }
        
        binding.btnMyComplaints.setOnClickListener {
            startActivity(Intent(this, MyComplaintsActivity::class.java))
        }
        
        binding.btnTrackStatus.setOnClickListener {
            startActivity(Intent(this, MyComplaintsActivity::class.java))
        }
        
        binding.btnHelp.setOnClickListener {
            startActivity(Intent(this, com.example.smartcitizenconnect.ui.chatbot.ChatbotActivity::class.java))
        }
    }
    
    private fun checkAuthState() {
        if (!AuthUtils.isUserSignedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        } else {
            lifecycleScope.launch {
                val user = AuthUtils.getCurrentFirebaseUser()
                if (user != null) {
                    val role = AuthUtils.getUserRole(user.uid)
                    when (role) {
                        "admin" -> {
                            startActivity(Intent(this@MainActivity, com.example.smartcitizenconnect.admin.AdminDashboardActivity::class.java))
                            finish()
                        }
                        "officer" -> {
                            startActivity(Intent(this@MainActivity, com.example.smartcitizenconnect.officer.OfficerDashboardActivity::class.java))
                            finish()
                        }
                        // "citizen" stays on main activity
                    }
                }
            }
        }
    }
    
    private fun logout() {
        AuthUtils.signOut()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
    }
    
    private fun checkIfOfficer(userEmail: String?) {
        if (userEmail == null) {
            Log.d(TAG, "checkIfOfficer: userEmail is null")
            return
        }
        
        Log.d(TAG, "checkIfOfficer: Checking for email: $userEmail")
        
        // Check if user's email exists in officers collection
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        val officerMenuItem = binding.navigationView.menu.findItem(R.id.nav_officer_portal)
        
        if (officerMenuItem == null) {
            Log.e(TAG, "checkIfOfficer: Officer menu item NOT FOUND!")
            return
        }
        
        db.collection("officers")
            .whereEqualTo("email", userEmail)
            .get()
            .addOnSuccessListener { documents ->
                Log.d(TAG, "checkIfOfficer: Found ${documents.size()} matching officers")
                if (!documents.isEmpty) {
                    // Log the first document to see its data
                    documents.documents.firstOrNull()?.let { doc ->
                        Log.d(TAG, "checkIfOfficer: Officer data: ${doc.data}")
                    }
                }
                runOnUiThread {
                    // Show portal if any officer with this email exists (active or not)
                    val isOfficer = !documents.isEmpty
                    officerMenuItem.isVisible = isOfficer
                    Log.d(TAG, "checkIfOfficer: Setting officer portal visible = $isOfficer")
                    
                    // Force menu refresh
                    binding.navigationView.invalidate()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "checkIfOfficer: Error checking officer status", e)
                runOnUiThread {
                    officerMenuItem.isVisible = false
                }
            }
    }
    
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> {
                // Already on home, just close drawer
            }
            R.id.nav_submit_complaint -> {
                startActivity(Intent(this, ReportActivity::class.java))
            }
            R.id.nav_my_complaints -> {
                startActivity(Intent(this, MyComplaintsActivity::class.java))
            }
            R.id.nav_track_status -> {
                startActivity(Intent(this, MyComplaintsActivity::class.java))
            }
            R.id.nav_officer_portal -> {
                startActivity(Intent(this, com.example.smartcitizenconnect.officer.OfficerLoginActivity::class.java))
            }
            R.id.nav_admin_dashboard -> {
                startActivity(Intent(this, com.example.smartcitizenconnect.admin.AdminDashboardActivity::class.java))
            }
            R.id.nav_logout -> {
                logout()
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