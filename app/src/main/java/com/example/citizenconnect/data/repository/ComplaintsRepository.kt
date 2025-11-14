package com.example.smartcitizenconnect.data.repository

import android.app.Application
import android.content.Context
import android.util.Log
import com.example.smartcitizenconnect.data.model.Complaint
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.Locale

/**
 * Repository for managing complaints data
 */
class ComplaintsRepository(private val context: Context) {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val complaintsCollection = firestore.collection("complaints")
    
    init {
        // Ensure Firebase is initialized
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
    }
    
    /**
     * Get all complaints for a specific user
     */
    suspend fun getUserComplaints(userId: String): List<Complaint> {
        return try {
            Log.d(TAG, "Fetching complaints for user: $userId")
            val snapshot = complaintsCollection
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            Log.d(TAG, "Found ${snapshot.size()} complaints for user $userId")
            val complaints = snapshot.documents.mapNotNull { document ->
                try {
                    Log.d(TAG, "Processing complaint document: ${document.id}")
                    document.toObject(Complaint::class.java)?.copy(id = document.id)
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing complaint document ${document.id}: ${e.message}", e)
                    null
                }
            }
            Log.d(TAG, "Successfully parsed ${complaints.size} complaints")
            complaints
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch user complaints: ${e.message}", e)
            throw Exception("Failed to fetch user complaints: ${e.message}")
        }
    }
    
    companion object {
        private const val TAG = "ComplaintsRepository"
    }
    
    /**
     * Get complaint by ID
     */
    suspend fun getComplaintById(complaintId: String): Complaint? {
        return try {
            val document = complaintsCollection
                .document(complaintId)
                .get()
                .await()
            
            if (document.exists()) {
                document.toObject(Complaint::class.java)?.copy(id = document.id)
            } else {
                null
            }
        } catch (e: Exception) {
            throw Exception("Failed to fetch complaint: ${e.message}")
        }
    }
    
