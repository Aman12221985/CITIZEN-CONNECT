package com.example.smartcitizenconnect.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale

/**
 * Utility class for image operations
 */
object ImageUtils {
    
    /**
     * Compress image file to reduce size
     * @param file Input image file
     * @param quality Compression quality (0-100)
     * @param maxWidth Maximum width
     * @param maxHeight Maximum height
     * @return Compressed file or null if compression fails
     */
    fun compressImage(
        file: File,
        quality: Int = 80,
        maxWidth: Int = 1024,
        maxHeight: Int = 1024
    ): File? {
        return try {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            val resizedBitmap = resizeBitmap(bitmap, maxWidth, maxHeight)
            
            val compressedFile = File(file.parent, "compressed_${file.name}")
            val outputStream = FileOutputStream(compressedFile)
            
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            outputStream.close()
            
            compressedFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Resize bitmap to specified dimensions
     * @param bitmap Input bitmap
     * @param maxWidth Maximum width
     * @param maxHeight Maximum height
     * @return Resized bitmap
     */
    private fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }
        
        val ratio = minOf(maxWidth.toFloat() / width, maxHeight.toFloat() / height)
        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
    
    /**
     * Convert bitmap to file
     * @param bitmap Input bitmap
     * @param outputFile Output file
     * @param quality Compression quality
     * @return Success status
     */
    fun bitmapToFile(bitmap: Bitmap, outputFile: File, quality: Int = 80): Boolean {
        return try {
            val outputStream = FileOutputStream(outputFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            outputStream.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Get file size in MB
     * @param file Input file
     * @return File size in MB
     */
    fun getFileSizeInMB(file: File): Double {
        return file.length() / (1024.0 * 1024.0)
    }
    
    /**
     * Check if file size is within limits
     * @param file Input file
     * @param maxSizeMB Maximum size in MB
     * @return True if file size is within limits
     */
    fun isFileSizeValid(file: File, maxSizeMB: Double = 10.0): Boolean {
        return getFileSizeInMB(file) <= maxSizeMB
    }
    
    /**
     * Get supported image formats
     * @return List of supported image formats
     */
    fun getSupportedImageFormats(): List<String> {
        return listOf("jpg", "jpeg", "png", "webp")
    }
    
    /**
     * Check if file extension is supported
     * @param fileName File name
     * @return True if file extension is supported
     */
    fun isSupportedImageFormat(fileName: String): Boolean {
        val extension = fileName.substringAfterLast(".", "").lowercase(Locale.getDefault())
        return getSupportedImageFormats().contains(extension)
    }
    
    /**
     * Generate unique file name
     * @param originalFileName Original file name
     * @return Unique file name with timestamp
     */
    fun generateUniqueFileName(originalFileName: String): String {
        val extension = originalFileName.substringAfterLast(".", "")
        val timestamp = System.currentTimeMillis()
        return "image_${timestamp}.${extension}"
    }
}



