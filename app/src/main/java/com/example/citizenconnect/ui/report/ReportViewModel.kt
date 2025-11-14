package com.example.smartcitizenconnect.ui.report

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartcitizenconnect.data.repository.ComplaintsRepository
import com.example.smartcitizenconnect.data.model.*
import com.example.smartcitizenconnect.data.repository.RobustImageRepository
import com.example.smartcitizenconnect.network.client.RobustCloudinaryService
import com.example.smartcitizenconnect.utils.AuthUtils
import com.example.smartcitizenconnect.utils.LocationUtils
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import kotlinx.coroutines.tasks.await
import java.util.Locale

/**
 * ViewModel for complaint submission
 */
class ReportViewModel(context: Context) : ViewModel() {
    
    private val _uiState = MutableStateFlow<ReportUiState>(ReportUiState.Idle)
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()
    
    private val _uploadProgress = MutableStateFlow<UploadProgress?>(null)
    val uploadProgress: StateFlow<UploadProgress?> = _uploadProgress.asStateFlow()
    
    private val complaintsRepository = ComplaintsRepository(context)
    private val firestore = FirebaseFirestore.getInstance()
    
    /**
     * Submit complaint with validation
     */
    fun submitComplaint(
        context: Context,
        title: String,
        description: String,
        category: String,
        priority: String,
        photoUri: Uri?,
        location: Location?
    ) {
        viewModelScope.launch {
            try {
                Log.d("ReportViewModel", "=== Starting complaint submission ===")
                Log.d("ReportViewModel", "Title: $title")
                Log.d("ReportViewModel", "Category: $category")
                Log.d("ReportViewModel", "Priority: $priority")
                Log.d("ReportViewModel", "Has photo: ${photoUri != null}")
                Log.d("ReportViewModel", "Location: ${location?.address}")
                
                _uiState.value = ReportUiState.Loading
                
                // Validate input
                val validationResult = validateInput(title, description, category, location)
                if (!validationResult.isValid) {
                    Log.e("ReportViewModel", "Validation failed: ${validationResult.errorMessage}")
                    _uiState.value = ReportUiState.Error(validationResult.errorMessage)
                    return@launch
                }
                
                // Get current user
                val currentUser = AuthUtils.getCurrentFirebaseUser()
                if (currentUser == null) {
                    Log.e("ReportViewModel", "User not authenticated")
                    _uiState.value = ReportUiState.Error("User not authenticated")
                    return@launch
                }
                Log.d("ReportViewModel", "User authenticated: ${currentUser.uid}")
                
                // Upload image if provided
                val imageUrl = if (photoUri != null) {
                    Log.d("ReportViewModel", "Starting image upload...")
                    val url = uploadImageToCloudinary(context, photoUri, currentUser.uid)
                    Log.d("ReportViewModel", "Image uploaded successfully: $url")
                    url
                } else {
                    Log.d("ReportViewModel", "No image to upload")
                    ""
                }
                
                // Create complaint document
                Log.d("ReportViewModel", "Creating complaint document...")
                val complaint = createComplaintDocument(
                    userId = currentUser.uid,
                    title = title,
                    description = description,
                    category = category,
                    priority = priority,
                    imageUrl = imageUrl,
                    location = location ?: Location()
                )
                
                // Save to Firestore
                Log.d("ReportViewModel", "Saving to Firestore...")
                saveComplaintToFirestore(complaint)
                Log.d("ReportViewModel", "Complaint saved successfully!")
                
                _uiState.value = ReportUiState.Success("Complaint submitted successfully!")
                
            } catch (e: Exception) {
                // Log full exception for debugging
                Log.e("ReportViewModel", "=== SUBMISSION FAILED ===", e)
                Log.e("ReportViewModel", "Error message: ${e.message}")
                Log.e("ReportViewModel", "Stack trace: ${e.stackTraceToString()}")
                
                val message = e.message ?: "Unknown error"
                _uiState.value = ReportUiState.Error("Failed to submit complaint: $message")
            }
        }
    }
    
