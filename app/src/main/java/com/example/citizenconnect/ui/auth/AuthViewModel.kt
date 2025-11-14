package com.example.smartcitizenconnect.ui.auth

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcitizenconnect.data.model.User
import com.example.smartcitizenconnect.utils.AuthUtils
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for authentication operations
 */
class AuthViewModel : ViewModel() {
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    /**
     * Register new user
     */
    fun registerUser(name: String, email: String, password: String, profileImageUri: Uri?) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _authState.value = AuthState.Loading
                
                // Upload profile image if provided
                val imageUrl = if (profileImageUri != null) {
                    // Note: Context needs to be passed from the calling activity
                    // This is a simplified version - in practice, you'd pass context
                    AuthUtils.uploadImageToCloudinary(
                        context = android.app.Application(), // This should be passed from activity
                        imageUri = profileImageUri
                    )
                } else {
                    ""
                }
                
                // Create Firebase user
                val firebaseUser = AuthUtils.createFirebaseUser(email, password, name, imageUrl)
                
                // Get user data from Firestore
                val user = AuthUtils.getCurrentUser(firebaseUser.uid)
                
                _currentUser.value = user

                _authState.value = AuthState.Success(firebaseUser, user?.role)
                
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Sign in user
     */
    fun signInUser(email: String, password: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _authState.value = AuthState.Loading
                
                val firebaseUser = AuthUtils.signInUser(email, password)
                val user = AuthUtils.getCurrentUser(firebaseUser.uid)
                val role = AuthUtils.getUserRole(firebaseUser.uid)
                
                _currentUser.value = user
                _authState.value = AuthState.Success(firebaseUser, role)
                
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Sign in failed")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Sign out user
     */
    fun signOut() {
        AuthUtils.signOut()
        _currentUser.value = null
        _authState.value = AuthState.Idle
    }
    
    /**
     * Check if user is signed in
     */
    fun checkAuthState() {
        val firebaseUser = AuthUtils.getCurrentFirebaseUser()
        if (firebaseUser != null) {
            viewModelScope.launch {
                val user = AuthUtils.getCurrentUser(firebaseUser.uid)
_authState.value = AuthState.Success(firebaseUser, user?.role)
            }
        } else {
            _authState.value = AuthState.Idle
        }
    }
}

/**
 * Authentication state sealed class
 */
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: FirebaseUser, val role: String?) : AuthState()
    data class Error(val message: String) : AuthState()
}
