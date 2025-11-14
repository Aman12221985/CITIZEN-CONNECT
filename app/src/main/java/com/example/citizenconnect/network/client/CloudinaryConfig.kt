package com.example.smartcitizenconnect.network.client

import com.example.smartcitizenconnect.utils.Config

/**
 * Cloudinary configuration class
 * Contains all the necessary configuration for Cloudinary integration
 */
object CloudinaryConfig {
    // Your Cloudinary cloud name
    const val CLOUD_NAME = Config.Cloudinary.CLOUD_NAME
    
    // Upload preset name
    const val UPLOAD_PRESET = Config.Cloudinary.UPLOAD_PRESET
    
    // Asset folder for organizing images
    const val ASSET_FOLDER = Config.Cloudinary.ASSET_FOLDER
    
    // Base URL for Cloudinary API
    const val BASE_URL = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/"
    
    // Upload URL endpoint
    const val UPLOAD_URL = "${BASE_URL}image/upload"
    
    // Transform URL for image optimization
    const val TRANSFORM_URL = "${BASE_URL}image/fetch"
    
    // Default image transformations
    object Transformations {
        const val THUMBNAIL = "w_200,h_200,c_fill,q_auto"
        const val MEDIUM = "w_500,h_500,c_fill,q_auto"
        const val LARGE = "w_800,h_600,c_fill,q_auto"
        const val ORIGINAL = "q_auto"
    }
}
