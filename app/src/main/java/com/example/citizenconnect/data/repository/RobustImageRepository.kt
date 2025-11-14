package com.example.smartcitizenconnect.data.repository

import android.content.Context
import com.example.smartcitizenconnect.data.model.*
import com.example.smartcitizenconnect.network.client.RobustCloudinaryService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Repository for handling image upload operations with robust error handling
 */
class RobustImageRepository(
    private val context: Context,
    private val cloudinaryService: RobustCloudinaryService
) {
    
    /**
     * Upload single image with progress tracking
     * @param request Upload request
     * @param progressCallback Progress callback
     * @return Upload result
     */
    suspend fun uploadImage(
        request: CloudinaryUploadRequest,
        progressCallback: UploadProgressCallback? = null
    ): CloudinaryUploadResult {
        return withContext(Dispatchers.IO) {
            try {
                cloudinaryService.uploadImage(request, progressCallback)
            } catch (e: Exception) {
                CloudinaryUploadResult(
                    success = false,
                    error = "Repository error: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Upload multiple images with progress tracking
     * @param requests List of upload requests
     * @param progressCallback Progress callback
     * @return List of upload results
     */
    suspend fun uploadMultipleImages(
        requests: List<CloudinaryUploadRequest>,
        progressCallback: UploadProgressCallback? = null
    ): List<CloudinaryUploadResult> {
        return withContext(Dispatchers.IO) {
            try {
                cloudinaryService.uploadMultipleImages(requests, progressCallback)
            } catch (e: Exception) {
                listOf(
                    CloudinaryUploadResult(
                        success = false,
                        error = "Repository error: ${e.message}"
                    )
                )
            }
        }
    }
    
    /**
     * Upload image with context and tags
     * @param file Image file
     * @param fileName File name
     * @param context Context metadata
     * @param tags Tags for categorization
     * @param progressCallback Progress callback
     * @return Upload result
     */
    suspend fun uploadImageWithMetadata(
        file: File,
        fileName: String,
        context: Map<String, String>? = null,
        tags: List<String>? = null,
        progressCallback: UploadProgressCallback? = null
    ): CloudinaryUploadResult {
        val request = file.toCloudinaryUploadRequest(
            fileName = fileName,
            context = context,
            tags = tags
        )
        
        return uploadImage(request, progressCallback)
    }
    
    /**
     * Upload profile image with user context
     * @param file Image file
     * @param userId User ID
     * @param progressCallback Progress callback
     * @return Upload result
     */
    suspend fun uploadProfileImage(
        file: File,
        userId: String,
        progressCallback: UploadProgressCallback? = null
    ): CloudinaryUploadResult {
        val context = mapOf(
            "user_id" to userId,
            "type" to "profile_image",
            "app" to "citizen_connect"
        )
        
        val tags = listOf("profile", "user", "citizen_connect")
        
        return uploadImageWithMetadata(
            file = file,
            fileName = "profile_${userId}_${System.currentTimeMillis()}",
            context = context,
            tags = tags,
            progressCallback = progressCallback
        )
    }
    
    /**
     * Upload report image with report context
     * @param file Image file
     * @param reportId Report ID
     * @param progressCallback Progress callback
     * @return Upload result
     */
    suspend fun uploadReportImage(
        file: File,
        reportId: String,
        progressCallback: UploadProgressCallback? = null
    ): CloudinaryUploadResult {
        val context = mapOf(
            "report_id" to reportId,
            "type" to "report_image",
            "app" to "citizen_connect"
        )
        
        val tags = listOf("report", "citizen_connect")
        
        return uploadImageWithMetadata(
            file = file,
            fileName = "report_${reportId}_${System.currentTimeMillis()}",
            context = context,
            tags = tags,
            progressCallback = progressCallback
        )
    }
    
    /**
     * Get optimized image URL
     * @param publicId Cloudinary public ID
     * @param transformation Transformation string
     * @return Optimized image URL
     */
    fun getOptimizedImageUrl(publicId: String, transformation: String): String {
        return cloudinaryService.getOptimizedImageUrl(publicId, transformation)
    }
    
    /**
     * Get thumbnail URL
     * @param publicId Cloudinary public ID
     * @return Thumbnail URL
     */
    fun getThumbnailUrl(publicId: String): String {
        return cloudinaryService.getThumbnailUrl(publicId)
    }
    
    /**
     * Get medium size image URL
     * @param publicId Cloudinary public ID
     * @return Medium size image URL
     */
    fun getMediumImageUrl(publicId: String): String {
        return cloudinaryService.getMediumImageUrl(publicId)
    }
    
    /**
     * Get large size image URL
     * @param publicId Cloudinary public ID
     * @return Large size image URL
     */
    fun getLargeImageUrl(publicId: String): String {
        return cloudinaryService.getLargeImageUrl(publicId)
    }
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        cloudinaryService.cleanup()
    }
}



