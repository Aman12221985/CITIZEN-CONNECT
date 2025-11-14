package com.example.smartcitizenconnect.data.model

import com.google.firebase.firestore.DocumentId

data class User(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "citizen",
    val category: String? = null,  // Officer category (e.g., "Water Supply")
    val profileImageUrl: String = "",
    val isActive: Boolean = true
)
