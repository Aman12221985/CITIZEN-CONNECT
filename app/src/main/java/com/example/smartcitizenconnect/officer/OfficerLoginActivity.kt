package com.example.smartcitizenconnect.officer

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartcitizenconnect.databinding.ActivityOfficerLoginBinding
import com.google.firebase.firestore.FirebaseFirestore

class OfficerLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOfficerLoginBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if officer is already logged in
        val prefs = getSharedPreferences("OfficerPrefs", MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("isOfficerLoggedIn", false)
        
        if (isLoggedIn) {
            // Already logged in, go directly to dashboard
            val intent = Intent(this, OfficerDashboardActivity::class.java)
            startActivity(intent)
            finish()
            return
        }
        
        binding = ActivityOfficerLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Officer Portal Login"

        setupUI()
    }

    private fun setupUI() {
        binding.btnOfficerLogin.setOnClickListener {
            loginOfficer()
        }

        binding.btnBackToCitizen.setOnClickListener {
            finish()
        }
    }

    private fun loginOfficer() {
        val officerId = binding.officerIdInput.text.toString().trim()
        val password = binding.officerPasswordInput.text.toString().trim()

        // Validation
        if (officerId.isEmpty()) {
            binding.officerIdInputLayout.error = "Officer ID is required"
            return
        }
        if (password.isEmpty()) {
            binding.officerPasswordInputLayout.error = "Password is required"
            return
        }

        binding.btnOfficerLogin.isEnabled = false
        binding.progressBar.visibility = android.view.View.VISIBLE

        // Check officer credentials in Firestore
        db.collection("officers")
            .document(officerId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val storedPassword = document.getString("password")
                    val isActive = document.getBoolean("isActive") ?: false

                    if (!isActive) {
                        Toast.makeText(this, "Your officer account is inactive. Contact admin.", Toast.LENGTH_LONG).show()
                        binding.btnOfficerLogin.isEnabled = true
                        binding.progressBar.visibility = android.view.View.GONE
                        return@addOnSuccessListener
                    }

                    if (storedPassword == password) {
                        // Successful login
                        Log.d(TAG, "Officer login successful: $officerId")
                        
                        // Store officer session
                        val prefs = getSharedPreferences("OfficerPrefs", MODE_PRIVATE)
                        prefs.edit().apply {
                            putString("officerId", officerId)
                            putString("officerName", document.getString("name"))
                            putString("officerEmail", document.getString("email"))
                            putBoolean("isOfficerLoggedIn", true)
                            apply()
                        }

                        Toast.makeText(this, "Login successful! Welcome ${document.getString("name")}", Toast.LENGTH_SHORT).show()
                        
                        // Navigate to Officer Dashboard
                        val intent = Intent(this, OfficerDashboardActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Invalid password", Toast.LENGTH_SHORT).show()
                        binding.btnOfficerLogin.isEnabled = true
                        binding.progressBar.visibility = android.view.View.GONE
                    }
                } else {
                    Toast.makeText(this, "Officer ID not found", Toast.LENGTH_SHORT).show()
                    binding.btnOfficerLogin.isEnabled = true
                    binding.progressBar.visibility = android.view.View.GONE
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error during login: ${e.message}", e)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                binding.btnOfficerLogin.isEnabled = true
                binding.progressBar.visibility = android.view.View.GONE
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "OfficerLoginActivity"
    }
}
