package com.example.smartcitizenconnect.admin.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.data.model.User as Officer
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class ComplaintDetailsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _complaint = MutableLiveData<Complaint?>()
    val complaint: LiveData<Complaint?> = _complaint

    private val _officers = MutableLiveData<List<Officer>>()
    val officers: LiveData<List<Officer>> = _officers

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _updateSuccess = MutableLiveData<Boolean>()
    val updateSuccess: LiveData<Boolean> = _updateSuccess

    fun fetchComplaint(complaintId: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Fetching complaint details for: $complaintId")
                db.collection("complaints").document(complaintId)
                    .get()
                    .addOnSuccessListener { document ->
                        if (document != null && document.exists()) {
                            Log.d(TAG, "Complaint document found: ${document.id}")
                            val complaint = document.toObject(Complaint::class.java)?.copy(id = document.id)
                            _complaint.postValue(complaint)
                            Log.d(TAG, "Complaint loaded: ${complaint?.title}")
                        } else {
                            Log.w(TAG, "Complaint document not found: $complaintId")
                            _error.postValue("Complaint not found")
                        }
                    }
                    .addOnFailureListener { exception ->
                        Log.e(TAG, "Failed to fetch complaint: ${exception.message}", exception)
                        _error.postValue("Failed to fetch complaint: ${exception.message}")
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in fetchComplaint: ${e.message}", e)
                _error.postValue(e.message)
            }
        }
    }

    fun fetchOfficers() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Fetching officers...")
                db.collection("officers")
                    .get()
                    .addOnSuccessListener { result ->
                        Log.d(TAG, "Found ${result.size()} officers")
                        val officerList = result.documents.mapNotNull { document ->
                            document.toObject(Officer::class.java)?.copy(id = document.id)
                        }
                        _officers.postValue(officerList)
                    }
                    .addOnFailureListener { exception ->
                        Log.e(TAG, "Failed to fetch officers: ${exception.message}", exception)
                        _error.postValue("Failed to fetch officers: ${exception.message}")
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in fetchOfficers: ${e.message}", e)
                _error.postValue(e.message)
            }
        }
    }

    fun updateComplaint(complaintId: String, updates: Map<String, Any>) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Updating complaint $complaintId with: $updates")
                db.collection("complaints").document(complaintId)
                    .update(updates)
                    .addOnSuccessListener {
                        Log.d(TAG, "Complaint updated successfully")
                        _updateSuccess.postValue(true)
                    }
                    .addOnFailureListener { exception ->
                        Log.e(TAG, "Failed to update complaint: ${exception.message}", exception)
                        _error.postValue("Failed to update complaint: ${exception.message}")
                        _updateSuccess.postValue(false)
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in updateComplaint: ${e.message}", e)
                _error.postValue(e.message)
                _updateSuccess.postValue(false)
            }
        }
    }

    companion object {
        private const val TAG = "ComplaintDetailsVM"
    }
}
