package com.example.smartcitizenconnect.network.client

import android.net.Uri
import com.example.smartcitizenconnect.network.api.CloudinaryApi
import com.example.smartcitizenconnect.data.model.CloudinaryUploadResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File

/**
 * Service class for handling Cloudinary operations
 */
class CloudinaryService {
    
    private val api: CloudinaryApi
    
    init {
        val okHttpClient = OkHttpClient.Builder()
            .build()
            
        val retrofit = Retrofit.Builder()
            .baseUrl(CloudinaryConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            
        api = retrofit.create(CloudinaryApi::class.java)
    }
    
    /**
     * Upload image file to Cloudinary
     * @param imageFile File to upload
     * @param fileName Optional file name
     * @return Result with uploaded image URL or error
     */
    suspend fun uploadImage(imageFile: File, fileName: String? = null): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
                val filePart = MultipartBody.Part.createFormData(
                    "file", 
                    fileName ?: imageFile.name, 
                    requestFile
                )
                
                val uploadPreset = CloudinaryConfig.UPLOAD_PRESET.toRequestBody()
                val folder = CloudinaryConfig.ASSET_FOLDER.toRequestBody()

                val response = api.uploadImageAuto(filePart, uploadPreset, folder)
                
                if (response.isSuccessful) {
                    val uploadResponse = response.body()
                    if (uploadResponse != null) {
                        Result.success(uploadResponse.secureUrl)
                    } else {
                        Result.failure(Exception("Upload response body is null"))
                    }
                } else {
                    Result.failure(Exception("Upload failed: ${response.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Upload image from URI to Cloudinary
     * @param imageUri URI of the image to upload
     * @param fileName Optional file name
     * @return Result with uploaded image URL or error
     */
    suspend fun uploadImageFromUri(imageUri: Uri, fileName: String? = null): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val file = File(imageUri.path ?: "")
                if (file.exists()) {
                    uploadImage(file, fileName)
                } else {
                    Result.failure(Exception("File does not exist at URI: $imageUri"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Generate optimized image URL with transformations
     * @param publicId Cloudinary public ID of the image
     * @param transformation Transformation string (e.g., "w_200,h_200,c_fill")
     * @return Optimized image URL
     */
    fun getOptimizedImageUrl(publicId: String, transformation: String = CloudinaryConfig.Transformations.ORIGINAL): String {
        return "https://res.cloudinary.com/${CloudinaryConfig.CLOUD_NAME}/image/upload/$transformation/$publicId"
    }
    
    /**
     * Generate thumbnail URL
     * @param publicId Cloudinary public ID of the image
     * @return Thumbnail image URL
     */
    fun getThumbnailUrl(publicId: String): String {
        return getOptimizedImageUrl(publicId, CloudinaryConfig.Transformations.THUMBNAIL)
    }
    
    /**
     * Generate medium size image URL
     * @param publicId Cloudinary public ID of the image
     * @return Medium size image URL
     */
    fun getMediumImageUrl(publicId: String): String {
        return getOptimizedImageUrl(publicId, CloudinaryConfig.Transformations.MEDIUM)
    }
    
    /**
     * Generate large size image URL
     * @param publicId Cloudinary public ID of the image
     * @return Large size image URL
     */
    fun getLargeImageUrl(publicId: String): String {
        return getOptimizedImageUrl(publicId, CloudinaryConfig.Transformations.LARGE)
    }
}



