package com.example.smartcitizenconnect.utils

import android.content.Context
import android.net.Uri
import com.example.smartcitizenconnect.data.model.Location
import com.example.smartcitizenconnect.data.model.Priority
import com.example.smartcitizenconnect.ui.report.ReportViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Example usage of ReportActivity and complaint submission
 */
class ReportUsageExample(private val context: Context) {
    
    private val reportViewModel = ReportViewModel(context)
    
    /**
     * Example: Submit a complaint with all fields
     */
    fun submitComplaintExample() {
        CoroutineScope(Dispatchers.Main).launch {
            val title = "Broken Street Light"
            val description = "The street light on Main Street has been broken for the past 3 days. It's creating safety issues for pedestrians at night."
            val category = "Infrastructure"
            val priority = Priority.MEDIUM.value
            val photoUri: Uri? = null // or actual image URI
            val location = Location(
                lat = 40.7128,
                lng = -74.0060,
                address = "123 Main Street, New York, NY 10001",
                city = "New York",
                state = "NY",
                country = "USA"
            )
            
            reportViewModel.submitComplaint(
                context = context,
                title = title,
                description = description,
                category = category,
                priority = priority,
                photoUri = photoUri,
                location = location
            )
        }
    }
    
    /**
     * Example: Submit complaint with image
     */
    fun submitComplaintWithImageExample(imageUri: Uri) {
        CoroutineScope(Dispatchers.Main).launch {
            val title = "Pothole on Main Road"
            val description = "Large pothole causing traffic issues and potential vehicle damage"
            val category = "Roads"
            val priority = Priority.HIGH.value
            val location = Location(
                lat = 40.7589,
                lng = -73.9851,
                address = "456 Main Road, New York, NY"
            )
            
            reportViewModel.submitComplaint(
                context = context,
                title = title,
                description = description,
                category = category,
                priority = priority,
                photoUri = imageUri,
                location = location
            )
        }
    }
    
    /**
     * Example: Get current location
     */
    fun getCurrentLocationExample() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val location = reportViewModel.getCurrentLocation(context)
                if (location != null) {
                    println("Current location: ${location.lat}, ${location.lng}")
                    val address = reportViewModel.reverseGeocode(context, location.lat, location.lng)
                    println("Address: $address")
                } else {
                    println("Unable to get current location")
                }
            } catch (e: Exception) {
                println("Error getting location: ${e.message}")
            }
        }
    }
    
    /**
     * Example: Validate complaint form
     */
    fun validateComplaintFormExample() {
        val title = "Test Complaint"
        val description = "This is a test complaint description"
        val category = "Infrastructure"
        val location = Location(lat = 40.7128, lng = -74.0060)
        
        val validationResult = ValidationUtils.validateComplaintForm(
            title = title,
            description = description,
            category = category,
            location = location
        )
        
        if (validationResult.isValid) {
            println("Form is valid")
        } else {
            println("Form validation errors: ${validationResult.errorMessage}")
        }
    }
    
    /**
     * Example: Submit urgent complaint
     */
    fun submitUrgentComplaintExample() {
        CoroutineScope(Dispatchers.Main).launch {
            val title = "Water Main Break"
            val description = "Water main break causing flooding on residential street"
            val category = "Water Supply"
            val priority = Priority.URGENT.value
            val location = Location(
                lat = 40.7505,
                lng = -73.9934,
                address = "789 Residential Street, New York, NY"
            )
            
            reportViewModel.submitComplaint(
                context = context,
                title = title,
                description = description,
                category = category,
                priority = priority,
                photoUri = null,
                location = location
            )
        }
    }
}



