package com.example.smartcitizenconnect.utils

import android.content.Context
import android.net.Uri
import com.example.smartcitizenconnect.data.model.User
import com.example.smartcitizenconnect.ui.auth.AuthViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Example usage of authentication features
 * This class demonstrates how to use the authentication system in your app
 */
class AuthUsageExample {
    
    private val authViewModel = AuthViewModel()
    
    /**
     * Example: Upload image to Cloudinary and get URL
     */
    suspend fun uploadImageToCloudinary(context: Context, uri: Uri): String {
        return try {
            AuthUtils.uploadImageToCloudinary(context, uri)
        } catch (e: Exception) {
            throw Exception("Failed to upload image: ${e.message}")
        }
    }
    
    /**
     * Example: Create Firebase user with profile image
     */
    suspend fun createFirebaseUser(
        email: String,
        password: String,
        name: String,
        imageUrl: String
    ) {
        try {
            val user = AuthUtils.createFirebaseUser(email, password, name, imageUrl)
            println("User created successfully: ${user.uid}")
        } catch (e: Exception) {
            throw Exception("Failed to create user: ${e.message}")
        }
    }
    
    /**
     * Example: Complete registration flow
     */
    fun registerUserWithImage(
        context: Context,
        name: String,
        email: String,
        password: String,
        profileImageUri: Uri?
    ) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Upload image if provided
                val imageUrl = if (profileImageUri != null) {
                    uploadImageToCloudinary(context, profileImageUri)
                } else {
                    ""
                }
                
                // Create Firebase user
                createFirebaseUser(email, password, name, imageUrl)
                
                println("Registration completed successfully!")
                
            } catch (e: Exception) {
                println("Registration failed: ${e.message}")
            }
        }
    }
    
    /**
     * Example: Sign in user
     */
    fun signInUser(email: String, password: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val user = AuthUtils.signInUser(email, password)
                println("Sign in successful: ${user.uid}")
            } catch (e: Exception) {
                println("Sign in failed: ${e.message}")
            }
        }
    }
    
    /**
     * Example: Get current user data
     */
    fun getCurrentUserData() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val firebaseUser = AuthUtils.getCurrentFirebaseUser()
                if (firebaseUser != null) {
                    val user = AuthUtils.getCurrentUser(firebaseUser.uid)
                    println("Current user: $user")
                } else {
                    println("No user signed in")
                }
            } catch (e: Exception) {
                println("Failed to get user data: ${e.message}")
            }
        }
    }
    
    /**
     * Example: Sign out user
     */
    fun signOutUser() {
        AuthUtils.signOut()
        println("User signed out successfully")
    }
}



