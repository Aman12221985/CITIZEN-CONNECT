package com.example.smartcitizenconnect.network.client

import android.content.Context
import android.net.Uri
import com.example.smartcitizenconnect.data.model.*
import com.example.smartcitizenconnect.network.api.CloudinaryApi
import com.example.smartcitizenconnect.network.interceptor.ProgressInterceptor
import kotlinx.coroutines.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * Robust Cloudinary service with progress tracking, error handling, and retry strategy
 */
class RobustCloudinaryService(
    private val context: Context,
    private val config: com.example.smartcitizenconnect.data.model.CloudinaryConfig = com.example.smartcitizenconnect.data.model.CloudinaryConfig(
        cloudName = "dua0gcg4z",
        uploadPreset = "Citizen_Connect",
        assetFolder = "Citizen_Connect_Images"
    )
) {
    
    private val api: CloudinaryApi
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    init {
        val okHttpClient = createOkHttpClient()
        val retrofit = createRetrofit(okHttpClient)
        api = retrofit.create(CloudinaryApi::class.java)
    }
    
    private fun createOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }
    
    private fun createRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("${config.baseUrl}${config.cloudName}/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    /**
     * Upload image with progress tracking and retry strategy
     * @param request Upload request
     * @param progressCallback Progress callback
     * @return Upload result
     */
    suspend fun uploadImage(
        request: CloudinaryUploadRequest,
        progressCallback: UploadProgressCallback? = null
    ): CloudinaryUploadResult {
        return withContext(Dispatchers.IO) {
            var retryCount = 0
            var lastError: Exception? = null
            
            while (retryCount <= config.maxRetries) {
                try {
                    val file = getFileFromRequest(request)
                    if (file == null || !file.exists()) {
                        return@withContext CloudinaryUploadResult(
                            success = false,
                            error = "File does not exist or cannot be accessed"
                        )
                    }
                    
                    val result = performUpload(request, file, progressCallback)
                    if (result.success) {
                        return@withContext result
                    } else {
                        lastError = Exception(result.error ?: "Upload failed")
                    }
                    
                } catch (e: Exception) {
                    lastError = e
                    if (!shouldRetry(e, retryCount)) {
                        break
                    }
                }
                
                retryCount++
                if (retryCount <= config.maxRetries) {
                    delay(config.retryDelayMs * retryCount) // Exponential backoff
                }
            }
            
            CloudinaryUploadResult(
                success = false,
                error = lastError?.message ?: "Upload failed after ${config.maxRetries} retries",
                retryCount = retryCount
            )
        }
    }
    
    /**
     * Upload image with progress tracking using OkHttp with progress interceptor
     */
    private suspend fun performUpload(
        request: CloudinaryUploadRequest,
        file: File,
        progressCallback: UploadProgressCallback?
    ): CloudinaryUploadResult {
        return withContext(Dispatchers.IO) {
            try {
                val progressInterceptor = ProgressInterceptor(progressCallback)
                val okHttpClient = createOkHttpClient().newBuilder()
                    .addInterceptor(progressInterceptor)
                    .build()
                
                val retrofit = createRetrofit(okHttpClient)
                val api = retrofit.create(CloudinaryApi::class.java)
                
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val filePart = MultipartBody.Part.createFormData(
                    "file",
                    request.fileName ?: file.name,
                    requestFile
                )
                
                val uploadPreset = request.uploadPreset.toRequestBody()
                val folder = request.folder.toRequestBody()
                val publicId = request.publicId?.toRequestBody()
                val context = request.context?.let { 
                    it.entries.joinToString(",") { "${it.key}=${it.value}" }.toRequestBody()
                }
                val tags = request.tags?.joinToString(",")?.toRequestBody()
                
                val response = api.uploadImage(
                    file = filePart,
                    uploadPreset = uploadPreset,
                    folder = folder,
                    publicId = publicId,
                    context = context,
                    tags = tags
                )
                
                if (response.isSuccessful) {
                    val uploadResponse = response.body()
                    if (uploadResponse != null) {
                        CloudinaryUploadResult(
                            success = true,
                            secureUrl = uploadResponse.secureUrl,
                            publicId = uploadResponse.publicId,
                            url = uploadResponse.url
                        )
                    } else {
                        CloudinaryUploadResult(
                            success = false,
                            error = "Empty response body"
                        )
                    }
                } else {
                    CloudinaryUploadResult(
                        success = false,
                        error = "HTTP ${response.code()}: ${response.message()}",
                        errorCode = response.code()
                    )
                }
                
            } catch (e: Exception) {
                CloudinaryUploadResult(
                    success = false,
                    error = "Upload failed: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Get file from request
     */
    private fun getFileFromRequest(request: CloudinaryUploadRequest): File? {
        return when {
            request.file != null -> request.file
            request.uri != null -> {
                try {
                    File(request.uri.path ?: "")
                } catch (e: Exception) {
                    null
                }
            }
            else -> null
        }
    }
    
    /**
     * Determine if we should retry based on the exception
     */
    private fun shouldRetry(exception: Exception, retryCount: Int): Boolean {
        if (retryCount >= config.maxRetries) return false
        
        return when (exception) {
            is SocketTimeoutException,
            is UnknownHostException,
            is IOException -> true
            else -> false
        }
    }
    
    /**
     * Upload multiple images with progress tracking
     */
    suspend fun uploadMultipleImages(
        requests: List<CloudinaryUploadRequest>,
        progressCallback: UploadProgressCallback? = null
    ): List<CloudinaryUploadResult> {
        return withContext(Dispatchers.IO) {
            requests.map { request ->
                uploadImage(request, progressCallback)
            }
        }
    }
    
    /**
     * Get optimized image URL with transformations
     */
    fun getOptimizedImageUrl(
        publicId: String,
        transformation: String = "q_auto,f_auto"
    ): String {
        return "https://res.cloudinary.com/${config.cloudName}/image/upload/$transformation/$publicId"
    }
    
    /**
     * Get thumbnail URL
     */
    fun getThumbnailUrl(publicId: String): String {
        return getOptimizedImageUrl(publicId, "w_200,h_200,c_fill,q_auto")
    }
    
    /**
     * Get medium size image URL
     */
    fun getMediumImageUrl(publicId: String): String {
        return getOptimizedImageUrl(publicId, "w_500,h_500,c_fill,q_auto")
    }
    
    /**
     * Get large size image URL
     */
    fun getLargeImageUrl(publicId: String): String {
        return getOptimizedImageUrl(publicId, "w_800,h_600,c_fill,q_auto")
    }
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        scope.cancel()
    }
}



