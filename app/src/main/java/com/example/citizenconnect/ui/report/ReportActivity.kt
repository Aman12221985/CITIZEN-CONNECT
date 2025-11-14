package com.example.smartcitizenconnect.ui.report

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.smartcitizenconnect.ui.report.ReportViewModelFactory
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.data.model.Location
import com.example.smartcitizenconnect.data.model.Priority
import com.example.smartcitizenconnect.databinding.ActivityReportBinding
import com.example.smartcitizenconnect.utils.ImagePickerUtils
import com.example.smartcitizenconnect.utils.SimpleLocationHelper
import com.example.smartcitizenconnect.utils.GeminiAIHelper
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

/**
 * ReportActivity for submitting complaints with AI-powered categorization
 */
class ReportActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityReportBinding
    private val reportViewModel: ReportViewModel by viewModels {
        ReportViewModelFactory(this@ReportActivity)
    }
    
    private var selectedImageUri: Uri? = null
    private var cameraImageUri: Uri? = null // Store camera image URI
    private var selectedLocation: Location? = null
    private lateinit var locationHelper: SimpleLocationHelper
    private val aiHelper = GeminiAIHelper()
    private var descriptionAnalysisJob: Job? = null
    
    // Categories for the spinner
    private val categories = listOf(
        "Infrastructure",
        "Water Supply",
        "Electricity",
        "Roads",
        "Sanitation",
        "Traffic",
        "Street Lights",
        "Parks",
        "Noise Pollution",
        "Waste Management",
        "Drainage",
        "Public Transport",
        "Healthcare",
        "Education",
        "Other"
    )
    
    // Priority levels
    private val priorities = listOf(
        "Low",
        "Medium",
        "High",
        "Critical"
    )
    
    // Image picker launcher with camera support
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // Check if image was captured from camera or selected from gallery
            val data: Intent? = result.data
            selectedImageUri = if (data?.data != null) {
                // Image from gallery
                data.data
            } else {
                // Image from camera
                cameraImageUri
            }
            
            if (selectedImageUri != null) {
                updatePhotoUI()
                android.util.Log.d("ReportActivity", "Image selected: $selectedImageUri")
            } else {
                showError("Failed to select image")
                android.util.Log.e("ReportActivity", "Image URI is null")
            }
        } else {
            android.util.Log.d("ReportActivity", "Image picker cancelled or failed")
        }
    }
    
    // Permission launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationPermissionGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val cameraPermissionGranted = permissions[Manifest.permission.CAMERA] ?: false
        
        when {
            locationPermissionGranted -> {
                getCurrentLocation()
            }
            cameraPermissionGranted -> {
                openImagePicker()
            }
            else -> {
                if (!locationPermissionGranted) {
                    showError("Location permission is required to use current location")
                }
                if (!cameraPermissionGranted) {
                    showError("Camera permission is required to capture photos")
                }
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        locationHelper = SimpleLocationHelper(this)
        
        setupUI()
        observeViewModel()
        setupSpinners()
        setupAITextWatcher()
    }
    
    private fun setupUI() {
        // Set up toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Submit Complaint"
        
        // Add photo button click
        binding.btnAddPhoto.setOnClickListener {
            openImagePicker()
        }
        
        // Remove photo button click
        binding.btnRemovePhoto.setOnClickListener {
            removePhoto()
        }
        
        // Use current location button click
        binding.btnUseCurrentLocation.setOnClickListener {
            checkLocationPermissionAndGetLocation()
        }
        
        // Submit button click
        binding.btnSubmit.setOnClickListener {
            submitComplaint()
        }
    }
    
    /**
     * Setup AI-powered text watcher for description field
     * Analyzes text and suggests category/priority in real-time
     * Also auto-generates complaint title
     */
    private fun setupAITextWatcher() {
        binding.etDescription.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            
            override fun afterTextChanged(s: android.text.Editable?) {
                val description = s?.toString()?.trim() ?: ""
                
                // Cancel previous analysis job if still running
                descriptionAnalysisJob?.cancel()
                
                // Only analyze if description is meaningful (>= 10 characters)
                if (description.length >= 10) {
                    descriptionAnalysisJob = lifecycleScope.launch {
                        // Add small delay to avoid analyzing on every keystroke
                        delay(1000)
                        
                        try {
                            // Show analyzing indicator
                            binding.tilDescription.helperText = "🤖 AI analyzing..."
                            
                            // Get AI suggestions
                            val analysis = aiHelper.analyzeComplaint(description)
                            
                            // ALWAYS update category (removed the blank check)
                            binding.actvCategory.setText(analysis.suggestedCategory, false)
                            
                            // ALWAYS update priority (removed the blank check)
                            binding.actvPriority.setText(analysis.suggestedPriority, false)
                            
                            // ALWAYS auto-generate and update title based on description
                            val autoTitle = generateTitle(description)
                            binding.etTitle.setText(autoTitle)
                            
                            // Show success message
                            binding.tilDescription.helperText = 
                                "✨ AI: ${analysis.suggestedCategory} | ${analysis.suggestedPriority} priority"
                            
                        } catch (e: Exception) {
                            binding.tilDescription.helperText = ""
                            e.printStackTrace()
                        }
                    }
                } else {
                    binding.tilDescription.helperText = ""
                }
            }
        })
    }
    
    /**
     * Generate a concise title from the description
     */
    private fun generateTitle(description: String): String {
        // Take first sentence or first 50 characters
        val firstSentence = description.split(".").firstOrNull()?.trim() ?: description
        return if (firstSentence.length > 50) {
            firstSentence.substring(0, 47) + "..."
        } else {
            firstSentence
        }
    }
    
    private fun setupSpinners() {
        // Category spinner
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.actvCategory.setAdapter(categoryAdapter)
        
        // Priority spinner
        val priorityAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, priorities)
        binding.actvPriority.setAdapter(priorityAdapter)
        
        // Set default priority
        binding.actvPriority.setText(Priority.MEDIUM.value, false)
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            reportViewModel.uiState.collect { state ->
                when (state) {
                    is ReportUiState.Loading -> {
                        showLoading(true)
                        binding.btnSubmit.isEnabled = false
                    }
                    is ReportUiState.Success -> {
                        showLoading(false)
                        binding.btnSubmit.isEnabled = true
                        showSuccess(state.message)
                        
                        // Clear form
                        clearForm()
                    }
                    is ReportUiState.Error -> {
                        showLoading(false)
                        binding.btnSubmit.isEnabled = true
                        showError(state.message)
                    }
                    is ReportUiState.Idle -> {
                        showLoading(false)
                        binding.btnSubmit.isEnabled = true
                        hideMessages()
                    }
                }
            }
        }
        
        // Observe upload progress
        lifecycleScope.launch {
            reportViewModel.uploadProgress.collect { progress ->
                if (progress != null) {
                    updateUploadProgress(progress)
                }
            }
        }
    }
    
    private fun checkLocationPermissionAndGetLocation() {
        when {
            locationHelper.hasLocationPermission() -> {
                if (locationHelper.isLocationEnabled()) {
                    getCurrentLocation()
                } else {
                    showError("Location services are disabled. Please enable location services.")
                }
            }
            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) -> {
                showError("Location permission is required to use current location")
                permissionLauncher.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ))
            }
            else -> {
                permissionLauncher.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ))
            }
        }
    }
    
    private fun getCurrentLocation() {
        lifecycleScope.launch {
            try {
                showLoading(true)
                binding.tvErrorMessage.text = "Getting your location..."
                binding.tvErrorMessage.visibility = android.view.View.VISIBLE
                
                val location = locationHelper.getDetailedCurrentLocation()
                
                if (location != null) {
                    selectedLocation = location
                    updateLocationUI(location.address)
                    binding.tvErrorMessage.visibility = android.view.View.GONE
                } else {
                    showError("Unable to get current location. Please try again.")
                }
            } catch (e: SecurityException) {
                showError("Location permission not granted")
            } catch (e: Exception) {
                showError("Failed to get location: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }
    
    private fun openImagePicker() {
        // Check camera permission first
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            != PackageManager.PERMISSION_GRANTED) {
            // Request camera permission
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            return
        }
        
        // Create chooser with both camera and gallery options
        val (chooserIntent, cameraUri) = ImagePickerUtils.createImageChooserIntent(this)
        cameraImageUri = cameraUri
        imagePickerLauncher.launch(chooserIntent)
    }
    
    private fun removePhoto() {
        selectedImageUri = null
        updatePhotoUI()
    }
    
    private fun updatePhotoUI() {
        if (selectedImageUri != null) {
            try {
                // Use Glide or similar library for better image loading
                binding.ivPhoto.setImageURI(selectedImageUri)
                binding.btnAddPhoto.text = "Change Photo"
                binding.btnRemovePhoto.visibility = android.view.View.VISIBLE
                binding.ivPhoto.visibility = android.view.View.VISIBLE
                android.util.Log.d("ReportActivity", "Photo UI updated successfully")
            } catch (e: Exception) {
                android.util.Log.e("ReportActivity", "Error loading image", e)
                showError("Error loading image")
                selectedImageUri = null
            }
        } else {
            binding.ivPhoto.setImageResource(R.drawable.ic_image_placeholder)
            binding.btnAddPhoto.text = "Add Photo"
            binding.btnRemovePhoto.visibility = android.view.View.GONE
            binding.ivPhoto.visibility = android.view.View.VISIBLE
        }
    }
    
    private fun updateLocationUI(address: String) {
        binding.tvLocationAddress.text = address
        binding.btnUseCurrentLocation.text = "Update Location"
    }
    
    private fun updateUploadProgress(progress: com.example.smartcitizenconnect.data.model.UploadProgress) {
        // Update progress bar or show progress text
        binding.tvErrorMessage.text = "Uploading image... ${progress.percentage.toInt()}%"
        binding.tvErrorMessage.visibility = android.view.View.VISIBLE
    }
    
    private fun submitComplaint() {
        // Prevent double-click submissions
        if (binding.btnSubmit.isEnabled == false) {
            android.util.Log.d("ReportActivity", "Submit already in progress, ignoring click")
            return
        }
        
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val category = binding.actvCategory.text.toString().trim()
        val priority = binding.actvPriority.text.toString().trim()
        
        // Validate input
        if (title.isEmpty()) {
            showError("Please enter a title")
            return
        }
        
        if (description.isEmpty()) {
            showError("Please enter a description")
            return
        }
        
        if (category.isEmpty()) {
            showError("Please select a category")
            return
        }
        
        if (selectedLocation == null) {
            showError("Please select a location")
            return
        }
        
        // Disable button immediately to prevent double-click
        binding.btnSubmit.isEnabled = false
        android.util.Log.d("ReportActivity", "Submit button disabled, starting submission")
        
        // Submit complaint
        reportViewModel.submitComplaint(
            context = this,
            title = title,
            description = description,
            category = category,
            priority = priority,
            photoUri = selectedImageUri,
            location = selectedLocation
        )
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
    }
    
    private fun showError(message: String) {
        binding.tvErrorMessage.text = message
        binding.tvErrorMessage.visibility = android.view.View.VISIBLE
        binding.tvSuccessMessage.visibility = android.view.View.GONE
    }
    
    private fun showSuccess(message: String) {
        binding.tvSuccessMessage.text = message
        binding.tvSuccessMessage.visibility = android.view.View.VISIBLE
        binding.tvErrorMessage.visibility = android.view.View.GONE
        
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    
    private fun hideMessages() {
        binding.tvErrorMessage.visibility = android.view.View.GONE
        binding.tvSuccessMessage.visibility = android.view.View.GONE
    }
    
    private fun clearForm() {
        binding.etTitle.text?.clear()
        binding.etDescription.text?.clear()
        binding.actvCategory.text?.clear()
        binding.actvPriority.setText("Medium", false)
        
        selectedImageUri = null
        selectedLocation = null
        
        updatePhotoUI()
        binding.tvLocationAddress.text = "Location not selected"
        binding.btnUseCurrentLocation.text = "Use Current Location"
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}


