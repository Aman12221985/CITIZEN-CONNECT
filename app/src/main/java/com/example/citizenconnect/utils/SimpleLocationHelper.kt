package com.example.smartcitizenconnect.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.smartcitizenconnect.data.model.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await
import java.io.IOException
import java.util.*

/**
 * Simplified LocationHelper for easy usage
 */
class SimpleLocationHelper(private val context: Context) {
    
    private val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
    
    /**
     * Get current location with high accuracy
     * @return Location object with lat, lng, and address
     */
    suspend fun getCurrentLocation(): Location? {
        return try {
            // Check permissions
            if (!hasLocationPermission()) {
                throw SecurityException("Location permission not granted")
            }
            
            // Get location
            val location = fusedLocationClient.lastLocation.await()
            
            if (location != null) {
                // Reverse geocode to get address
                val address = reverseGeocode(location.latitude, location.longitude)
                
                Location(
                    lat = location.latitude,
                    lng = location.longitude,
                    address = address
                )
            } else {
                null
            }
        } catch (e: Exception) {
            throw Exception("Failed to get location: ${e.message}")
        }
    }
    
    /**
     * Get current location with detailed address information
     */
    suspend fun getDetailedCurrentLocation(): Location? {
        return try {
            val location = getCurrentLocation()
            if (location != null) {
                getDetailedLocation(location.lat, location.lng)
            } else {
                null
            }
        } catch (e: Exception) {
            throw Exception("Failed to get detailed location: ${e.message}")
        }
    }
    
    /**
     * Get detailed location information from coordinates
     */
    suspend fun getDetailedLocation(lat: Double, lng: Double): Location {
        val address = reverseGeocode(lat, lng)
        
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
     * Reverse geocode coordinates to address
     */
    private fun reverseGeocode(lat: Double, lng: Double): String {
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
     * Check if location permission is granted
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if location services are enabled
     */
    fun isLocationEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
        return locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
    }
    
    /**
     * Check if location is available (permission + services enabled)
     */
    fun isLocationAvailable(): Boolean {
        return hasLocationPermission() && isLocationEnabled()
    }
}

