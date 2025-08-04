package com.example.dairy_app.data.remote

import com.example.dairy_app.data.model.OTPVerification
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OTPService @Inject constructor(
    private val functions: FirebaseFunctions
) {
    
    /**
     * Generate OTP for registration or login
     */
    suspend fun generateOTP(
        email: String? = null,
        phone: String? = null,
        type: String // "registration" or "login"
    ): Result<Map<String, Any>> {
        return try {
            println("OTPService: Generating OTP for $type")
            println("OTPService: Email: $email, Phone: $phone")

            val data = mutableMapOf<String, Any>()
            if (email != null) data["email"] = email
            if (phone != null) data["phone"] = phone
            data["type"] = type

            val result = functions
                .getHttpsCallable("generateOTP")
                .call(data)
                .await()

            val resultData = result.data as? Map<String, Any>
            if (resultData != null && resultData["success"] == true) {
                println("OTPService: OTP generated successfully")
                Result.success(resultData)
            } else {
                val errorMessage = resultData?.get("message") as? String ?: "Unknown error"
                println("OTPService: OTP generation failed: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            println("OTPService: OTP generation exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Verify OTP
     */
    suspend fun verifyOTP(
        otpId: String,
        otp: String
    ): Result<Map<String, Any>> {
        return try {
            println("OTPService: Verifying OTP")
            println("OTPService: OTP ID: $otpId, OTP: $otp")

            val data = mapOf(
                "otpId" to otpId,
                "otp" to otp
            )

            val result = functions
                .getHttpsCallable("verifyOTP")
                .call(data)
                .await()

            val resultData = result.data as? Map<String, Any>
            if (resultData != null && resultData["success"] == true) {
                println("OTPService: OTP verified successfully")
                Result.success(resultData)
            } else {
                val errorMessage = resultData?.get("message") as? String ?: "Unknown error"
                println("OTPService: OTP verification failed: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            println("OTPService: OTP verification exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Resend OTP
     */
    suspend fun resendOTP(otpId: String): Result<Map<String, Any>> {
        return try {
            println("OTPService: Resending OTP")
            println("OTPService: OTP ID: $otpId")

            val data = mapOf("otpId" to otpId)

            val result = functions
                .getHttpsCallable("resendOTP")
                .call(data)
                .await()

            val resultData = result.data as? Map<String, Any>
            if (resultData != null && resultData["success"] == true) {
                println("OTPService: OTP resent successfully")
                Result.success(resultData)
            } else {
                val errorMessage = resultData?.get("message") as? String ?: "Unknown error"
                println("OTPService: OTP resend failed: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            println("OTPService: OTP resend exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }
} 