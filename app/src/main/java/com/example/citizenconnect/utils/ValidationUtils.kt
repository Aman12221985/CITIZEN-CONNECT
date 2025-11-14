package com.example.smartcitizenconnect.utils

import android.text.TextUtils
import android.util.Patterns
import java.util.Locale
import com.example.smartcitizenconnect.data.model.Location

/**
 * Utility class for form validation
 */
object ValidationUtils {
    
    /**
     * Validate email address
     */
    fun isValidEmail(email: String): Boolean {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    /**
     * Validate password strength
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }
    
    /**
     * Validate complaint title
     */
    fun isValidTitle(title: String): Boolean {
        return title.trim().isNotEmpty() && title.trim().length >= 5
    }
    
    /**
     * Validate complaint description
     */
    fun isValidDescription(description: String): Boolean {
        return description.trim().isNotEmpty() && description.trim().length >= 10
    }
    
    /**
     * Validate category selection
     */
    fun isValidCategory(category: String): Boolean {
        return category.trim().isNotEmpty()
    }
    
    /**
     * Validate location
     */
    fun isValidLocation(location: Location?): Boolean {
        return location != null && 
               location.lat != 0.0 && 
               location.lng != 0.0 &&
               location.lat in -90.0..90.0 &&
               location.lng in -180.0..180.0
    }
    
    /**
     * Validate phone number
     */
    fun isValidPhoneNumber(phoneNumber: String): Boolean {
        return Patterns.PHONE.matcher(phoneNumber).matches()
    }
    
    /**
     * Validate name
     */
    fun isValidName(name: String): Boolean {
        return name.trim().isNotEmpty() && 
               name.trim().length >= 2 &&
               name.trim().matches(Regex("[a-zA-Z\\s]+"))
    }
    
    /**
     * Validate URL
     */
    fun isValidUrl(url: String): Boolean {
        return Patterns.WEB_URL.matcher(url).matches()
    }
    
    /**
     * Validate complaint form
     */
    fun validateComplaintForm(
        title: String,
        description: String,
        category: String,
        location: Location?
    ): ValidationResult {
        val errors = mutableListOf<String>()
        
        if (!isValidTitle(title)) {
            errors.add("Title must be at least 5 characters long")
        }
        
        if (!isValidDescription(description)) {
            errors.add("Description must be at least 10 characters long")
        }
        
        if (!isValidCategory(category)) {
            errors.add("Please select a category")
        }
        
        if (!isValidLocation(location)) {
            errors.add("Please select a valid location")
        }
        
        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors
        )
    }
    
    /**
     * Validate user registration form
     */
    fun validateRegistrationForm(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): ValidationResult {
        val errors = mutableListOf<String>()
        
        if (!isValidName(name)) {
            errors.add("Name must be at least 2 characters long and contain only letters")
        }
        
        if (!isValidEmail(email)) {
            errors.add("Please enter a valid email address")
        }
        
        if (!isValidPassword(password)) {
            errors.add("Password must be at least 6 characters long")
        }
        
        if (password != confirmPassword) {
            errors.add("Passwords do not match")
        }
        
        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors
        )
    }
    
    /**
     * Validate user login form
     */
    fun validateLoginForm(
        email: String,
        password: String
    ): ValidationResult {
        val errors = mutableListOf<String>()
        
        if (!isValidEmail(email)) {
            errors.add("Please enter a valid email address")
        }
        
        if (password.isEmpty()) {
            errors.add("Password is required")
        }
        
        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors
        )
    }
    
    /**
     * Sanitize input string
     */
    fun sanitizeInput(input: String): String {
        return input.trim()
            .replace(Regex("[<>\"']"), "") // Remove potentially dangerous characters
            .replace(Regex("\\s+"), " ") // Replace multiple spaces with single space
    }
    
    /**
     * Validate file size
     */
    fun isValidFileSize(fileSizeBytes: Long, maxSizeMB: Double = 10.0): Boolean {
        val maxSizeBytes = maxSizeMB * 1024 * 1024
        return fileSizeBytes <= maxSizeBytes
    }
    
    /**
     * Validate image file type
     */
    fun isValidImageType(fileName: String): Boolean {
        val validExtensions = listOf("jpg", "jpeg", "png", "webp")
    val extension = fileName.substringAfterLast(".", "").lowercase(Locale.getDefault())
        return validExtensions.contains(extension)
    }
}

/**
 * Validation result data class
 */
data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList()
) {
    val errorMessage: String get() = errors.joinToString(", ")
}



