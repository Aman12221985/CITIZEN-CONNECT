package com.example.smartcitizenconnect.utils

import android.content.Context
import com.example.smartcitizenconnect.data.model.Location
import com.example.smartcitizenconnect.data.model.LocationCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Example usage of LocationHelper
 */
class LocationHelperUsageExample(private val context: Context) {
    
    private val locationHelper = LocationHelper(context)
    private val simpleLocationHelper = SimpleLocationHelper(context)
    
    /**
     * Example 1: Using SimpleLocationHelper (Recommended for most cases)
     */
    fun getCurrentLocationSimple() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Check if location is available
                if (!simpleLocationHelper.isLocationAvailable()) {
                    println("Location not available - check permissions and services")
                    return@launch
                }
                
                // Get current location
                val location = simpleLocationHelper.getDetailedCurrentLocation()
                
                if (location != null) {
                    println("Location found:")
                    println("Latitude: ${location.lat}")
                    println("Longitude: ${location.lng}")
                    println("Address: ${location.address}")
                    println("City: ${location.city}")
                    println("State: ${location.state}")
                    println("Country: ${location.country}")
                } else {
                    println("Unable to get location")
                }
                
            } catch (e: Exception) {
                println("Error getting location: ${e.message}")
            }
        }
    }
    
    /**
     * Example 2: Using LocationHelper with callbacks
     */
    fun getCurrentLocationWithCallback() {
        val callback = object : LocationCallback {
            override fun onLocationSuccess(location: Location) {
                println("Location success:")
                println("Lat: ${location.lat}, Lng: ${location.lng}")
                println("Address: ${location.address}")
            }
            
            override fun onLocationError(error: String, errorCode: Int?) {
                println("Location error: $error")
            }
            
            override fun onPermissionDenied() {
                println("Location permission denied")
            }
            
            override fun onLocationDisabled() {
                println("Location services disabled")
            }
            
            override fun onTimeout() {
                println("Location request timeout")
            }
        }
        
        locationHelper.requestLocation(callback)
    }
    
    /**
     * Example 3: Using LocationHelper with coroutines
     */
    fun getCurrentLocationSuspend() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = locationHelper.requestLocationSuspend()
                
                when (result) {
                    is com.example.smartcitizenconnect.data.model.LocationResult.Success -> {
                        val location = result.location
                        println("Location found: ${location.lat}, ${location.lng}")
                        println("Address: ${location.address}")
                    }
                    is com.example.smartcitizenconnect.data.model.LocationResult.Error -> {
                        println("Location error: ${result.message}")
                    }
                    is com.example.smartcitizenconnect.data.model.LocationResult.PermissionDenied -> {
                        println("Permission denied")
                    }
                    is com.example.smartcitizenconnect.data.model.LocationResult.LocationDisabled -> {
                        println("Location disabled")
                    }
                    is com.example.smartcitizenconnect.data.model.LocationResult.Timeout -> {
                        println("Location timeout")
                    }
                }
                
            } catch (e: Exception) {
                println("Exception: ${e.message}")
            }
        }
    }
    
    /**
     * Example 4: Get detailed location from coordinates
     */
    fun getDetailedLocationFromCoordinates(lat: Double, lng: Double) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val location = simpleLocationHelper.getDetailedLocation(lat, lng)
                
                println("Detailed location:")
                println("Coordinates: ${location.lat}, ${location.lng}")
                println("Address: ${location.address}")
                println("City: ${location.city}")
                println("State: ${location.state}")
                println("Country: ${location.country}")
                println("Postal Code: ${location.postalCode}")
                
            } catch (e: Exception) {
                println("Error getting detailed location: ${e.message}")
            }
        }
    }
    
    /**
     * Example 5: Check location availability
     */
    fun checkLocationAvailability() {
        val hasPermission = simpleLocationHelper.hasLocationPermission()
        val isEnabled = simpleLocationHelper.isLocationEnabled()
        val isAvailable = simpleLocationHelper.isLocationAvailable()
        
        println("Location availability:")
        println("Has permission: $hasPermission")
        println("Location enabled: $isEnabled")
        println("Location available: $isAvailable")
    }
    
    /**
     * Example 6: Handle permission result in Activity
     */
    fun handlePermissionResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        locationHelper.onPermissionResult(requestCode, permissions, grantResults)
    }
    
    /**
     * Example 7: Clean up resources
     */
    fun cleanup() {
        locationHelper.cleanup()
    }
}

/**
 * Example usage in ReportActivity
 */
class ReportActivityLocationExample {
    
    fun exampleUsageInReportActivity(context: Context) {
        val locationHelper = SimpleLocationHelper(context)
        
        // Check if location is available before requesting
        if (!locationHelper.isLocationAvailable()) {
            // Show permission request or settings dialog
            return
        }
        
        // Get current location
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val location = locationHelper.getDetailedCurrentLocation()
                
                if (location != null) {
                    // Use location in complaint
                    val complaint = createComplaintWithLocation(location)
                    // Submit complaint...
                } else {
                    // Handle location not found
                }
                
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    private fun createComplaintWithLocation(location: Location): Any {
        // Create complaint object with location data
        return object {
            val lat = location.lat
            val lng = location.lng
            val address = location.address
            val city = location.city
            val state = location.state
            val country = location.country
        }
    }
}

