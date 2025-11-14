package com.example.smartcitizenconnect.utils

import android.content.Context
import android.net.Uri
import com.example.smartcitizenconnect.data.model.*
import com.example.smartcitizenconnect.data.repository.RobustImageRepository
import com.example.smartcitizenconnect.network.client.RobustCloudinaryService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.io.File

/**
 * Utility class for authentication operations
 */
object AuthUtils {
    
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    
    // Lazy initialization of Cloudinary service
    private var cloudinaryService: RobustCloudinaryService? = null
    private var imageRepository: RobustImageRepository? = null
    
    private fun getCloudinaryService(context: Context): RobustCloudinaryService {
        if (cloudinaryService == null) {
            cloudinaryService = RobustCloudinaryService(context)
        }
        return cloudinaryService!!
    }
    
    private fun getImageRepository(context: Context): RobustImageRepository {
        if (imageRepository == null) {
            imageRepository = RobustImageRepository(context, getCloudinaryService(context))
        }
        return imageRepository!!
    }
    
    /**
     * Upload image to Cloudinary and return the URL
     * @param context Android context
     * @param imageUri URI of the selected image
     * @param progressCallback Optional progress callback
     * @return Image URL from Cloudinary
     */
    suspend fun uploadImageToCloudinary(
        context: Context,
        imageUri: Uri,
        progressCallback: UploadProgressCallback? = null
    ): String {
        return try {
            val file = File(imageUri.path ?: "")
            if (file.exists()) {
                val request = file.toCloudinaryUploadRequest()
                val result = getImageRepository(context).uploadImage(request, progressCallback)
                
                if (result.success) {
                    result.secureUrl ?: throw Exception("Failed to get secure URL")
                } else {
                    throw Exception(result.error ?: "Upload failed")
                }
            } else {
                throw Exception("File does not exist")
            }
        } catch (e: Exception) {
            throw Exception("Failed to upload image: ${e.message}")
        }
    }
    
    /**
     * Create Firebase user and store user data in Firestore
     * @param email User email
     * @param password User password
     * @param name User name
     * @param imageUrl Profile image URL
     * @return Firebase user
     */
    suspend fun createFirebaseUser(
        email: String,
        password: String,
        name: String,
        imageUrl: String
    ): FirebaseUser {
        return try {
            // Create Firebase user
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user ?: throw Exception("Failed to create user")
            
            // Create user document in Firestore
            val userData = User(
                id = user.uid,
                name = name,
                email = email,
                profileImageUrl = imageUrl,
                isActive = true,
                role = "citizen"
            )
            
            firestore.collection("users")
                .document(user.uid)
                .set(userData)
                .await()
            
            user
        } catch (e: Exception) {
            throw Exception("Failed to create user: ${e.message}")
        }
    }
    
    /**
     * Upload profile image with user context
     * @param context Android context
     * @param imageUri URI of the selected image
     * @param userId User ID
     * @param progressCallback Optional progress callback
     * @return Image URL from Cloudinary
     */
    suspend fun uploadProfileImage(
        context: Context,
        imageUri: Uri,
        userId: String,
        progressCallback: UploadProgressCallback? = null
    ): String {
        return try {
            val file = File(imageUri.path ?: "")
            if (file.exists()) {
                val result = getImageRepository(context).uploadProfileImage(file, userId, progressCallback)
                
                if (result.success) {
                    result.secureUrl ?: throw Exception("Failed to get secure URL")
                } else {
                    throw Exception(result.error ?: "Upload failed")
                }
            } else {
                throw Exception("File does not exist")
            }
        } catch (e: Exception) {
            throw Exception("Failed to upload profile image: ${e.message}")
        }
    }
    
    /**
     * Sign in user with email and password
     * @param email User email
     * @param password User password
     * @return Firebase user
     */
    suspend fun signInUser(email: String, password: String): FirebaseUser {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            authResult.user ?: throw Exception("Sign in failed")
        } catch (e: Exception) {
            throw Exception("Sign in failed: ${e.message}")
        }
    }
    
    /**
     * Get current user from Firestore
     * @param uid User ID
     * @return User data
     */
    suspend fun getCurrentUser(uid: String): User? {
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            document.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Get user role from Firestore
     * @param uid User ID
     * @return User role as a string
     */
    suspend fun getUserRole(uid: String): String? {
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            document.getString("role")
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Get user name from Firestore
     * @param uid User ID
     * @return User name as a string
     */
    suspend fun getUserName(uid: String): String? {
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            document.getString("name")
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Sign out current user
     */
    fun signOut() {
        firebaseAuth.signOut()
    }
    
    /**
     * Get current Firebase user
     */
    fun getCurrentFirebaseUser(): FirebaseUser? {
        return firebaseAuth.currentUser
    }
    
    /**
     * Check if user is signed in
     */
    fun isUserSignedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }
}
