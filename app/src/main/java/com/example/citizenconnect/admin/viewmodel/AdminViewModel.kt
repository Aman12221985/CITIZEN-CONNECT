package com.example.smartcitizenconnect.admin.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcitizenconnect.data.model.Complaint
import com.example.smartcitizenconnect.data.model.User as Officer
import com.example.smartcitizenconnect.admin.model.Ward
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _complaints = MutableLiveData<List<Complaint>>()
    val complaints: LiveData<List<Complaint>> = _complaints

    private val _officers = MutableLiveData<List<Officer>>()
    val officers: LiveData<List<Officer>> = _officers

    private val _wards = MutableLiveData<List<Ward>>()
    val wards: LiveData<List<Ward>> = _wards

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun fetchComplaints() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Fetching all complaints for admin...")
                db.collection("complaints")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener { result ->
                        Log.d(TAG, "Firestore query successful, found ${result.size()} documents")
                        val complaintList = result.map { document ->
                            Log.d(TAG, "Processing complaint: ${document.id}")
                            document.toObject(Complaint::class.java).copy(id = document.id)
                        }
                        Log.d(TAG, "Successfully parsed ${complaintList.size} complaints")
                        _complaints.postValue(complaintList)
                    }
                    .addOnFailureListener { exception ->
                        Log.e(TAG, "Failed to fetch complaints: ${exception.message}", exception)
                        _error.postValue("Failed to fetch complaints: ${exception.message}")
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in fetchComplaints: ${e.message}", e)
                _error.postValue(e.message)
            }
        }
    }

    companion object {
        private const val TAG = "AdminViewModel"
    }

    fun fetchOfficers() {
        viewModelScope.launch {
            try {
                db.collection("users")
                    .whereEqualTo("role", "officer")
                    .get()
                    .addOnSuccessListener { result ->
                        val officerList = result.map { document ->
                            document.toObject(Officer::class.java).copy(id = document.id)
                        }
                        _officers.postValue(officerList)
                    }
                    .addOnFailureListener { exception ->
                        _error.postValue("Failed to fetch officers: ${exception.message}")
                    }
            } catch (e: Exception) {
                _error.postValue(e.message)
            }
        }
    }

    fun fetchWards() {
        viewModelScope.launch {
            try {
                db.collection("wards")
                    .get()
                    .addOnSuccessListener { result ->
                        val wardList = result.map { document ->
                            document.toObject(Ward::class.java).copy(id = document.id)
                        }
                        _wards.postValue(wardList)
                    }
                    .addOnFailureListener { exception ->
                        _error.postValue("Failed to fetch wards: ${exception.message}")
                    }
            } catch (e: Exception) {
                _error.postValue(e.message)
            }
        }
    }
}