    /**
     * Upload image to Cloudinary
     */
    private suspend fun uploadImageToCloudinary(
        context: Context,
        imageUri: Uri,
        userId: String
    ): String {
        Log.d("ReportViewModel", "uploadImageToCloudinary called with URI: $imageUri")
        
        val cloudinaryService = RobustCloudinaryService(context)
        val imageRepository = RobustImageRepository(context, cloudinaryService)
        
        val progressCallback = object : UploadProgressCallback {
            override fun onProgress(progress: UploadProgress) {
                Log.d("ReportViewModel", "Upload progress: ${progress.percentage}%")
                _uploadProgress.value = progress
            }
            
            override fun onSuccess(result: CloudinaryUploadResult) {
                Log.d("ReportViewModel", "Upload completed successfully")
                _uploadProgress.value = null
            }
            
            override fun onError(error: String, errorCode: Int?) {
                Log.e("ReportViewModel", "Upload error: $error (code: $errorCode)")
                _uploadProgress.value = null
            }
        }
        
        // Convert URI to File properly
        Log.d("ReportViewModel", "Converting URI to File...")
        val file = getFileFromUri(context, imageUri)
        if (file != null && file.exists()) {
            Log.d("ReportViewModel", "File created: ${file.absolutePath}, size: ${file.length()} bytes")
            val result = imageRepository.uploadProfileImage(file, userId, progressCallback)
            
            // Clean up temp file after upload
            try {
                file.delete()
                Log.d("ReportViewModel", "Temp file deleted")
            } catch (e: Exception) {
                Log.w("ReportViewModel", "Failed to delete temp file", e)
            }
            
            if (result.success) {
                Log.d("ReportViewModel", "Upload successful, URL: ${result.secureUrl}")
                return result.secureUrl ?: ""
            } else {
                Log.e("ReportViewModel", "Upload failed: ${result.error}")
                throw Exception(result.error ?: "Image upload failed")
            }
        } else {
            Log.e("ReportViewModel", "File is null or doesn't exist")
            throw Exception("Could not access image file")
        }
    }
    
    /**
     * Convert URI to File
     */
    private fun getFileFromUri(context: Context, uri: Uri): java.io.File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val tempFile = java.io.File(context.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
            inputStream?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            tempFile
        } catch (e: Exception) {
            Log.e("ReportViewModel", "Error converting URI to File", e)
            null
        }
    }
    
    /**
     * Create complaint document
     */
    private fun createComplaintDocument(
        userId: String,
        title: String,
        description: String,
        category: String,
        priority: String,
        imageUrl: String,
        location: Location
    ): Complaint {
        return Complaint(
            userId = userId,
            title = title,
            description = description,
            category = category,
            photoUrl = imageUrl,
            location = location,
                            status = "Pending",
                            createdAt = Timestamp.now(),
                            updatedAt = Timestamp.now(),
                            priority = priority.uppercase(),            tags = generateTags(title, description, category)
        )
    }
    
    /**
     * Save complaint to Firestore
     */
    private suspend fun saveComplaintToFirestore(complaint: Complaint) {
        try {
            firestore.collection("complaints")
                .add(complaint)
                .await()
        } catch (e: Exception) {
            Log.e("ReportViewModel", "Error saving complaint to Firestore", e)
            throw Exception("Failed to save complaint: ${e.message}\n${e.stackTraceToString()}")
        }
    }
    
    /**
     * Validate input fields
     */
    private fun validateInput(
        title: String,
        description: String,
        category: String,
        location: Location?
    ): ValidationResult {
        if (title.trim().isEmpty()) {
            return ValidationResult(false, "Title is required")
        }
        
        if (description.trim().isEmpty()) {
            return ValidationResult(false, "Description is required")
        }
        
        if (category.trim().isEmpty()) {
            return ValidationResult(false, "Please select a category")
        }
        
        if (location == null || (location.lat == 0.0 && location.lng == 0.0)) {
            return ValidationResult(false, "Please select a location")
        }
        
        return ValidationResult(true, "")
    }
    
    /**
     * Generate tags for complaint
     */
    private fun generateTags(title: String, description: String, category: String): List<String> {
        val tags = mutableListOf<String>()
        
        // Add category as tag
    tags.add(category.lowercase(Locale.getDefault()).replace(" ", "-"))
        
        // Add common tags based on content
    val content = "$title $description".lowercase(Locale.getDefault())
        
        when {
            content.contains("street") || content.contains("road") -> tags.add("infrastructure")
            content.contains("light") -> tags.add("street-light")
            content.contains("water") -> tags.add("water-supply")
            content.contains("electricity") -> tags.add("power")
            content.contains("garbage") || content.contains("waste") -> tags.add("sanitation")
            content.contains("noise") -> tags.add("noise-pollution")
            content.contains("traffic") -> tags.add("traffic")
            content.contains("park") -> tags.add("recreation")
            content.contains("school") -> tags.add("education")
            content.contains("hospital") -> tags.add("healthcare")
        }
        
        return tags.distinct()
    }
    
    /**
     * Get current location
     */
    suspend fun getCurrentLocation(context: Context): Location? {
        return try {
            LocationUtils.getCurrentLocation(context)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Reverse geocode coordinates
     */
    fun reverseGeocode(context: Context, lat: Double, lng: Double): String {
        return LocationUtils.reverseGeocode(context, lat, lng)
    }
    
    /**
     * Reset UI state
     */
    fun resetState() {
        _uiState.value = ReportUiState.Idle
        _uploadProgress.value = null
    }
}

/**
 * UI State sealed class
 */
sealed class ReportUiState {
    object Idle : ReportUiState()
    object Loading : ReportUiState()
    data class Success(val message: String) : ReportUiState()
    data class Error(val message: String) : ReportUiState()
}

/**
 * Validation result data class
 */
data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String
)

/**
 * Factory class for creating ReportViewModel instances
 */
class ReportViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReportViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ReportViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
