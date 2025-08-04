package com.example.dairy_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OTPInput(
    otp: String,
    onOtpChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false
) {
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        repeat(6) { index ->
            val digit = if (index < otp.length) otp[index].toString() else ""
            val isFocused = index == otp.length
            
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when {
                            isError -> Color(0xFFFFEBEE)
                            isFocused -> Color(0xFFE3F2FD)
                            else -> Color(0xFFF5F5F5)
                        }
                    )
                    .border(
                        width = 2.dp,
                        color = when {
                            isError -> Color(0xFFD32F2F)
                            isFocused -> Color(0xFF2196F3)
                            else -> Color(0xFFE0E0E0)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (index == 0) {
                    BasicTextField(
                        value = otp,
                        onValueChange = { newValue ->
                            if (newValue.length <= 6 && newValue.all { it.isDigit() }) {
                                onOtpChange(newValue)
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRequester(focusRequester),
                        enabled = enabled,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        textStyle = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = Color.Transparent
                        ),
                        singleLine = true
                    )
                }
                
                Text(
                    text = digit,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isError -> Color(0xFFD32F2F)
                        else -> Color.Black
                    },
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ResendOTPButton(
    onResendClick: () -> Unit,
    enabled: Boolean = true,
    countdown: Int = 0,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onResendClick,
        enabled = enabled && countdown == 0,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled && countdown == 0) Color(0xFF42A72A) else Color(0xFFE0E0E0)
        )
    ) {
        Text(
            text = if (countdown > 0) "Resend in ${countdown}s" else "Resend OTP",
            color = if (enabled && countdown == 0) Color.White else Color(0xFF757575)
        )
    }
} 