package com.example.smartcitizenconnect.utils

/**
 * Configuration constants for the app
 * In production, these should be stored securely or in build config
 */
object Config {
    
    // Cloudinary Configuration
    object Cloudinary {
        const val CLOUD_NAME = "dua0gcg4z"
        const val UPLOAD_PRESET = "Citizen_Connect"
        const val ASSET_FOLDER = "Citizen_Connect_Images"
        const val API_KEY = "" // Add your API key here if needed
        const val API_SECRET = "" // Add your API secret here if needed
    }
    
    // Firebase Configuration
    object Firebase {
        const val USERS_COLLECTION = "users"
        const val REPORTS_COLLECTION = "reports"
        const val NOTIFICATIONS_COLLECTION = "notifications"
    }
    
    // App Configuration
    object App {
        const val MAX_IMAGE_SIZE_MB = 10.0
        const val SUPPORTED_IMAGE_FORMATS = "jpg,jpeg,png,webp"
        const val DEFAULT_IMAGE_QUALITY = 80
    }
    
    // Network Configuration
    object Network {
        const val TIMEOUT_SECONDS = 30L
        const val MAX_RETRY_ATTEMPTS = 3
    }
}



