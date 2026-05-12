package `in`.snapdreams.stagesync.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.snapdreams.stagesync.ui.theme.*
import `in`.snapdreams.stagesync.viewmodel.AuthViewModel

@Composable
fun LoginScreen(authVM: AuthViewModel, onLoginSuccess: () -> Unit, onSignupClick: () -> Unit) {
    val state by authVM.state.collectAsState()
    val focusManager = LocalFocusManager.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF0F0C29), Color(0xFF1A1045), Color(0xFF24243E))))
            .imePadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Gold,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MusicNote, null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("StageSync", style = MaterialTheme.typography.headlineLarge,
                color = Color.White, fontWeight = FontWeight.ExtraBold)
            Text("Premium Concert Management", style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.5f), letterSpacing = 1.5.sp)
            Spacer(Modifier.height(40.dp))

            // Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.07f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Welcome back", style = MaterialTheme.typography.headlineMedium,
                        color = Color.White, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    Text("Sign in to your dashboard", style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.5f))
                    Spacer(Modifier.height(20.dp))

                    // Error
                    if (state.error != null) {
                        Surface(shape = RoundedCornerShape(8.dp), color = Ruby.copy(alpha = 0.15f)) {
                            Text(state.error!!, modifier = Modifier.fillMaxWidth().padding(12.dp),
                                color = Color(0xFFFCA5A5), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = email, onValueChange = { email = it; authVM.clearError() },
                        label = { Text("Email", color = Color.White.copy(alpha = 0.6f)) },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = Gold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = authFieldColors()
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password, onValueChange = { password = it; authVM.clearError() },
                        label = { Text("Password", color = Color.White.copy(alpha = 0.6f)) },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = Gold) },
                        trailingIcon = {
                            IconButton(onClick = { passVisible = !passVisible }) {
                                Icon(if (passVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null, tint = Color.White.copy(alpha = 0.5f))
                            }
                        },
                        visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); authVM.login(email, password, onLoginSuccess) }),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = authFieldColors()
                    )
                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = { focusManager.clearFocus(); authVM.login(email, password, onLoginSuccess) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !state.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = Gold)
                    ) {
                        if (state.isLoading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        else { Icon(Icons.Default.Login, null); Spacer(Modifier.width(8.dp)); Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                    }
                    Spacer(Modifier.height(16.dp))

                    TextButton(onClick = onSignupClick, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text("No account? ", color = Color.White.copy(alpha = 0.5f))
                        Text("Create one free", color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Designed & Developed by Ramadas Bhat · 8050430188",
                style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.3f))
        }
    }
}

@Composable
fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Gold, unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
    cursorColor = Gold, focusedContainerColor = Color.White.copy(alpha = 0.07f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
)
