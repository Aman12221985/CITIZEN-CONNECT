package com.example.smartcitizenconnect.admin.model

import java.util.Date

data class Complaint(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val status: String = "",
    val priority: String = "",
    val createdAt: Date? = null,
    val updatedAt: Date? = null,
    val userId: String = "",
    val assignedTo: String? = null,
    val wardId: String? = null,
    val photoUrl: String? = null,
    val location: Location? = null,
    val attachments: List<String>? = null,
    val comments: List<String>? = null,
    val tags: List<String>? = null
)

data class Location(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val address: String = "",
    val country: String? = null,
    val city: String? = null,
    val postalCode: String? = null,
    val state: String? = null
)
