package com.example.dairy_app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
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
import com.example.dairy_app.data.model.UserType
import com.example.dairy_app.navigation.Screen
import com.example.dairy_app.ui.viewmodels.AuthState
import com.example.dairy_app.ui.viewmodels.AuthViewModel

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var userType by remember { mutableStateOf(UserType.CUSTOMER) }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var acceptTerms by remember { mutableStateOf(false) }
    var acceptMarketing by remember { mutableStateOf(false) }
    
    // Validation states
    var nameError by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf("") }
    
    // Success message state
    var showSuccessMessage by remember { mutableStateOf(false) }
    
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val otpState by viewModel.otpState.collectAsStateWithLifecycle()
    
    // Handle OTP state changes
    LaunchedEffect(otpState) {
        when (otpState) {
            is com.example.dairy_app.ui.state.OTPState.Success -> {
                println("RegisterScreen: OTP sent successfully, navigating to OTP verification...")
                navController.navigate(Screen.OTPVerification.route)
            }
            is com.example.dairy_app.ui.state.OTPState.Error -> {
                println("RegisterScreen: OTP error: ${(otpState as com.example.dairy_app.ui.state.OTPState.Error).message}")
            }
            else -> {}
        }
    }
    
    // Handle auth state changes (for completion after OTP verification)
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                println("RegisterScreen: Registration completed successfully, showing success message...")
                showSuccessMessage = true
                // Clear registration state and navigate to login page after showing success message
                kotlinx.coroutines.delay(2000) // Show message for 2 seconds
                viewModel.clearRegistrationState()
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Register.route) { inclusive = true }
                }
            }
            is AuthState.Error -> {
                println("RegisterScreen: Registration error: ${(authState as AuthState.Error).message}")
            }
            else -> {}
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F2F5))
    ) {
        // Scrollable content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp) // Space for floating button
        ) {
            // Header
            FacebookStyleHeader()
            
            // Main Registration Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Title
                    Text(
                        text = "Create a New Account",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1877F2),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "It's quick and easy.",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Social Login Buttons
                    SocialLoginSection()
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Divider(modifier = Modifier.weight(1f), color = Color.LightGray)
                        Text(
                            text = "or",
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                        Divider(modifier = Modifier.weight(1f), color = Color.LightGray)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Registration Form
                    RegistrationForm(
                        name = name,
                        onNameChange = { 
                            name = it
                            nameError = validateName(it)
                        },
                        nameError = nameError,
                        phoneNumber = phoneNumber,
                        onPhoneChange = { 
                            phoneNumber = it
                            phoneError = validatePhone(it)
                        },
                        phoneError = phoneError,
                        email = email,
                        onEmailChange = { 
                            email = it
                            emailError = validateEmail(it)
                        },
                        emailError = emailError,
                        password = password,
                        onPasswordChange = { 
                            password = it
                            passwordError = validatePassword(it)
                        },
                        passwordError = passwordError,
                        showPassword = showPassword,
                        onShowPasswordChange = { showPassword = it },
                        confirmPassword = confirmPassword,
                        onConfirmPasswordChange = { 
                            confirmPassword = it
                            confirmPasswordError = validateConfirmPassword(password, it)
                        },
                        confirmPasswordError = confirmPasswordError,
                        showConfirmPassword = showConfirmPassword,
                        onShowConfirmPasswordChange = { showConfirmPassword = it },
                        userType = userType,
                        onUserTypeChange = { userType = it },
                        acceptTerms = acceptTerms,
                        onAcceptTermsChange = { acceptTerms = it },
                        acceptMarketing = acceptMarketing,
                        onAcceptMarketingChange = { acceptMarketing = it }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Success Message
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
                                    text = "Account created successfully! Redirecting to login...",
                                    color = Color(0xFF2E7D32),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    
                    // Error Message
                    if (authState is AuthState.Error) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                            border = BorderStroke(1.dp, Color(0xFFE57373))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFD32F2F),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = (authState as AuthState.Error).message,
                                    color = Color(0xFFD32F2F),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Login Link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Already have an account? ",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Log In",
                            color = Color(0xFF1877F2),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                navController.navigate(Screen.Login.route)
                            }
                        )
                    }
                }
            }
        }
        
        // Floating Create Account Button - Always Visible at Bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Button(
                onClick = {
                    if (validateAll(name, phoneNumber, email, password, confirmPassword, acceptTerms)) {
                        viewModel.startOTPRegistration(
                            name = name,
                            phoneNumber = phoneNumber,
                            email = email,
                            password = password,
                            userType = userType
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = isFormValid(name, phoneNumber, email, password, confirmPassword, acceptTerms) && 
                         otpState !is com.example.dairy_app.ui.state.OTPState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF42A72A)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                if (otpState is com.example.dairy_app.ui.state.OTPState.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        text = "Create Account",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FacebookStyleHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1877F2))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Dairy Marketplace",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun SocialLoginSection() {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Google Login
        OutlinedButton(
            onClick = { /* TODO: Implement Google Sign-In */ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Icon(
                Icons.Default.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Continue with Google")
        }
        
        // Facebook Login
        OutlinedButton(
            onClick = { /* TODO: Implement Facebook Sign-In */ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0xFF1877F2),
                contentColor = Color.White
            )
        ) {
            Icon(
                Icons.Default.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Continue with Facebook")
        }
    }
}

@Composable
fun RegistrationForm(
    name: String,
    onNameChange: (String) -> Unit,
    nameError: String,
    phoneNumber: String,
    onPhoneChange: (String) -> Unit,
    phoneError: String,
    email: String,
    onEmailChange: (String) -> Unit,
    emailError: String,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordError: String,
    showPassword: Boolean,
    onShowPasswordChange: (Boolean) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    confirmPasswordError: String,
    showConfirmPassword: Boolean,
    onShowConfirmPasswordChange: (Boolean) -> Unit,
    userType: UserType,
    onUserTypeChange: (UserType) -> Unit,
    acceptTerms: Boolean,
    onAcceptTermsChange: (Boolean) -> Unit,
    acceptMarketing: Boolean,
    onAcceptMarketingChange: (Boolean) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Name Field
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = nameError.isNotEmpty(),
            supportingText = if (nameError.isNotEmpty()) {
                { Text(nameError, color = Color(0xFFD32F2F)) }
            } else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        
        // Phone Number Field
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = onPhoneChange,
            label = { Text("Phone Number") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = phoneError.isNotEmpty(),
            supportingText = if (phoneError.isNotEmpty()) {
                { Text(phoneError, color = Color(0xFFD32F2F)) }
            } else null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            )
        )
        
        // Email Field
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email Address") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = emailError.isNotEmpty(),
            supportingText = if (emailError.isNotEmpty()) {
                { Text(emailError, color = Color(0xFFD32F2F)) }
            } else null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )
        
        // Password Field
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { onShowPasswordChange(!showPassword) }) {
                    Icon(
                        if (showPassword) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = passwordError.isNotEmpty(),
            supportingText = if (passwordError.isNotEmpty()) {
                { Text(passwordError, color = Color(0xFFD32F2F)) }
            } else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        
        // Confirm Password Field
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = { Text("Confirm Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { onShowConfirmPasswordChange(!showConfirmPassword) }) {
                    Icon(
                        if (showConfirmPassword) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null
                    )
                }
            },
            visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = confirmPasswordError.isNotEmpty(),
            supportingText = if (confirmPasswordError.isNotEmpty()) {
                { Text(confirmPasswordError, color = Color(0xFFD32F2F)) }
            } else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )
        
        // User Type Selection
        Text(
            text = "I want to:",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            UserTypeCard(
                title = "Buy Products",
                subtitle = "Customer",
                isSelected = userType == UserType.CUSTOMER,
                onClick = { onUserTypeChange(UserType.CUSTOMER) },
                modifier = Modifier.weight(1f)
            )
            
            UserTypeCard(
                title = "Sell Products",
                subtitle = "Farmer",
                isSelected = userType == UserType.FARMER,
                onClick = { onUserTypeChange(UserType.FARMER) },
                modifier = Modifier.weight(1f)
            )
        }
        
        // Terms and Conditions
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = acceptTerms,
                onCheckedChange = onAcceptTermsChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFF1877F2)
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "I agree to the Terms of Service and Privacy Policy",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.weight(1f)
            )
        }
        
        // Marketing Consent
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = acceptMarketing,
                onCheckedChange = onAcceptMarketingChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFF1877F2)
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "I agree to receive marketing communications",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun UserTypeCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFE3F2FD) else Color.White
        ),
        border = if (isSelected) {
            BorderStroke(2.dp, Color(0xFF1877F2))
        } else {
            BorderStroke(1.dp, Color.LightGray)
        }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        color = if (isSelected) Color(0xFF1877F2) else Color.Gray,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) Color(0xFF1877F2) else Color.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Validation functions
