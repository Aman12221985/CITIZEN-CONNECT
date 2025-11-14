package com.example.smartcitizenconnect.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.app.ActivityCompat
import com.example.smartcitizenconnect.data.model.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.tasks.await
import java.io.IOException
import java.util.*

/**
 * Utility class for location operations
 */
object LocationUtils {
    
    /**
     * Check if location permissions are granted
     */
    fun hasLocationPermission(context: Context): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Get current location using FusedLocationProviderClient
     */
    suspend fun getCurrentLocation(context: Context): Location? {
        if (!hasLocationPermission(context)) {
            throw SecurityException("Location permission not granted")
        }
        
        return try {
            val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
            val location = fusedLocationClient.lastLocation.await()
            
            if (location != null) {
                Location(
                    lat = location.latitude,
                    lng = location.longitude,
                    address = "" // Will be filled by reverse geocoding
                )
            } else {
                null
            }
        } catch (e: Exception) {
            throw Exception("Failed to get current location: ${e.message}")
        }
    }
    
    /**
     * Reverse geocode coordinates to address
     */
    fun reverseGeocode(context: Context, lat: Double, lng: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Use new async API for Android 13+
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                if (!addresses.isNullOrEmpty()) {
                    formatAddress(addresses[0])
                } else {
                    "Address not found"
                }
            } else {
                // Use legacy API for older versions
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                if (!addresses.isNullOrEmpty()) {
                    formatAddress(addresses[0])
                } else {
                    "Address not found"
                }
            }
        } catch (e: IOException) {
            "Unable to get address"
        } catch (e: Exception) {
            "Address lookup failed"
        }
    }
    
    /**
     * Format address from Geocoder result
     */
    private fun formatAddress(address: android.location.Address): String {
        val addressParts = mutableListOf<String>()
        
        // Add street address
        val streetAddress = buildString {
            address.getAddressLine(0)?.let { append(it) }
        }
        if (streetAddress.isNotEmpty()) {
            addressParts.add(streetAddress)
        }
        
        // Add city
        address.locality?.let { addressParts.add(it) }
        
        // Add state
        address.adminArea?.let { addressParts.add(it) }
        
        // Add country
        address.countryName?.let { addressParts.add(it) }
        
        return addressParts.joinToString(", ")
    }
    
    /**
     * Get detailed location information from coordinates
     */
    fun getDetailedLocation(context: Context, lat: Double, lng: Double): Location {
        val address = reverseGeocode(context, lat, lng)
        
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(lat, lng, 1)
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 1)
            }
            
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                Location(
                    lat = lat,
                    lng = lng,
                    address = address,
                    city = addr.locality ?: "",
                    state = addr.adminArea ?: "",
                    country = addr.countryName ?: "",
                    postalCode = addr.postalCode ?: ""
                )
            } else {
                Location(
                    lat = lat,
                    lng = lng,
                    address = address
                )
            }
        } catch (e: Exception) {
            Location(
                lat = lat,
                lng = lng,
                address = address
            )
        }
    }
    
    /**
     * Calculate distance between two points in kilometers
     */
    fun calculateDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadius = 6371 // Earth's radius in kilometers
        
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLng / 2) * Math.sin(dLng / 2)
        
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        
        return earthRadius * c
    }
    
    /**
     * Check if location is within a certain radius of a point
     */
    fun isWithinRadius(
        centerLat: Double,
        centerLng: Double,
        targetLat: Double,
        targetLng: Double,
        radiusKm: Double
    ): Boolean {
        val distance = calculateDistance(centerLat, centerLng, targetLat, targetLng)
        return distance <= radiusKm
    }
    
    /**
     * Validate coordinates
     */
    fun isValidCoordinates(lat: Double, lng: Double): Boolean {
        return lat in -90.0..90.0 && lng in -180.0..180.0
    }
    
    /**
     * Format coordinates for display
     */
    fun formatCoordinates(lat: Double, lng: Double): String {
        return String.format(Locale.getDefault(), "%.6f, %.6f", lat, lng)
    }
}



