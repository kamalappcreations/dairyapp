package com.example.dairy_app.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

@Keep
data class OTPVerification(
    @DocumentId
    val id: String = "",
    val email: String? = null,
    val phone: String? = null,
    val otp: String = "",
    val type: String = "", // "registration" or "login"
    val createdAt: Timestamp? = null,
    val expiresAt: Timestamp? = null,
    val verified: Boolean = false,
    val attempts: Int = 0,
    val userId: String? = null
) 