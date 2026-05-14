package com.example.madhu_siri.ui.screens
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.madhu_siri.ui.components.AnimatedScreenContent
import com.example.madhu_siri.ui.components.HoneyGardenBackground
import com.example.madhu_siri.ui.components.HoneyGradientButton
import com.example.madhu_siri.ui.components.HoneyTextField
import com.example.madhu_siri.ui.components.LoadingOverlay
import com.example.madhu_siri.ui.navigation.Routes
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(navController: NavController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    var mode by remember { mutableStateOf(AuthMode.Login) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var loading by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }

    HoneyGardenBackground(modifier = Modifier.fillMaxSize()) {
        LoadingOverlay(loading = loading, message = if (mode == AuthMode.Login) "Signing in…" else "Creating account…")

        AnimatedScreenContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (mode == AuthMode.Login) "Welcome back" else "Join Madhu-Siri",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (mode == AuthMode.Login) "Sign in to manage your hives" else "Create your beekeeper profile",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.82f),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    TabRow(
                        selectedTabIndex = if (mode == AuthMode.Login) 0 else 1,
                        containerColor = Color.White.copy(alpha = 0.16f),
                    ) {
                        Tab(
                            selected = mode == AuthMode.Login,
                            onClick = { mode = AuthMode.Login },
                            text = { Text("Login") },
                        )
                        Tab(
                            selected = mode == AuthMode.Register,
                            onClick = { mode = AuthMode.Register },
                            text = { Text("Sign up") },
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        shadowElevation = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HoneyTextField(
                                value = email,
                                onValueChange = {
                                    email = it
                                    emailError = null
                                },
                                label = "Email",
                                placeholder = "you@example.com",
                                leadingEmoji = "✉️",
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                )
                            )

                            if (emailError != null) {
                                Text(
                                    text = emailError ?: "",
                                    color = Color(0xFFFFD1D1),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            HoneyTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = if (mode == AuthMode.Login) "Password" else "Create password",
                                placeholder = "Minimum 6 characters",
                                leadingEmoji = "🔒",
                                isPassword = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Next
                                )
                            )

                            if (mode == AuthMode.Register) {
                                HoneyTextField(
                                    value = confirmPassword,
                                    onValueChange = { confirmPassword = it },
                                    label = "Confirm password",
                                    placeholder = "Type it again",
                                    leadingEmoji = "✅",
                                    isPassword = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    )
                                )
                            }

                            HoneyGradientButton(
                                text = if (mode == AuthMode.Login) "Login" else "Create account",
                                modifier = Modifier.fillMaxWidth(),
                                loading = loading,
                                onClick = authClick@{
                                    val trimmedEmail = email.trim()
                                    if (trimmedEmail.isBlank() || password.isBlank()) {
                                        Toast.makeText(context, "Please enter email & password", Toast.LENGTH_SHORT).show()
                                        return@authClick
                                    }
                                    if (mode == AuthMode.Register) {
                                        if (password.length < 6) {
                                            Toast.makeText(context, "Password should be at least 6 characters", Toast.LENGTH_SHORT).show()
                                            return@authClick
                                        }
                                        if (confirmPassword != password) {
                                            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                                            return@authClick
                                        }
                                    }

                                    loading = true

                                    if (mode == AuthMode.Login) {
                                        auth.signInWithEmailAndPassword(trimmedEmail, password)
                                            .addOnCompleteListener { task ->
                                                loading = false
                                                if (task.isSuccessful) {
                                                    Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
                                                    navController.navigate(Routes.Dashboard) {
                                                        popUpTo(Routes.Auth) { inclusive = true }
                                                    }
                                                } else {
                                                    Toast.makeText(context, "Login failed: ${task.exception?.message ?: "Try again"}", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                    } else {
                                        auth.createUserWithEmailAndPassword(trimmedEmail, password)
                                            .addOnCompleteListener { task ->
                                                loading = false
                                                if (task.isSuccessful) {
                                                    Toast.makeText(context, "Account created", Toast.LENGTH_SHORT).show()
                                                    navController.navigate(Routes.Dashboard) {
                                                        popUpTo(Routes.Auth) { inclusive = true }
                                                    }
                                                } else {
                                                    Toast.makeText(context, "Signup failed: ${task.exception?.message ?: "Try again"}", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (mode == AuthMode.Login) "New here? Create an account above." else "Already have an account? Switch to Login.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class AuthMode {
    Login,
    Register
}

