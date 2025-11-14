package com.example.smartcitizenconnect.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.smartcitizenconnect.data.model.Location
import com.example.smartcitizenconnect.data.model.LocationConfig
import com.example.smartcitizenconnect.data.model.LocationAccuracy
import com.example.smartcitizenconnect.data.model.LocationResult
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.SettingsClient
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import java.io.IOException
import java.util.*

/**
 * Helper class for reliable location capture using FusedLocationProviderClient
 */
class LocationHelper(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
    private val settingsClient: SettingsClient = LocationServices.getSettingsClient(context)

    // application-level callback (avoid name/type collision with GMS LocationCallback)
    private var appLocationCallback: com.example.smartcitizenconnect.data.model.LocationCallback? = null
    private var locationConfig: LocationConfig = LocationConfig()
    private var cancellationTokenSource: CancellationTokenSource? = null
    private var locationJob: Job? = null

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
        private const val LOCATION_SETTINGS_REQUEST_CODE = 1002
        private const val DEFAULT_TIMEOUT_MS = 30000L
        private const val LOCATION_UPDATE_INTERVAL = 1000L
        private const val FASTEST_LOCATION_UPDATE_INTERVAL = 500L
    }

    /**
     * Request location with callback
     */
    fun requestLocation(
        callback: com.example.smartcitizenconnect.data.model.LocationCallback,
        config: LocationConfig = LocationConfig()
    ) {
        this.appLocationCallback = callback
        this.locationConfig = config

        when {
            !hasLocationPermission() -> requestLocationPermission()
            !isLocationEnabled() -> appLocationCallback?.onLocationDisabled()
            else -> startLocationRequest()
        }
    }

    /**
     * Request location with coroutines
     */
    suspend fun requestLocationSuspend(
        config: LocationConfig = LocationConfig()
    ): LocationResult {
        return withContext(Dispatchers.Main) {
            try {
                if (!hasLocationPermission()) return@withContext LocationResult.PermissionDenied
                if (!isLocationEnabled()) return@withContext LocationResult.LocationDisabled

                val location = getCurrentLocationSuspend(config)
                if (location != null) {
                    val address = reverseGeocodeSuspend(location.lat, location.lng)
                    LocationResult.Success(location.copy(address = address))
                } else {
                    LocationResult.Error("Unable to get current location")
                }
            } catch (e: Exception) {
                LocationResult.Error("Location request failed: ${e.message}")
            }
        }
    }

    /**
     * Check if location permission is granted
     */
    private fun hasLocationPermission(): Boolean {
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
    private fun isLocationEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
        return locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
    }

    /**
     * Request location permission
     */
    private fun requestLocationPermission() {
        if (context is Activity) {
            ActivityCompat.requestPermissions(
                context,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            appLocationCallback?.onPermissionDenied()
        }
    }

    /**
     * Handle permission result
     */
    fun onPermissionResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (isLocationEnabled()) startLocationRequest() else appLocationCallback?.onLocationDisabled()
            } else {
                appLocationCallback?.onPermissionDenied()
            }
        }
    }

    /**
     * Start location request
     */
    private fun startLocationRequest() {
        locationJob = CoroutineScope(Dispatchers.Main).launch {
            try {
                appLocationCallback?.let { callback ->
                    // If location services are enabled, get location; otherwise notify disabled
                    if (isLocationEnabled()) {
                        getCurrentLocationWithCallback(callback)
                    } else {
                        callback.onLocationDisabled()
                    }
                }
            } catch (e: Exception) {
                appLocationCallback?.onLocationError("Location request failed: ${e.message}")
            }
        }
    }

    /**
     * Create location request based on accuracy
     */
    private fun createLocationRequest(): LocationRequest {
        val priority = when (locationConfig.accuracy) {
            LocationAccuracy.LOW -> LocationRequest.PRIORITY_LOW_POWER
            LocationAccuracy.MEDIUM -> LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY
            LocationAccuracy.HIGH -> LocationRequest.PRIORITY_HIGH_ACCURACY
            LocationAccuracy.HIGHEST -> LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        // Use compatible API for LocationRequest to support different Play Services versions
        val req = LocationRequest.create()
        req.priority = priority
        req.interval = LOCATION_UPDATE_INTERVAL
        req.fastestInterval = FASTEST_LOCATION_UPDATE_INTERVAL
        // For older APIs there isn't a direct max delay setter; use setMaxWaitTime if available
        try {
            req.maxWaitTime = locationConfig.timeoutMs
        } catch (e: NoSuchFieldError) {
            // ignore if not available
        }
        return req
    }

    /**
     * Get current location with callback
     */
    private fun getCurrentLocationWithCallback(callback: com.example.smartcitizenconnect.data.model.LocationCallback) {
        try {
            val cancellationTokenSource = CancellationTokenSource()
            this.cancellationTokenSource = cancellationTokenSource

            val task = fusedLocationClient.getCurrentLocation(
                LocationRequest.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            )

            task.addOnSuccessListener { location ->
                if (location != null) {
                    val locationData = Location(lat = location.latitude, lng = location.longitude, address = "")

                    // Start reverse geocoding
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val address = reverseGeocodeSuspend(location.latitude, location.longitude)
                            withContext(Dispatchers.Main) {
                                callback.onLocationSuccess(locationData.copy(address = address))
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                callback.onLocationError("Reverse geocoding failed: ${e.message}")
                            }
                        }
                    }
                } else {
                    callback.onLocationError("Location is null")
                }
            }.addOnFailureListener { exception ->
                callback.onLocationError("Location request failed: ${exception.message}")
            }

            // Set timeout
            CoroutineScope(Dispatchers.Main).launch {
                delay(locationConfig.timeoutMs)
                if (!task.isComplete) {
                    cancellationTokenSource.cancel()
                    callback.onTimeout()
                }
            }

        } catch (e: SecurityException) {
            callback.onLocationError("Location permission not granted")
        } catch (e: Exception) {
            callback.onLocationError("Location request failed: ${e.message}")
        }
    }

    /**
     * Get current location with coroutines
     */
    private suspend fun getCurrentLocationSuspend(config: LocationConfig): Location? {
        return withContext(Dispatchers.IO) {
            try {
                val cancellationTokenSource = CancellationTokenSource()
                val task = fusedLocationClient.getCurrentLocation(
                    LocationRequest.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.token
                )

                // Set timeout
                val timeoutJob = CoroutineScope(Dispatchers.Main).launch {
                    delay(config.timeoutMs)
                    if (!task.isComplete) {
                        cancellationTokenSource.cancel()
                    }
                }

                val location = task.await()
                timeoutJob.cancel()

                if (location != null) {
                    Location(lat = location.latitude, lng = location.longitude, address = "")
                } else {
                    null
                }
            } catch (e: SecurityException) {
                throw Exception("Location permission not granted")
            } catch (e: Exception) {
                throw Exception("Location request failed: ${e.message}")
            }
        }
    }

    /**
     * Reverse geocode coordinates to address
     */
    private suspend fun reverseGeocodeSuspend(lat: Double, lng: Double): String {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())

                val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // Using synchronous call; app should adapt if needed for newer APIs
                    geocoder.getFromLocation(lat, lng, 1)
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lng, 1)
                }

                if (!addresses.isNullOrEmpty()) {
                    formatAddress(addresses[0])
                } else {
                    "Address not found"
                }
            } catch (e: IOException) {
                "Unable to get address"
            } catch (e: Exception) {
                "Address lookup failed"
            }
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
        if (streetAddress.isNotEmpty()) addressParts.add(streetAddress)

        address.locality?.let { addressParts.add(it) }
        address.adminArea?.let { addressParts.add(it) }
        address.countryName?.let { addressParts.add(it) }

        return addressParts.joinToString(", ")
    }

    /**
     * Get detailed location information
     */
    suspend fun getDetailedLocation(lat: Double, lng: Double): Location {
        val address = reverseGeocodeSuspend(lat, lng)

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
                Location(lat = lat, lng = lng, address = address)
            }
        } catch (e: Exception) {
            Location(lat = lat, lng = lng, address = address)
        }
    }

    /**
     * Check if location services are available
     */
    fun isLocationAvailable(): Boolean {
        return hasLocationPermission() && isLocationEnabled()
    }

    /**
     * Open location settings
     */
    fun openLocationSettings() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }

    /**
     * Cancel ongoing location request
     */
    fun cancelLocationRequest() {
        cancellationTokenSource?.cancel()
        locationJob?.cancel()
        appLocationCallback = null
    }

    /**
     * Clean up resources
     */
    fun cleanup() {
        cancelLocationRequest()
    }
}

