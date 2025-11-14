package com.example.smartcitizenconnect.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/**
 * Assignment data model for Firestore
 */
data class Assignment(
    @DocumentId
    val id: String = "",
    val complaintId: String = "",
    val assignedTo: String = "", // Officer ID
    val assignedBy: String = "", // Admin ID
    val status: AssignmentStatus = AssignmentStatus.PENDING,
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Timestamp? = null,
    val notes: String = "",
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null,
    val completedAt: Timestamp? = null
)

/**
 * Assignment status enum
 */
enum class AssignmentStatus(val value: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    REJECTED("Rejected")
}

/**
 * Officer data model
 */
data class Officer(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val department: String = "",
    val designation: String = "",
    val wardId: String? = null,
    val isActive: Boolean = true,
    val statistics: OfficerStatistics = OfficerStatistics(),
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null
)

/**
 * Officer statistics data model
 */
data class OfficerStatistics(
    val totalAssignments: Int = 0,
    val completedAssignments: Int = 0,
    val averageCompletionTime: Double = 0.0, // in hours
    val rating: Double = 0.0, // 1-5 scale
    val lastUpdated: Timestamp? = null
)



