package com.assessment.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val VALID_PASSWORD = "Test@2026"

// Test tags — used by the Instrumentation APK to find composables
const val TAG_PASSWORD_FIELD = "password_field"
const val TAG_LOGIN_BUTTON   = "login_button"
const val TAG_ERROR_TEXT     = "error_text"

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var password    by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Login",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null          // clear error on typing
            },
            label = { Text("Password") },
            placeholder = { Text("Enter password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = errorMessage != null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .testTag(TAG_PASSWORD_FIELD)
        )

        // Error message — only shown when validation fails
        errorMessage?.let { msg ->
            Text(
                text = msg,
                color = Color(0xFFE53935),
                fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 8.dp)
                    .testTag(TAG_ERROR_TEXT)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                when {
                    password.isBlank() ->
                        errorMessage = "Password cannot be empty."
                    password != VALID_PASSWORD ->
                        errorMessage = "Incorrect password. Please try again."
                    else -> onLoginSuccess()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TAG_LOGIN_BUTTON)
        ) {
            Text("Login")
        }
    }
}
