package com.example.smartcitizenconnect.officer

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import android.util.Log
import com.example.smartcitizenconnect.data.model.Complaint
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class OfficerViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    // Context is needed to access SharedPreferences
    private lateinit var context: Context
    
    private var currentOfficerId: String? = null

    private val _complaints = MutableLiveData<List<Complaint>>()
    val complaints: LiveData<List<Complaint>> = _complaints

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    fun setContext(ctx: Context) {
        this.context = ctx
    }
    
    fun setOfficerId(officerId: String) {
        this.currentOfficerId = officerId
        Log.d(TAG, "Officer ID set to: $officerId")
    }

    fun fetchAssignedComplaints() {
        if (currentOfficerId == null) {
            Log.e(TAG, "Officer ID is null")
            _error.value = "Officer ID not set"
            return
        }

        Log.d(TAG, "Fetching complaints assigned to: $currentOfficerId")

        db.collection("complaints")
            .whereEqualTo("assignedTo", currentOfficerId)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error fetching assigned complaints: ${error.message}", error)
                    _error.value = error.message
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val complaintsList = snapshot.documents.mapNotNull { doc ->
                        try {
                            doc.toObject(Complaint::class.java)?.copy(id = doc.id)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing complaint: ${e.message}", e)
                            null
                        }
                    }
                    Log.d(TAG, "Fetched ${complaintsList.size} assigned complaints")
                    _complaints.value = complaintsList
                } else {
                    _complaints.value = emptyList()
                }
            }
    }

    fun fetchAllComplaints() {
        Log.d(TAG, "Fetching all complaints")

        db.collection("complaints")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error fetching all complaints: ${error.message}", error)
                    _error.value = error.message
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val complaintsList = snapshot.documents.mapNotNull { doc ->
                        try {
                            doc.toObject(Complaint::class.java)?.copy(id = doc.id)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing complaint: ${e.message}", e)
                            null
                        }
                    }
                    Log.d(TAG, "Fetched ${complaintsList.size} complaints")
                    _complaints.value = complaintsList
                } else {
                    _complaints.value = emptyList()
                }
            }
    }

    fun updateComplaintStatus(complaintId: String, newStatus: String, comment: String? = null) {
        Log.d(TAG, "Updating complaint $complaintId to status: $newStatus")

        val updates = hashMapOf<String, Any>(
            "status" to newStatus,
            "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )

        db.collection("complaints")
            .document(complaintId)
            .update(updates)
            .addOnSuccessListener {
                Log.d(TAG, "Complaint status updated successfully")
                
                // Add comment if provided
                comment?.let {
                    addComment(complaintId, "Status updated to $newStatus. $it")
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error updating complaint status: ${e.message}", e)
                _error.value = e.message
            }
    }

    fun addComment(complaintId: String, commentText: String) {
        // Get officer info from SharedPreferences instead of Firebase Auth
        val sharedPreferences = context.getSharedPreferences("OfficerPrefs", Context.MODE_PRIVATE)
        val officerId = sharedPreferences.getString("officerId", null)
        val officerName = sharedPreferences.getString("officerName", "Officer")

        if (officerId == null) {
            _error.value = "Officer not authenticated"
            return
        }

        Log.d(TAG, "Adding comment to complaint: $complaintId by officer: $officerId")

        val comment = hashMapOf(
            "userId" to officerId,
            "userName" to officerName,
            "text" to commentText,
            "isOfficial" to true,
            "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )

        db.collection("complaints")
            .document(complaintId)
            .collection("comments")
            .add(comment)
            .addOnSuccessListener {
                Log.d(TAG, "Comment added successfully")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error adding comment: ${e.message}", e)
                _error.value = e.message
            }
    }

    companion object {
        private const val TAG = "OfficerViewModel"
    }
}
