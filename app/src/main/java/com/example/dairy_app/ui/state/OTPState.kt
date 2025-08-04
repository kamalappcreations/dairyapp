package com.example.dairy_app.ui.state

sealed class OTPState {
    object Idle : OTPState()
    object Loading : OTPState()
    data class Success(val otpId: String, val message: String) : OTPState()
    data class Error(val message: String) : OTPState()
}

sealed class OTPVerificationState {
    object Idle : OTPVerificationState()
    object Loading : OTPVerificationState()
    data class Success(val message: String) : OTPVerificationState()
    data class Error(val message: String) : OTPVerificationState()
}

data class OTPData(
    val otpId: String = "",
    val email: String? = null,
    val phone: String? = null,
    val type: String = "",
    val otp: String = ""
) 