    /**
     * Get complaints by status
     */
    suspend fun getComplaintsByStatus(status: String): List<Complaint> {
        return try {
            val snapshot = complaintsCollection
                .whereEqualTo("status", status)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { document ->
                try {
                    document.toObject(Complaint::class.java)?.copy(id = document.id)
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            throw Exception("Failed to fetch complaints by status: ${e.message}")
        }
    }
    
    /**
     * Get complaints by category
     */
    suspend fun getComplaintsByCategory(category: String): List<Complaint> {
        return try {
            val snapshot = complaintsCollection
                .whereEqualTo("category", category)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { document ->
                try {
                    document.toObject(Complaint::class.java)?.copy(id = document.id)
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            throw Exception("Failed to fetch complaints by category: ${e.message}")
        }
    }
    
    /**
     * Get all complaints (for admin)
     */
    suspend fun getAllComplaints(): List<Complaint> {
        return try {
            val snapshot = complaintsCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { document ->
                try {
                    document.toObject(Complaint::class.java)?.copy(id = document.id)
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            throw Exception("Failed to fetch all complaints: ${e.message}")
        }
    }
    
    /**
     * Update complaint status
     */
    suspend fun updateComplaintStatus(complaintId: String, status: String): Boolean {
        return try {
            complaintsCollection
                .document(complaintId)
                .update("status", status)
                .await()
            true
        } catch (e: Exception) {
            throw Exception("Failed to update complaint status: ${e.message}")
        }
    }
    
    /**
     * Assign complaint to officer
     */
    suspend fun assignComplaint(complaintId: String, officerId: String): Boolean {
        return try {
            complaintsCollection
                .document(complaintId)
                .update("assignedTo", officerId)
                .await()
            true
        } catch (e: Exception) {
            throw Exception("Failed to assign complaint: ${e.message}")
        }
    }
    
    /**
     * Add comment to complaint
     */
    /**
     * Add a comment to a complaint in the comments subcollection
     */
    suspend fun addComment(complaintId: String, comment: String, userId: String): Boolean {
        return try {
            // Get user name from Firestore users collection
            val auth = FirebaseAuth.getInstance()
            val currentUserId = auth.currentUser?.uid
            
            var userName = "User"
            if (currentUserId != null) {
                try {
                    val userDoc = firestore.collection("users")
                        .document(currentUserId)
                        .get()
                        .await()
                    userName = userDoc.getString("name") ?: auth.currentUser?.displayName ?: auth.currentUser?.email ?: "User"
                } catch (e: Exception) {
                    // Fallback to auth display name or email
                    userName = auth.currentUser?.displayName ?: auth.currentUser?.email ?: "User"
                }
            }
            
            val commentData = hashMapOf(
                "text" to comment,
                "userId" to userId,
                "userName" to userName,
                "isOfficial" to false,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            
            complaintsCollection
                .document(complaintId)
                .collection("comments")
                .add(commentData)
                .await()
            true
        } catch (e: Exception) {
            throw Exception("Failed to add comment: ${e.message}")
        }
    }
    
    /**
     * Get comments for a complaint from the comments subcollection
     */
    suspend fun getComments(complaintId: String): List<com.example.smartcitizenconnect.data.model.Comment> {
        return try {
            val snapshot = complaintsCollection
                .document(complaintId)
                .collection("comments")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { doc ->
                try {
                    com.example.smartcitizenconnect.data.model.Comment(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        userName = doc.getString("userName") ?: "Unknown",
                        text = doc.getString("text") ?: "",
                        createdAt = doc.getTimestamp("createdAt"),
                        isOfficial = doc.getBoolean("isOfficial") ?: false
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            throw Exception("Failed to load comments: ${e.message}")
        }
    }
    
    /**
     * Approve status update request from officer
     */
    suspend fun approveStatusUpdate(complaintId: String): Boolean {
        return try {
            val docRef = complaintsCollection.document(complaintId)
            val complaint = docRef.get().await()
            val pendingStatus = complaint.getString("pendingStatusUpdate")
            
            if (pendingStatus != null) {
                val updates = hashMapOf<String, Any>(
                    "status" to pendingStatus,
                    "pendingStatusUpdate" to com.google.firebase.firestore.FieldValue.delete(),
                    "statusUpdateRequestedBy" to com.google.firebase.firestore.FieldValue.delete(),
                    "statusUpdateRequestedAt" to com.google.firebase.firestore.FieldValue.delete(),
                    "statusApprovalRequired" to false,
                    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            throw Exception("Failed to approve status update: ${e.message}")
        }
    }
    
    /**
     * Reject status update request from officer
     */
    suspend fun rejectStatusUpdate(complaintId: String): Boolean {
        return try {
            val updates = hashMapOf<String, Any>(
                "pendingStatusUpdate" to com.google.firebase.firestore.FieldValue.delete(),
                "statusUpdateRequestedBy" to com.google.firebase.firestore.FieldValue.delete(),
                "statusUpdateRequestedAt" to com.google.firebase.firestore.FieldValue.delete(),
                "statusApprovalRequired" to false,
                "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            complaintsCollection.document(complaintId).update(updates).await()
            true
        } catch (e: Exception) {
            throw Exception("Failed to reject status update: ${e.message}")
        }
    }
    
    /**
     * Get complaints count by status for a user
     */
    suspend fun getUserComplaintsCount(userId: String): Map<String, Int> {
        return try {
            val snapshot = complaintsCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            val complaints = snapshot.documents.mapNotNull { document ->
                try {
                    document.toObject(Complaint::class.java)
                } catch (e: Exception) {
                    null
                }
            }
            
            mapOf(
                "total" to complaints.size,
                "pending" to complaints.count { it.status.lowercase(Locale.getDefault()) == "pending" },
                "in_progress" to complaints.count { it.status.lowercase(Locale.getDefault()) == "in progress" },
                "resolved" to complaints.count { it.status.lowercase(Locale.getDefault()) == "resolved" },
                "rejected" to complaints.count { it.status.lowercase(Locale.getDefault()) == "rejected" }
            )
        } catch (e: Exception) {
            throw Exception("Failed to get complaints count: ${e.message}")
        }
    }
}

