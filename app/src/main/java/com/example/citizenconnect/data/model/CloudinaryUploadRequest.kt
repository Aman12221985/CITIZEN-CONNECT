package com.example.smartcitizenconnect.data.model

import android.net.Uri
import java.io.File

/**
 * Data class representing a Cloudinary upload request
 */
data class CloudinaryUploadRequest(
    val file: File? = null,
    val uri: Uri? = null,
    val fileName: String? = null,
    val folder: String = "Citizen_Connect_Images",
    val uploadPreset: String = "Citizen_Connect",
    val publicId: String? = null,
    val context: Map<String, String>? = null,
    val tags: List<String>? = null,
    val transformation: String? = null
)

/**
 * Data class representing the result of a Cloudinary upload
 */
data class CloudinaryUploadResult(
    val success: Boolean,
    val secureUrl: String? = null,
    val publicId: String? = null,
    val url: String? = null,
    val error: String? = null,
    val errorCode: Int? = null,
    val retryCount: Int = 0
)

/**
 * Data class representing upload progress
 */
data class UploadProgress(
    val bytesUploaded: Long,
    val totalBytes: Long,
    val percentage: Float
) {
    val isComplete: Boolean get() = bytesUploaded >= totalBytes
}

/**
 * Callback interface for upload progress
 */
interface UploadProgressCallback {
    fun onProgress(progress: UploadProgress)
    fun onSuccess(result: CloudinaryUploadResult)
    fun onError(error: String, errorCode: Int? = null)
}

/**
 * Extension function to create CloudinaryUploadRequest from File
 */
fun File.toCloudinaryUploadRequest(
    fileName: String? = null,
    folder: String = "Citizen_Connect_Images",
    uploadPreset: String = "Citizen_Connect",
    context: Map<String, String>? = null,
    tags: List<String>? = null,
    transformation: String? = null
): CloudinaryUploadRequest {
    return CloudinaryUploadRequest(
        file = this,
        fileName = fileName ?: this.name,
        folder = folder,
        uploadPreset = uploadPreset,
        context = context,
        tags = tags,
        transformation = transformation
    )
}

/**
 * Extension function to create CloudinaryUploadRequest from Uri
 */
fun Uri.toCloudinaryUploadRequest(
    fileName: String? = null,
    folder: String = "Citizen_Connect_Images",
    uploadPreset: String = "Citizen_Connect",
    context: Map<String, String>? = null,
    tags: List<String>? = null
): CloudinaryUploadRequest {
    return CloudinaryUploadRequest(
        uri = this,
        fileName = fileName,
        folder = folder,
        uploadPreset = uploadPreset,
        context = context,
        tags = tags
    )
}