fun validateName(name: String): String {
    return when {
        name.isBlank() -> "Name is required"
        name.length < 2 -> "Name must be at least 2 characters"
        else -> ""
    }
}

fun validatePhone(phone: String): String {
    return when {
        phone.isBlank() -> "Phone number is required"
        phone.length < 10 -> "Phone number must be at least 10 digits"
        !phone.all { it.isDigit() || it in "+-() " } -> "Phone number contains invalid characters"
        else -> ""
    }
}

fun validateEmail(email: String): String {
    return when {
        email.isBlank() -> "Email is required"
        !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Please enter a valid email address"
        else -> ""
    }
}

fun validatePassword(password: String): String {
    return when {
        password.isBlank() -> "Password is required"
        password.length < 8 -> "Password must be at least 8 characters"
        !password.any { it.isUpperCase() } -> "Password must contain at least one uppercase letter"
        !password.any { it.isDigit() } -> "Password must contain at least one number"
        else -> ""
    }
}

fun validateConfirmPassword(password: String, confirmPassword: String): String {
    return when {
        confirmPassword.isBlank() -> "Please confirm your password"
        password != confirmPassword -> "Passwords do not match"
        else -> ""
    }
}

fun validateAll(
    name: String,
    phone: String,
    email: String,
    password: String,
    confirmPassword: String,
    acceptTerms: Boolean
): Boolean {
    return validateName(name).isEmpty() &&
           validatePhone(phone).isEmpty() &&
           validateEmail(email).isEmpty() &&
           validatePassword(password).isEmpty() &&
           validateConfirmPassword(password, confirmPassword).isEmpty() &&
           acceptTerms
}

fun isFormValid(
    name: String,
    phone: String,
    email: String,
    password: String,
    confirmPassword: String,
    acceptTerms: Boolean
): Boolean {
    return name.isNotBlank() &&
           phone.isNotBlank() &&
           email.isNotBlank() &&
           password.isNotBlank() &&
           confirmPassword.isNotBlank() &&
           acceptTerms
} 