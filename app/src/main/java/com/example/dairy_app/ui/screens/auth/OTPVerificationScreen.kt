package com.example.dairy_app.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dairy_app.ui.components.OTPInput
import com.example.dairy_app.ui.components.ResendOTPButton
import com.example.dairy_app.ui.state.OTPState
import com.example.dairy_app.ui.state.OTPVerificationState
import com.example.dairy_app.ui.viewmodels.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OTPVerificationScreen(
    onNavigateBack: () -> Unit,
    onVerificationSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val otpState by viewModel.otpState.collectAsStateWithLifecycle()
    val otpVerificationState by viewModel.otpVerificationState.collectAsStateWithLifecycle()
    val otpData by viewModel.otpData.collectAsStateWithLifecycle()
    
    var otp by remember { mutableStateOf("") }
    var showSuccessMessage by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(0) }
    
    // Auto-submit when 6 digits are entered
    LaunchedEffect(otp) {
        if (otp.length == 6) {
            viewModel.verifyOTP(otpData.otpId, otp)
        }
    }
    
    // Handle countdown timer
    LaunchedEffect(Unit) {
        while (countdown > 0) {
            kotlinx.coroutines.delay(1000)
            countdown--
        }
    }
    
    // Handle verification success
    LaunchedEffect(otpVerificationState) {
        when (otpVerificationState) {
            is OTPVerificationState.Success -> {
                showSuccessMessage = true
                kotlinx.coroutines.delay(2000)
                onVerificationSuccess()
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OTP Verification") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Header
            Text(
                text = "Enter Verification Code",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "We've sent a 6-digit code to ${otpData.email ?: otpData.phone}",
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // OTP Input
            OTPInput(
                otp = otp,
                onOtpChange = { otp = it },
                enabled = otpVerificationState !is OTPVerificationState.Loading,
                isError = otpVerificationState is OTPVerificationState.Error
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Error message
            if (otpVerificationState is OTPVerificationState.Error) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFD32F2F))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = (otpVerificationState as OTPVerificationState.Error).message,
                            color = Color(0xFFD32F2F),
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Success message
            if (showSuccessMessage) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8)),
                    border = BorderStroke(1.dp, Color(0xFF4CAF50))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "OTP verified successfully!",
                            color = Color(0xFF2E7D32),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Resend OTP Button
            ResendOTPButton(
                onResendClick = {
                    viewModel.resendOTP(otpData.otpId)
                    countdown = 60 // 60 seconds countdown
                },
                enabled = otpState !is OTPState.Loading,
                countdown = countdown,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Loading indicator
            if (otpVerificationState is OTPVerificationState.Loading) {
                CircularProgressIndicator(
                    color = Color(0xFF42A72A),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Additional info
            Text(
                text = "Didn't receive the code?",
                fontSize = 14.sp,
                color = Color.Gray
            )
            
            Text(
                text = "Check your spam folder or try resending",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
} 