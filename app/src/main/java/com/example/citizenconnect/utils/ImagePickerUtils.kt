package com.example.smartcitizenconnect.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File

/**
 * Utility for creating image picker intents.
 */
object ImagePickerUtils {
    /**
     * Create a simple image picker intent that opens the gallery.
     */
    fun createImagePickerIntent(): Intent {
        return Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
    }
    
    /**
     * Create a camera intent to capture photo
     */
    fun createCameraIntent(context: Context): Pair<Intent, Uri> {
        val imageFile = createImageFile(context)
        val imageUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
        
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, imageUri)
        }
        
        return Pair(intent, imageUri)
    }
    
    /**
     * Create a chooser intent that lets user select between camera and gallery
     */
    fun createImageChooserIntent(context: Context): Pair<Intent, Uri?> {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        
        val imageFile = createImageFile(context)
        val imageUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
        
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, imageUri)
        }
        
        val chooserIntent = Intent.createChooser(galleryIntent, "Select Image Source")
        chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(cameraIntent))
        
        return Pair(chooserIntent, imageUri)
    }
    
    /**
     * Create temporary image file
     */
    private fun createImageFile(context: Context): File {
        val timestamp = System.currentTimeMillis()
        val storageDir = context.cacheDir
        return File(storageDir, "complaint_image_$timestamp.jpg")
    }
}
