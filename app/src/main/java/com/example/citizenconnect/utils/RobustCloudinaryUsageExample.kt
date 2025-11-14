package com.example.smartcitizenconnect.utils

import android.content.Context
import android.net.Uri
import com.example.smartcitizenconnect.data.model.*
import com.example.smartcitizenconnect.data.repository.RobustImageRepository
import com.example.smartcitizenconnect.network.client.RobustCloudinaryService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

/**
 * Example usage of robust Cloudinary integration
 * This class demonstrates how to use the robust Cloudinary service in your app
 */
class RobustCloudinaryUsageExample(private val context: Context) {
    
    private val cloudinaryService = RobustCloudinaryService(context)
    private val imageRepository = RobustImageRepository(context, cloudinaryService)
    
    /**
     * Example: Upload single image with progress tracking
     */
    fun uploadSingleImageWithProgress(imageFile: File) {
        CoroutineScope(Dispatchers.Main).launch {
            val progressCallback = object : UploadProgressCallback {
                override fun onProgress(progress: UploadProgress) {
                    println("Upload progress: ${progress.percentage.toInt()}%")
                    // Update UI with progress
                }
                
                override fun onSuccess(result: CloudinaryUploadResult) {
                    println("Upload successful: ${result.secureUrl}")
                    // Handle success
                }
                
                override fun onError(error: String, errorCode: Int?) {
                    println("Upload failed: $error")
                    // Handle error
                }
            }
            
            val request = imageFile.toCloudinaryUploadRequest()
            val result = imageRepository.uploadImage(request, progressCallback)
            
            if (result.success) {
                println("Image uploaded successfully: ${result.secureUrl}")
            } else {
                println("Upload failed: ${result.error}")
            }
        }
    }
    
    /**
     * Example: Upload profile image with user context
     */
    fun uploadProfileImageWithContext(imageFile: File, userId: String) {
        CoroutineScope(Dispatchers.Main).launch {
            val progressCallback = object : UploadProgressCallback {
                override fun onProgress(progress: UploadProgress) {
                    println("Profile image upload progress: ${progress.percentage.toInt()}%")
                }
                
                override fun onSuccess(result: CloudinaryUploadResult) {
                    println("Profile image uploaded: ${result.secureUrl}")
                }
                
                override fun onError(error: String, errorCode: Int?) {
                    println("Profile image upload failed: $error")
                }
            }
            
            val result = imageRepository.uploadProfileImage(imageFile, userId, progressCallback)
            
            if (result.success) {
                println("Profile image uploaded successfully: ${result.secureUrl}")
            } else {
                println("Profile image upload failed: ${result.error}")
            }
        }
    }
    
    /**
     * Example: Upload report image with report context
     */
    fun uploadReportImageWithContext(imageFile: File, reportId: String) {
        CoroutineScope(Dispatchers.Main).launch {
            val progressCallback = object : UploadProgressCallback {
                override fun onProgress(progress: UploadProgress) {
                    println("Report image upload progress: ${progress.percentage.toInt()}%")
                }
                
                override fun onSuccess(result: CloudinaryUploadResult) {
                    println("Report image uploaded: ${result.secureUrl}")
                }
                
                override fun onError(error: String, errorCode: Int?) {
                    println("Report image upload failed: $error")
                }
            }
            
            val result = imageRepository.uploadReportImage(imageFile, reportId, progressCallback)
            
            if (result.success) {
                println("Report image uploaded successfully: ${result.secureUrl}")
            } else {
                println("Report image upload failed: ${result.error}")
            }
        }
    }
    
