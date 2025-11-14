package com.example.smartcitizenconnect.ui.complaints

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.data.model.ComplaintStatus
import com.example.smartcitizenconnect.data.repository.ComplaintsRepository
import com.google.firebase.auth.FirebaseAuth
import java.util.Locale
import kotlinx.coroutines.launch

/**
 * ViewModel for managing user complaints data
 */
class MyComplaintsViewModel(context: Context) : ViewModel() {
    
    private val complaintsRepository = ComplaintsRepository(context)
    private val firebaseAuth = FirebaseAuth.getInstance()
    
    private val _complaints = MutableLiveData<List<Complaint>>()
    val complaints: LiveData<List<Complaint>> = _complaints
    
    private val _filteredComplaints = MutableLiveData<List<Complaint>>()
    val filteredComplaints: LiveData<List<Complaint>> = _filteredComplaints
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    private val _isEmpty = MutableLiveData<Boolean>()
    val isEmpty: LiveData<Boolean> = _isEmpty
    
    private var currentFilter = "all"
    
    init {
        loadComplaints()
    }
    
    /**
     * Load complaints for current user
     */
    fun loadComplaints() {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            _error.value = "User not authenticated"
            return
        }
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                
                Log.d("MyComplaintsViewModel", "Loading complaints for user: ${currentUser.uid}")
                val userComplaints = complaintsRepository.getUserComplaints(currentUser.uid)
                Log.d("MyComplaintsViewModel", "Loaded ${userComplaints.size} complaints")
                _complaints.value = userComplaints
                _isEmpty.value = userComplaints.isEmpty()
                
                // Apply current filter
                applyFilter(currentFilter)
                
            } catch (e: Exception) {
                Log.e("MyComplaintsViewModel", "Error loading complaints", e)
                _error.value = "Failed to load complaints: ${e.message}"
                _complaints.value = emptyList()
                _isEmpty.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Refresh complaints
     */
    fun refreshComplaints() {
        loadComplaints()
    }
    
    /**
     * Filter complaints by status
     */
    fun filterComplaints(status: String) {
        currentFilter = status
        applyFilter(status)
    }
    
    /**
     * Apply filter to complaints
     */
    private fun applyFilter(status: String) {
        val allComplaints = _complaints.value ?: emptyList()
        
        val filtered = when (status.lowercase(Locale.getDefault())) {
            "all" -> allComplaints
            "pending" -> allComplaints.filter { it.status.lowercase() == "pending" }
            "in progress" -> allComplaints.filter { it.status.lowercase() == "in progress" }
            "resolved" -> allComplaints.filter { it.status.lowercase() == "resolved" }
            "rejected" -> allComplaints.filter { it.status.lowercase() == "rejected" }
            else -> allComplaints
        }
        
        _filteredComplaints.value = filtered
        _isEmpty.value = filtered.isEmpty()
    }
    
    /**
     * Get complaint by ID
     */
    fun getComplaintById(complaintId: String): Complaint? {
        return _complaints.value?.find { it.id == complaintId }
    }
    
    /**
     * Get complaints count by status
     */
    fun getComplaintsCountByStatus(): Map<String, Int> {
        val allComplaints = _complaints.value ?: emptyList()
        
        return mapOf(
            "all" to allComplaints.size,
            "pending" to allComplaints.count { it.status.lowercase() == "pending" },
            "in progress" to allComplaints.count { it.status.lowercase() == "in progress" },
            "resolved" to allComplaints.count { it.status.lowercase() == "resolved" },
            "rejected" to allComplaints.count { it.status.lowercase() == "rejected" }
        )
    }
    
    /**
     * Clear error
     */
    fun clearError() {
        _error.value = null
    }
    
    /**
     * Factory for creating MyComplaintsViewModel with context
     */
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MyComplaintsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MyComplaintsViewModel(context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

