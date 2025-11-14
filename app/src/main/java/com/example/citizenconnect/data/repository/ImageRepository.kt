package com.example.smartcitizenconnect.data.repository

import com.example.smartcitizenconnect.data.model.ImageUpload
import com.example.smartcitizenconnect.data.model.ImageUploadResult
import com.example.smartcitizenconnect.network.client.CloudinaryConfig
import com.example.smartcitizenconnect.network.client.CloudinaryService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Repository for handling image upload operations
 */
class ImageRepository(
    private val cloudinaryService: CloudinaryService
) {
    
    /**
     * Upload image to Cloudinary
     * @param imageUpload Image upload data
     * @return ImageUploadResult with success status and URLs
     */
    suspend fun uploadImage(imageUpload: ImageUpload): ImageUploadResult {
        return withContext(Dispatchers.IO) {
            try {
                val file = imageUpload.file ?: run {
                    if (imageUpload.uri != null) {
                        File(imageUpload.uri.path ?: "")
                    } else {
                        throw IllegalArgumentException("Either file or URI must be provided")
                    }
                }
                
                if (!file.exists()) {
                    return@withContext ImageUploadResult(
                        success = false,
                        error = "File does not exist"
                    )
                }
                
                val result = cloudinaryService.uploadImage(file, imageUpload.fileName)
                
                if (result.isSuccess) {
                    val imageUrl = result.getOrNull()
                    val publicId = extractPublicIdFromUrl(imageUrl ?: "")
                    
                    ImageUploadResult(
                        success = true,
                        url = imageUrl,
                        publicId = publicId,
                        thumbnailUrl = publicId?.let { cloudinaryService.getThumbnailUrl(it) },
                        mediumUrl = publicId?.let { cloudinaryService.getMediumImageUrl(it) },
                        largeUrl = publicId?.let { cloudinaryService.getLargeImageUrl(it) }
                    )
                } else {
                    ImageUploadResult(
                        success = false,
                        error = result.exceptionOrNull()?.message ?: "Upload failed"
                    )
                }
            } catch (e: Exception) {
                ImageUploadResult(
                    success = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }
    
    /**
     * Upload multiple images
     * @param imageUploads List of image uploads
     * @return List of upload results
     */
    suspend fun uploadMultipleImages(imageUploads: List<ImageUpload>): List<ImageUploadResult> {
        return withContext(Dispatchers.IO) {
            imageUploads.map { uploadImage(it) }
        }
    }
    
    /**
     * Extract public ID from Cloudinary URL
     * @param url Cloudinary URL
     * @return Public ID or null if extraction fails
     */
    private fun extractPublicIdFromUrl(url: String): String? {
        return try {
            val parts = url.split("/")
            val uploadIndex = parts.indexOf("upload")
            if (uploadIndex != -1 && uploadIndex + 2 < parts.size) {
                parts[uploadIndex + 2]
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Get optimized image URL with specific transformations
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
}



