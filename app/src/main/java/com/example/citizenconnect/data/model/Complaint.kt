package com.example.smartcitizenconnect.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/**
 * Complaint data model for Firestore
 */
data class Complaint(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val photoUrl: String = "",
    val location: Location = Location(),
    val status: String = ComplaintStatus.PENDING.value,
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null,
    val assignedTo: String? = null, // Officer ID
    val priority: String = Priority.MEDIUM.value,
    val wardId: String? = null,
    val tags: List<String> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val attachments: List<Attachment> = emptyList(),
    // Status update approval fields
    val pendingStatusUpdate: String? = null, // New status waiting for citizen approval
    val statusUpdateRequestedBy: String? = null, // Officer ID who requested the update
    val statusUpdateRequestedAt: Timestamp? = null,
    val statusApprovalRequired: Boolean = false
)

/**
 * Location data model
 */
data class Location(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val country: String = "",
    val postalCode: String = ""
)



/**
 * Comment data model
 */
data class Comment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val text: String = "",
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    val isOfficial: Boolean = false // True if comment is from an officer/admin
)

/**
 * Attachment data model
 */
data class Attachment(
    val id: String = "",
    val fileName: String = "",
    val fileUrl: String = "",
    val fileType: String = "",
    val fileSize: Long = 0,
    @ServerTimestamp
    val uploadedAt: Timestamp? = null
)

/**
 * Complaint status enum
 */
enum class ComplaintStatus(val value: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    REJECTED("Rejected"),
    CLOSED("Closed")
}

/**
 * Priority level enum
 */
enum class Priority(val value: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    URGENT("Urgent")
}


