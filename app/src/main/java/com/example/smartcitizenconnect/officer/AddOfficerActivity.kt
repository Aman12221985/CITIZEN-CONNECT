package com.example.smartcitizenconnect.officer

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartcitizenconnect.databinding.ActivityAddOfficerBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class AddOfficerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddOfficerBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddOfficerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Add New Officer"

        setupUI()
    }

    private fun setupUI() {
        // Setup category dropdown
        val categories = arrayOf(
            "Water Supply",
            "Electricity",
            "Roads",
            "Sanitation",
            "Infrastructure",
            "Environment",
            "Other"
        )
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.officerCategoryInput.setAdapter(categoryAdapter)

        // Generate unique officer ID
        binding.btnGenerateId.setOnClickListener {
            val uniqueId = generateUniqueOfficerId()
            binding.officerIdInput.setText(uniqueId)
        }

        // Create officer
        binding.btnCreateOfficer.setOnClickListener {
            createOfficer()
        }
    }

    private fun generateUniqueOfficerId(): String {
        // Generate 8-digit random number (10000000 to 99999999)
        val random8Digit = (10000000..99999999).random()
        return random8Digit.toString()
    }

    private fun createOfficer() {
        val officerId = binding.officerIdInput.text.toString().trim()
        val name = binding.officerNameInput.text.toString().trim()
        val email = binding.officerEmailInput.text.toString().trim()
        val phone = binding.officerPhoneInput.text.toString().trim()
        val category = binding.officerCategoryInput.text.toString().trim()
        val password = binding.officerPasswordInput.text.toString().trim()
        val wardName = binding.officerWardInput.text.toString().trim()

        // Validation
        if (officerId.isEmpty()) {
            binding.officerIdInputLayout.error = "Officer ID is required"
            return
        }
        if (name.isEmpty()) {
            binding.officerNameInputLayout.error = "Name is required"
            return
        }
        if (email.isEmpty()) {
            binding.officerEmailInputLayout.error = "Email is required"
            return
        }
        if (category.isEmpty()) {
            binding.officerCategoryInputLayout.error = "Category is required"
            return
        }
        if (password.isEmpty() || password.length < 6) {
            binding.officerPasswordInputLayout.error = "Password must be at least 6 characters"
            return
        }

        binding.btnCreateOfficer.isEnabled = false
        binding.progressBar.visibility = android.view.View.VISIBLE

        // Check if officer ID already exists
        db.collection("officers")
            .document(officerId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    Toast.makeText(this, "Officer ID already exists. Generate a new one.", Toast.LENGTH_LONG).show()
                    binding.btnCreateOfficer.isEnabled = true
                    binding.progressBar.visibility = android.view.View.GONE
                } else {
                    // Create officer document in Firestore
                    val officerData = hashMapOf(
                        "officerId" to officerId,
                        "name" to name,
                        "email" to email,
                        "phone" to phone,
                        "category" to category,
                        "password" to password, // In production, hash this!
                        "wardName" to wardName,
                        "role" to "officer",
                        "isActive" to true,
                        "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                        "createdBy" to auth.currentUser?.uid
                    )

                    db.collection("officers")
                        .document(officerId)
                        .set(officerData)
                        .addOnSuccessListener {
                            Log.d(TAG, "Officer created successfully: $officerId")
                            Toast.makeText(
                                this,
                                "Officer created successfully!\nOfficer ID: $officerId\nShare this ID and password with the officer.",
                                Toast.LENGTH_LONG
                            ).show()
                            clearForm()
                            binding.btnCreateOfficer.isEnabled = true
                            binding.progressBar.visibility = android.view.View.GONE
                        }
                        .addOnFailureListener { e ->
                            Log.e(TAG, "Error creating officer: ${e.message}", e)
                            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            binding.btnCreateOfficer.isEnabled = true
                            binding.progressBar.visibility = android.view.View.GONE
                        }
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error checking officer ID: ${e.message}", e)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                binding.btnCreateOfficer.isEnabled = true
                binding.progressBar.visibility = android.view.View.GONE
            }
    }

    private fun clearForm() {
        binding.officerIdInput.text?.clear()
        binding.officerNameInput.text?.clear()
        binding.officerEmailInput.text?.clear()
        binding.officerPhoneInput.text?.clear()
        binding.officerCategoryInput.text?.clear()
        binding.officerPasswordInput.text?.clear()
        binding.officerWardInput.text?.clear()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "AddOfficerActivity"
    }
}