    /**
     * Example: Upload multiple images with progress tracking
     */
    fun uploadMultipleImagesWithProgress(imageFiles: List<File>) {
        CoroutineScope(Dispatchers.Main).launch {
            val progressCallback = object : UploadProgressCallback {
                override fun onProgress(progress: UploadProgress) {
                    println("Batch upload progress: ${progress.percentage.toInt()}%")
                }
                
                override fun onSuccess(result: CloudinaryUploadResult) {
                    println("Batch upload success: ${result.secureUrl}")
                }
                
                override fun onError(error: String, errorCode: Int?) {
                    println("Batch upload error: $error")
                }
            }
            
            val requests = imageFiles.map { file ->
                file.toCloudinaryUploadRequest()
            }
            
            val results = imageRepository.uploadMultipleImages(requests, progressCallback)
            
            val successfulUploads = results.filter { it.success }
            val failedUploads = results.filter { !it.success }
            
            println("Successful uploads: ${successfulUploads.size}")
            println("Failed uploads: ${failedUploads.size}")
        }
    }
    
    /**
     * Example: Upload image with custom context and tags
     */
    fun uploadImageWithCustomMetadata(imageFile: File) {
        CoroutineScope(Dispatchers.Main).launch {
            val context = mapOf(
                "user_id" to "user123",
                "type" to "citizen_report",
                "location" to "New York",
                "app" to "citizen_connect"
            )
            
            val tags = listOf("citizen_report", "new_york", "urgent", "infrastructure")
            
            val request = imageFile.toCloudinaryUploadRequest(
                context = context,
                tags = tags
            )
            
            val result = imageRepository.uploadImage(request)
            
            if (result.success) {
                println("Image uploaded with metadata: ${result.secureUrl}")
                println("Public ID: ${result.publicId}")
            } else {
                println("Upload failed: ${result.error}")
            }
        }
    }
    
    /**
     * Example: Get optimized image URLs
     */
    fun getOptimizedImageUrls(publicId: String) {
        val thumbnailUrl = imageRepository.getThumbnailUrl(publicId)
        val mediumUrl = imageRepository.getMediumImageUrl(publicId)
        val largeUrl = imageRepository.getLargeImageUrl(publicId)
        
        println("Thumbnail URL: $thumbnailUrl")
        println("Medium URL: $mediumUrl")
        println("Large URL: $largeUrl")
    }
    
    /**
     * Example: Upload image with custom transformation
     */
    fun uploadImageWithTransformation(imageFile: File) {
        CoroutineScope(Dispatchers.Main).launch {
            val request = imageFile.toCloudinaryUploadRequest(
                transformation = "w_400,h_300,c_fill,q_auto,f_auto"
            )
            
            val result = imageRepository.uploadImage(request)
            
            if (result.success) {
                println("Transformed image uploaded: ${result.secureUrl}")
            } else {
                println("Upload failed: ${result.error}")
            }
        }
    }
    
    /**
     * Example: Handle upload errors and retries
     */
    fun handleUploadWithErrorHandling(imageFile: File) {
        CoroutineScope(Dispatchers.Main).launch {
            val progressCallback = object : UploadProgressCallback {
                override fun onProgress(progress: UploadProgress) {
                    println("Upload progress: ${progress.percentage.toInt()}%")
                }
                
                override fun onSuccess(result: CloudinaryUploadResult) {
                    println("Upload successful after ${result.retryCount} retries")
                }
                
                override fun onError(error: String, errorCode: Int?) {
                    println("Upload failed: $error (Code: $errorCode)")
                    
                    // Handle specific error codes
                    when (errorCode) {
                        400 -> println("Bad request - check file format")
                        401 -> println("Unauthorized - check API credentials")
                        403 -> println("Forbidden - check upload preset")
                        413 -> println("File too large")
                        429 -> println("Rate limited - too many requests")
                        else -> println("Unknown error")
                    }
                }
            }
            
            val request = imageFile.toCloudinaryUploadRequest()
            val result = imageRepository.uploadImage(request, progressCallback)
            
            if (result.success) {
                println("Upload successful: ${result.secureUrl}")
            } else {
                println("Upload failed after retries: ${result.error}")
            }
        }
    }
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        imageRepository.cleanup()
    }
}



