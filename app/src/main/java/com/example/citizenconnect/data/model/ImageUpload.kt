package com.example.smartcitizenconnect.data.model

import android.net.Uri
import java.io.File

/**
 * Data class representing an image upload request
 */
data class ImageUpload(
    val file: File? = null,
    val uri: Uri? = null,
    val fileName: String? = null,
    val folder: String = "Citizen_Connect_Images",
    val uploadPreset: String = "Citizen_Connect"
)

/**
 * Data class representing the result of an image upload
 */
data class ImageUploadResult(
    val success: Boolean,
    val url: String? = null,
    val publicId: String? = null,
    val error: String? = null,
    val thumbnailUrl: String? = null,
    val mediumUrl: String? = null,
    val largeUrl: String? = null
)

/**
 * Extension function to create ImageUpload from File
 */
fun File.toImageUpload(fileName: String? = null): ImageUpload {
    return ImageUpload(
        file = this,
        fileName = fileName ?: this.name
    )
}

/**
 * Extension function to create ImageUpload from Uri
 */
fun Uri.toImageUpload(fileName: String? = null): ImageUpload {
    return ImageUpload(
        uri = this,
        fileName = fileName
    )
}



