package com.example.smartcitizenconnect.data.model

import com.google.gson.annotations.SerializedName

/**
 * Cloudinary upload response model
 */
data class CloudinaryUploadResponse(
    @SerializedName("public_id")
    val publicId: String,
    
    @SerializedName("version")
    val version: Int,
    
    @SerializedName("signature")
    val signature: String,
    
    @SerializedName("width")
    val width: Int,
    
    @SerializedName("height")
    val height: Int,
    
    @SerializedName("format")
    val format: String,
    
    @SerializedName("resource_type")
    val resourceType: String,
    
    @SerializedName("created_at")
    val createdAt: String,
    
    @SerializedName("bytes")
    val bytes: Int,
    
    @SerializedName("type")
    val type: String,
    
    @SerializedName("url")
    val url: String,
    
    @SerializedName("secure_url")
    val secureUrl: String,
    
    @SerializedName("folder")
    val folder: String? = null,
    
    @SerializedName("context")
    val context: CloudinaryContext? = null,
    
    @SerializedName("tags")
    val tags: List<String>? = null,
    
    @SerializedName("error")
    val error: CloudinaryError? = null
)

/**
 * Cloudinary context response model
 */
data class CloudinaryContext(
    @SerializedName("custom")
    val custom: Map<String, String>? = null
)

/**
 * Cloudinary error response model
 */
data class CloudinaryError(
    @SerializedName("message")
    val message: String,
    
    @SerializedName("http_code")
    val httpCode: Int,
    
    @SerializedName("error_code")
    val errorCode: Int? = null
)

/**
 * Cloudinary upload status
 */
enum class UploadStatus {
    PENDING,
    UPLOADING,
    SUCCESS,
    ERROR,
    RETRYING
}

/**
 * Cloudinary upload configuration
 */
data class CloudinaryConfig(
    val cloudName: String,
    val uploadPreset: String,
    val assetFolder: String,
    val apiKey: String? = null,
    val apiSecret: String? = null,
    val baseUrl: String = "https://api.cloudinary.com/v1_1/",
    val maxRetries: Int = 3,
    val retryDelayMs: Long = 1000
)



