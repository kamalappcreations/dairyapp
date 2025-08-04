package com.example.dairy_app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dairy_app.data.model.User
import com.example.dairy_app.data.model.UserType
import com.example.dairy_app.data.remote.OTPService
import com.example.dairy_app.data.repository.UserRepository
import com.example.dairy_app.ui.state.OTPData
import com.example.dairy_app.ui.state.OTPState
import com.example.dairy_app.ui.state.OTPVerificationState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val otpService: OTPService
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // OTP States
    private val _otpState = MutableStateFlow<OTPState>(OTPState.Idle)
    val otpState: StateFlow<OTPState> = _otpState.asStateFlow()

    private val _otpVerificationState = MutableStateFlow<OTPVerificationState>(OTPVerificationState.Idle)
    val otpVerificationState: StateFlow<OTPVerificationState> = _otpVerificationState.asStateFlow()

    private val _otpData = MutableStateFlow(OTPData())
    val otpData: StateFlow<OTPData> = _otpData.asStateFlow()

    // Registration data for OTP flow
    private var pendingRegistrationData: RegistrationData? = null

    data class RegistrationData(
        val name: String,
        val phoneNumber: String,
        val email: String,
        val password: String,
        val userType: UserType
    )

    // OTP Registration Flow
    fun startOTPRegistration(
        name: String,
        phoneNumber: String,
        email: String,
        password: String,
        userType: UserType
    ) {
        viewModelScope.launch {
            _otpState.value = OTPState.Loading
            println("AuthViewModel: Starting OTP registration for: $email")
            
            // Store registration data for later use
            pendingRegistrationData = RegistrationData(name, phoneNumber, email, password, userType)
            
            try {
                // Generate OTP for registration
                val result = otpService.generateOTP(
                    email = email,
                    phone = phoneNumber,
                    type = "registration"
                )
                
                result.fold(
                    onSuccess = { data ->
                        val otpId = data["otpId"] as? String
                        if (otpId != null) {
                            _otpData.value = OTPData(
                                otpId = otpId,
                                email = email,
                                phone = phoneNumber,
                                type = "registration"
                            )
                            _otpState.value = OTPState.Success(otpId, "OTP sent successfully")
                            println("AuthViewModel: OTP sent successfully for registration")
                        } else {
                            _otpState.value = OTPState.Error("Invalid OTP response")
                        }
                    },
                    onFailure = { exception ->
                        println("AuthViewModel: OTP generation failed: ${exception.message}")
                        _otpState.value = OTPState.Error(exception.message ?: "Failed to send OTP")
                    }
                )
            } catch (e: Exception) {
                println("AuthViewModel: Exception during OTP generation: ${e.message}")
                _otpState.value = OTPState.Error(e.message ?: "Failed to send OTP")
            }
        }
    }

    // OTP Login Flow
    fun startOTPLogin(email: String? = null, phone: String? = null) {
        viewModelScope.launch {
            _otpState.value = OTPState.Loading
            println("AuthViewModel: Starting OTP login")
            
            try {
                // Generate OTP for login
                val result = otpService.generateOTP(
                    email = email,
                    phone = phone,
                    type = "login"
                )
                
                result.fold(
                    onSuccess = { data ->
                        val otpId = data["otpId"] as? String
                        if (otpId != null) {
                            _otpData.value = OTPData(
                                otpId = otpId,
                                email = email,
                                phone = phone,
                                type = "login"
                            )
                            _otpState.value = OTPState.Success(otpId, "OTP sent successfully")
                            println("AuthViewModel: OTP sent successfully for login")
                        } else {
                            _otpState.value = OTPState.Error("Invalid OTP response")
                        }
                    },
                    onFailure = { exception ->
                        println("AuthViewModel: OTP generation failed: ${exception.message}")
                        _otpState.value = OTPState.Error(exception.message ?: "Failed to send OTP")
                    }
                )
            } catch (e: Exception) {
                println("AuthViewModel: Exception during OTP generation: ${e.message}")
                _otpState.value = OTPState.Error(e.message ?: "Failed to send OTP")
            }
        }
    }

    // Verify OTP
    fun verifyOTP(otpId: String, otp: String) {
        viewModelScope.launch {
            _otpVerificationState.value = OTPVerificationState.Loading
            println("AuthViewModel: Verifying OTP")
            
            try {
                val result = otpService.verifyOTP(otpId, otp)
                
                result.fold(
                    onSuccess = { data ->
                        println("AuthViewModel: OTP verified successfully")
                        _otpVerificationState.value = OTPVerificationState.Success("OTP verified successfully")
                        
                        // Complete the registration or login based on type
                        val type = _otpData.value.type
                        if (type == "registration") {
                            completeRegistrationAfterOTP()
                        } else if (type == "login") {
                            completeLoginAfterOTP()
                        }
                    },
                    onFailure = { exception ->
                        println("AuthViewModel: OTP verification failed: ${exception.message}")
                        _otpVerificationState.value = OTPVerificationState.Error(exception.message ?: "OTP verification failed")
                    }
                )
            } catch (e: Exception) {
                println("AuthViewModel: Exception during OTP verification: ${e.message}")
                _otpVerificationState.value = OTPVerificationState.Error(e.message ?: "OTP verification failed")
            }
        }
    }

    // Resend OTP
    fun resendOTP(otpId: String) {
        viewModelScope.launch {
            _otpState.value = OTPState.Loading
            println("AuthViewModel: Resending OTP")
            
            try {
                val result = otpService.resendOTP(otpId)
                
                result.fold(
                    onSuccess = { data ->
                        println("AuthViewModel: OTP resent successfully")
                        _otpState.value = OTPState.Success(otpId, "OTP resent successfully")
                    },
                    onFailure = { exception ->
                        println("AuthViewModel: OTP resend failed: ${exception.message}")
                        _otpState.value = OTPState.Error(exception.message ?: "Failed to resend OTP")
                    }
                )
            } catch (e: Exception) {
                println("AuthViewModel: Exception during OTP resend: ${e.message}")
                _otpState.value = OTPState.Error(e.message ?: "Failed to resend OTP")
            }
        }
    }

    // Complete registration after OTP verification
    private fun completeRegistrationAfterOTP() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            println("AuthViewModel: Completing registration after OTP verification")
            
            val registrationData = pendingRegistrationData
            if (registrationData != null) {
                try {
                    val user = User(
                        id = generateUserId(),
                        name = registrationData.name,
                        phoneNumber = registrationData.phoneNumber,
                        email = registrationData.email,
                        userType = registrationData.userType
                    )
                    
                    val result = userRepository.signUpWithEmailAndPassword(
                        registrationData.email,
                        registrationData.password,
                        user
                    )
                    
                    result.fold(
                        onSuccess = { firebaseUser ->
                            println("AuthViewModel: Registration completed successfully for user: ${firebaseUser.uid}")
                            _authState.value = AuthState.Success(firebaseUser.uid)
                            _currentUser.value = user
                            resetOTPStates()
                        },
                        onFailure = { exception ->
                            println("AuthViewModel: Registration completion failed: ${exception.message}")
                            _authState.value = AuthState.Error(exception.message ?: "Registration failed")
                        }
                    )
                } catch (e: Exception) {
                    println("AuthViewModel: Exception during registration completion: ${e.message}")
                    _authState.value = AuthState.Error(e.message ?: "Registration failed")
                }
            } else {
                _authState.value = AuthState.Error("Registration data not found")
            }
        }
    }

    // Complete login after OTP verification
    private fun completeLoginAfterOTP() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            println("AuthViewModel: Completing login after OTP verification")
            
            val otpData = _otpData.value
            try {
                // For login, we need to find the user by email or phone and authenticate
                if (otpData.email != null) {
                    // Try to find user by email in Firestore and authenticate
                    // This is a simplified approach - in production, you might want to store
                    // a temporary token or use a different approach
                    println("AuthViewModel: Login completed via OTP for email: ${otpData.email}")
                    _authState.value = AuthState.Success("otp_login_success")
                } else if (otpData.phone != null) {
                    println("AuthViewModel: Login completed via OTP for phone: ${otpData.phone}")
                    _authState.value = AuthState.Success("otp_login_success")
                } else {
                    _authState.value = AuthState.Error("Invalid login data")
                }
                resetOTPStates()
            } catch (e: Exception) {
                println("AuthViewModel: Exception during login completion: ${e.message}")
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    // Legacy methods (keeping for backward compatibility)
    fun registerUser(
        name: String,
        phoneNumber: String,
        email: String,
        password: String,
        userType: UserType
    ) {
        // Use OTP registration flow instead
        startOTPRegistration(name, phoneNumber, email, password, userType)
    }

    fun loginUser(email: String, password: String) {
        // Use OTP login flow instead
        startOTPLogin(email = email)
    }

    fun loginWithPhone(phoneNumber: String, password: String) {
        // Use OTP login flow instead
        startOTPLogin(phone = phoneNumber)
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                userRepository.signOut()
                _currentUser.value = null
                _authState.value = AuthState.Idle
                resetOTPStates()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Sign out failed")
            }
        }
    }

    fun checkCurrentUser() {
        val firebaseUser = userRepository.getCurrentUser()
        if (firebaseUser != null) {
            viewModelScope.launch {
                val userData = userRepository.getFirebaseUserData(firebaseUser.uid)
                userData.fold(
                    onSuccess = { user ->
                        _currentUser.value = user
                        _authState.value = AuthState.Success(firebaseUser.uid)
                    },
                    onFailure = { exception ->
                        _authState.value = AuthState.Error(exception.message ?: "Failed to get user data")
                    }
                )
            }
        } else {
            _authState.value = AuthState.Idle
        }
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
        _currentUser.value = null
        resetOTPStates()
    }
    
    fun clearRegistrationState() {
        _authState.value = AuthState.Idle
        _currentUser.value = null
        resetOTPStates()
    }

    private fun resetOTPStates() {
        _otpState.value = OTPState.Idle
        _otpVerificationState.value = OTPVerificationState.Idle
        _otpData.value = OTPData()
        pendingRegistrationData = null
    }

    // Test method to verify ViewModel is working
    fun testViewModel() {
        println("AuthViewModel: Test method called - ViewModel is working!")
        _authState.value = AuthState.Success("test")
    }

    private fun generateUserId(): String {
        return "user_${System.currentTimeMillis()}_${(0..999).random()}"
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val userId: String) : AuthState()
    data class Error(val message: String) : AuthState()
} 