package com.example.smartcitizenconnect.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/**
 * Ward data model for Firestore
 */
data class Ward(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val boundary: WardBoundary = WardBoundary(),
    val wardOfficer: WardOfficer = WardOfficer(),
    val statistics: WardStatistics = WardStatistics(),
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null,
    val isActive: Boolean = true
)

/**
 * Ward boundary data model
 */
data class WardBoundary(
    val coordinates: List<Location> = emptyList(),
    val center: Location = Location(),
    val area: Double = 0.0 // in square kilometers
)

/**
 * Ward officer data model
 */
data class WardOfficer(
    val officerId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = ""
)

/**
 * Ward statistics data model
 */
data class WardStatistics(
    val totalComplaints: Int = 0,
    val pendingComplaints: Int = 0,
    val resolvedComplaints: Int = 0,
    val averageResolutionTime: Double = 0.0, // in hours
    val lastUpdated: Timestamp? = null
)



