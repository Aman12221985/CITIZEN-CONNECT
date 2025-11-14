package com.example.smartcitizenconnect.utils

import com.example.smartcitizenconnect.data.model.ImageUpload
import com.example.smartcitizenconnect.data.model.toImageUpload
import com.example.smartcitizenconnect.data.repository.ImageRepository
import com.example.smartcitizenconnect.network.client.CloudinaryService
import java.io.File

/**
 * Example usage of Cloudinary integration
 * This class demonstrates how to use the Cloudinary service in your app
 */
class CloudinaryUsageExample {
    
    private val cloudinaryService = CloudinaryService()
    private val imageRepository = ImageRepository(cloudinaryService)
    
    /**
     * Example: Upload a single image
     */
    suspend fun uploadSingleImage(imageFile: File): String? {
        val imageUpload = imageFile.toImageUpload()
        val result = imageRepository.uploadImage(imageUpload)
        
        return if (result.success) {
            result.url
        } else {
            println("Upload failed: ${result.error}")
            null
        }
    }
    
    /**
     * Example: Upload multiple images
     */
    suspend fun uploadMultipleImages(imageFiles: List<File>): List<String> {
        val imageUploads = imageFiles.map { it.toImageUpload() }
        val results = imageRepository.uploadMultipleImages(imageUploads)
        
        return results.filter { it.success }.mapNotNull { it.url }
    }
    
    /**
     * Example: Get optimized image URLs
     */
    fun getOptimizedImageUrls(publicId: String): Map<String, String> {
        return mapOf(
            "thumbnail" to imageRepository.getThumbnailUrl(publicId),
            "medium" to imageRepository.getMediumImageUrl(publicId),
            "large" to imageRepository.getLargeImageUrl(publicId)
        )
    }
    
    /**
     * Example: Upload with custom transformations
     */
    suspend fun uploadWithCustomTransformations(imageFile: File): String? {
        val imageUpload = imageFile.toImageUpload()
        val result = imageRepository.uploadImage(imageUpload)
        
        return if (result.success && result.publicId != null) {
            // Get custom transformation URL
            imageRepository.getOptimizedImageUrl(
                result.publicId, 
                "w_400,h_300,c_fill,q_auto,f_auto"
            )
        } else {
            null
        }
    }
}



