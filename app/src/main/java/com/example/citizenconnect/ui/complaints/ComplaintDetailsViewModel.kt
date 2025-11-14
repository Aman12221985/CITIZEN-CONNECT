package com.example.smartcitizenconnect.ui.complaints

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.data.model.Comment
import com.example.smartcitizenconnect.data.repository.ComplaintsRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for managing complaint details
 */
class ComplaintDetailsViewModel(context: Context) : ViewModel() {
    
    private val complaintsRepository = ComplaintsRepository(context)
    
    private val _complaint = MutableLiveData<Complaint?>()
    val complaint: LiveData<Complaint?> = _complaint
    
    private val _comments = MutableLiveData<List<Comment>>()
    val comments: LiveData<List<Comment>> = _comments
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    /**
     * Load complaint by ID and its comments
     */
    fun loadComplaint(complaintId: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                
                val complaint = complaintsRepository.getComplaintById(complaintId)
                _complaint.value = complaint
                
                if (complaint == null) {
                    _error.value = "Complaint not found"
                } else {
                    // Load comments separately
                    loadComments(complaintId)
                }
                
            } catch (e: Exception) {
                _error.value = "Failed to load complaint: ${e.message}"
                _complaint.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Load comments for a complaint
     */
    fun loadComments(complaintId: String) {
        viewModelScope.launch {
            try {
                val comments = complaintsRepository.getComments(complaintId)
                _comments.value = comments
            } catch (e: Exception) {
                // Don't set error for comments loading failure
                _comments.value = emptyList()
            }
        }
    }
    
    /**
     * Add a comment to the complaint
     */
    fun addComment(complaintId: String, commentText: String) {
        viewModelScope.launch {
            try {
                val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
                complaintsRepository.addComment(complaintId, commentText, userId)
                // Reload comments after adding
                loadComments(complaintId)
            } catch (e: Exception) {
                _error.value = "Failed to add comment: ${e.message}"
            }
        }
    }
    
    /**
     * Approve status update request
     */
    fun approveStatusUpdate(complaintId: String) {
        viewModelScope.launch {
            try {
                complaintsRepository.approveStatusUpdate(complaintId)
                // Reload complaint to show updated status
                loadComplaint(complaintId)
            } catch (e: Exception) {
                _error.value = "Failed to approve status update: ${e.message}"
            }
        }
    }
    
    /**
     * Reject status update request
     */
    fun rejectStatusUpdate(complaintId: String) {
        viewModelScope.launch {
            try {
                complaintsRepository.rejectStatusUpdate(complaintId)
                // Reload complaint to hide approval card
                loadComplaint(complaintId)
            } catch (e: Exception) {
                _error.value = "Failed to reject status update: ${e.message}"
            }
        }
    }
    
    /**
     * Refresh complaint data
     */
    fun refreshComplaint(complaintId: String) {
        loadComplaint(complaintId)
    }
    
    /**
     * Clear error
     */
    fun clearError() {
        _error.value = null
    }
    
    /**
     * Factory for creating ComplaintDetailsViewModel with context
     */
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ComplaintDetailsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ComplaintDetailsViewModel(context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

