package com.example.dairy_app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.dairy_app.navigation.Screen
import com.example.dairy_app.ui.viewmodels.AuthState
import com.example.dairy_app.ui.viewmodels.AuthViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var isEmailLogin by remember { mutableStateOf(true) }
    
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val otpState by viewModel.otpState.collectAsStateWithLifecycle()
    
    // Handle OTP state changes
    LaunchedEffect(otpState) {
        when (otpState) {
            is com.example.dairy_app.ui.state.OTPState.Success -> {
                println("LoginScreen: OTP sent successfully, navigating to OTP verification...")
                navController.navigate(Screen.OTPVerification.route)
            }
            is com.example.dairy_app.ui.state.OTPState.Error -> {
                println("LoginScreen: OTP error: ${(otpState as com.example.dairy_app.ui.state.OTPState.Error).message}")
            }
            else -> {}
        }
    }
    
    // Handle auth state changes (for completion after OTP verification)
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                // Navigate based on user type
                currentUser?.let { user ->
                    val route = if (user.userType.name == "FARMER") {
                        Screen.FarmerHome.route
                    } else {
                        Screen.CustomerHome.route
                    }
                    navController.navigate(route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }
            is AuthState.Error -> {
                // Show error message (you can add a snackbar here)
                println("Login error: ${(authState as AuthState.Error).message}")
            }
            else -> {}
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        LoginHeader()
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Login Form
        LoginForm(
            email = email,
            onEmailChange = { email = it },
            phone = phone,
            onPhoneChange = { phone = it },
            isEmailLogin = isEmailLogin,
            onLoginTypeChange = { isEmailLogin = it },
            onLogin = {
                if (isEmailLogin) {
                    viewModel.startOTPLogin(email = email)
                } else {
                    viewModel.startOTPLogin(phone = phone)
                }
            },
            onRegisterClick = {
                navController.navigate(Screen.Register.route)
            },
            isLoading = otpState is com.example.dairy_app.ui.state.OTPState.Loading
        )
    }
}

@Composable
fun LoginHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF4CAF50))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Dairy Fresh",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Fresh from Farm to Table",
            fontSize = 16.sp,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun LoginForm(
    email: String,
    onEmailChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    isEmailLogin: Boolean,
    onLoginTypeChange: (Boolean) -> Unit,
    onLogin: () -> Unit,
    onRegisterClick: () -> Unit,
    isLoading: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Welcome Back",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Sign in to your account",
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Login type toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { onLoginTypeChange(true) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEmailLogin) Color(0xFF4CAF50) else Color.Gray
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Email")
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Button(
                    onClick = { onLoginTypeChange(false) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isEmailLogin) Color(0xFF4CAF50) else Color.Gray
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Phone")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Email/Phone field
            if (isEmailLogin) {
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    )
                )
            } else {
                OutlinedTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    label = { Text("Phone Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // OTP Info
            Text(
                text = "We'll send you a verification code",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Login button
            Button(
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth(),
                enabled = if (isEmailLogin) email.isNotBlank() else phone.isNotBlank() && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("Sign In")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Divider(modifier = Modifier.weight(1f))
                Text(
                    text = "OR",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Divider(modifier = Modifier.weight(1f))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Register link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Don't have an account? ",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = "Sign Up",
                    fontSize = 14.sp,
                    color = Color(0xFF2196F3),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onRegisterClick() }
                )
            }
        }
    }
} 