package com.example.smartcitizenconnect.network.api

import com.example.smartcitizenconnect.data.model.CloudinaryUploadRequest
import com.example.smartcitizenconnect.data.model.CloudinaryUploadResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/**
 * Retrofit interface for Cloudinary API
 */
interface CloudinaryApi {
    
    /**
     * Upload image to Cloudinary with progress callback
     * @param file Image file as multipart body
     * @param uploadPreset Upload preset name
     * @param folder Asset folder for organization
     * @param publicId Optional public ID for the image
     * @param context Optional context metadata
     * @param tags Optional tags for categorization
     * @return Cloudinary upload response
     */
    @Multipart
    @POST("image/upload")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part,
        @Part("upload_preset") uploadPreset: RequestBody,
        @Part("folder") folder: RequestBody,
        @Part("public_id") publicId: RequestBody? = null,
        @Part("context") context: RequestBody? = null,
        @Part("tags") tags: RequestBody? = null
    ): Response<CloudinaryUploadResponse>
    
    /**
     * Upload image with automatic configuration
     * @param file Image file as multipart body
     * @param uploadPreset Upload preset name
     * @param folder Asset folder for organization
     * @param context Optional context metadata
     * @param tags Optional tags for categorization
     * @return Cloudinary upload response
     */
    @Multipart
    @POST("image/upload")
    suspend fun uploadImageAuto(
        @Part file: MultipartBody.Part,
        @Part("upload_preset") uploadPreset: RequestBody,
        @Part("folder") folder: RequestBody,
        @Part("context") context: RequestBody? = null,
        @Part("tags") tags: RequestBody? = null
    ): Response<CloudinaryUploadResponse>
    
    /**
     * Upload image with custom transformations
     * @param file Image file as multipart body
     * @param uploadPreset Upload preset name
     * @param folder Asset folder for organization
     * @param transformation Optional transformation string
     * @param context Optional context metadata
     * @param tags Optional tags for categorization
     * @return Cloudinary upload response
     */
    @Multipart
    @POST("image/upload")
    suspend fun uploadImageWithTransformation(
        @Part file: MultipartBody.Part,
        @Part("upload_preset") uploadPreset: RequestBody,
        @Part("folder") folder: RequestBody,
        @Part("transformation") transformation: RequestBody? = null,
        @Part("context") context: RequestBody? = null,
        @Part("tags") tags: RequestBody? = null
    ): Response<CloudinaryUploadResponse>
}