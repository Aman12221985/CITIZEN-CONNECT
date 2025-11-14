package com.example.smartcitizenconnect.data.model

/**
 * Result of location capture operation
 */
sealed class LocationResult {
    data class Success(val location: Location) : LocationResult()
    data class Error(val message: String, val errorCode: Int? = null) : LocationResult()
    object PermissionDenied : LocationResult()
    object LocationDisabled : LocationResult()
    object Timeout : LocationResult()
}

/**
 * Location capture callback interface
 */
interface LocationCallback {
    fun onLocationSuccess(location: Location)
    fun onLocationError(error: String, errorCode: Int? = null)
    fun onPermissionDenied()
    fun onLocationDisabled()
    fun onTimeout()
}

/**
 * Location capture configuration
 */
data class LocationConfig(
    val timeoutMs: Long = 30000, // 30 seconds
    val accuracy: LocationAccuracy = LocationAccuracy.HIGH,
    val enableBackgroundLocation: Boolean = false
)

/**
 * Location accuracy levels
 */
enum class LocationAccuracy(val value: Int) {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    HIGHEST(4)
}

/**
 * Location capture status
 */
enum class LocationStatus {
    IDLE,
    REQUESTING_PERMISSION,
    REQUESTING_LOCATION,
    REVERSE_GEOCODING,
    SUCCESS,
    ERROR
}

