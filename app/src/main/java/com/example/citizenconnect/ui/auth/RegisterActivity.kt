package com.example.smartcitizenconnect.ui.auth

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.smartcitizenconnect.MainActivity
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.databinding.ActivityRegisterBinding
import com.example.smartcitizenconnect.utils.ImagePickerUtils
import kotlinx.coroutines.launch

/**
 * Register Activity for user registration
 */
class RegisterActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRegisterBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var selectedImageUri: Uri? = null
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            selectedImageUri = data?.data
            updateProfileImageUI()
        }
    }
    
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openImagePicker()
        } else {
            Toast.makeText(this, "Permission denied. Cannot select image.", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        observeAuthState()
    }
    
    private fun setupUI() {
        // Profile image click
        binding.ivProfileImage.setOnClickListener {
            checkPermissionAndOpenImagePicker()
        }
        
        // Register button click
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            
            if (validateInput(name, email, password, confirmPassword)) {
                authViewModel.registerUser(name, email, password, selectedImageUri)
            }
        }
        
        // Login button click
        binding.btnLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
    
    private fun checkPermissionAndOpenImagePicker() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                openImagePicker()
            }
            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) -> {
                Toast.makeText(this, "Permission needed to select profile image", Toast.LENGTH_SHORT).show()
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }
    
    private fun openImagePicker() {
        val intent = ImagePickerUtils.createImagePickerIntent()
        imagePickerLauncher.launch(intent)
    }
    
    private fun updateProfileImageUI() {
        selectedImageUri?.let { uri ->
            binding.ivProfileImage.setImageURI(uri)
            binding.tvSelectImage.text = "Change Profile Image"
        }
    }
    
    private fun validateInput(name: String, email: String, password: String, confirmPassword: String): Boolean {
        if (name.isEmpty()) {
            binding.etName.error = "Name is required"
            return false
        }
        
        if (email.isEmpty()) {
            binding.etEmail.error = "Email is required"
            return false
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Please enter a valid email"
            return false
        }
        
        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            return false
        }
        
        if (password.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            return false
        }
        
        if (confirmPassword.isEmpty()) {
            binding.etConfirmPassword.error = "Please confirm your password"
            return false
        }
        
        if (password != confirmPassword) {
            binding.etConfirmPassword.error = "Passwords do not match"
            return false
        }
        
        return true
    }
    
    private fun observeAuthState() {
        lifecycleScope.launch {
            authViewModel.authState.collect { state ->
                when (state) {
                    is AuthState.Loading -> {
                        binding.btnRegister.isEnabled = false
                        binding.progressBar.visibility = android.view.View.VISIBLE
                    }
                    is AuthState.Success -> {
                        binding.btnRegister.isEnabled = true
                        binding.progressBar.visibility = android.view.View.GONE
                        
                        Toast.makeText(this@RegisterActivity, "Registration successful!", Toast.LENGTH_SHORT).show()
                        
                        // Navigate to MainActivity
                        val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                    is AuthState.Error -> {
                        binding.btnRegister.isEnabled = true
                        binding.progressBar.visibility = android.view.View.GONE
                        Toast.makeText(this@RegisterActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                    is AuthState.Idle -> {
                        binding.btnRegister.isEnabled = true
                        binding.progressBar.visibility = android.view.View.GONE
                    }
                }
            }
        }
    }
    
    /**
     * Upload image with progress tracking
     */
    private fun uploadImageWithProgress(imageUri: Uri) {
        lifecycleScope.launch {
            try {
                val progressCallback = object : com.example.smartcitizenconnect.data.model.UploadProgressCallback {
                    override fun onProgress(progress: com.example.smartcitizenconnect.data.model.UploadProgress) {
                        runOnUiThread {
                            // Update progress bar or show progress text
                            binding.progressBar.progress = progress.percentage.toInt()
                        }
                    }
                    
                    override fun onSuccess(result: com.example.smartcitizenconnect.data.model.CloudinaryUploadResult) {
                        runOnUiThread {
                            Toast.makeText(this@RegisterActivity, "Image uploaded successfully!", Toast.LENGTH_SHORT).show()
                        }
                    }
                    
                    override fun onError(error: String, errorCode: Int?) {
                        runOnUiThread {
                            Toast.makeText(this@RegisterActivity, "Image upload failed: $error", Toast.LENGTH_LONG).show()
                        }
                    }
                }
                
                val imageUrl = com.example.smartcitizenconnect.utils.AuthUtils.uploadImageToCloudinary(
                    context = this@RegisterActivity,
                    imageUri = imageUri,
                    progressCallback = progressCallback
                )
                
                // Store the image URL for later use in registration
                selectedImageUri = imageUri
                
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@RegisterActivity, "Image upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
