package `in`.snapdreams.stagesync.ui.screens.auth

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.snapdreams.stagesync.ui.theme.Gold
import `in`.snapdreams.stagesync.ui.theme.Ruby
import `in`.snapdreams.stagesync.viewmodel.AuthViewModel

@Composable
fun SignupScreen(authVM: AuthViewModel, onSignupSuccess: () -> Unit, onLoginClick: () -> Unit) {
    val state by authVM.state.collectAsState()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF0F0C29), Color(0xFF1A1045), Color(0xFF24243E))))
            .imePadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = Gold, modifier = Modifier.size(64.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MusicNote, null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Join StageSync", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(24.dp))

            Surface(shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha = 0.07f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp)) {
                    if (state.error != null) {
                        Surface(shape = RoundedCornerShape(8.dp), color = Ruby.copy(alpha = 0.15f)) {
                            Text(state.error!!, modifier = Modifier.fillMaxWidth().padding(12.dp),
                                color = Color(0xFFFCA5A5), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    listOf(
                        Triple("Full Name", name, Icons.Default.Person) to { v: String -> name = v },
                        Triple("Email", email, Icons.Default.Email) to { v: String -> email = v },
                        Triple("Phone (optional)", phone, Icons.Default.Phone) to { v: String -> phone = v }
                    ).forEach { (info, onVal) ->
                        val (label, value, icon) = info
                        OutlinedTextField(
                            value = value, onValueChange = { onVal(it); authVM.clearError() },
                            label = { Text(label, color = Color.White.copy(alpha = 0.6f)) },
                            leadingIcon = { Icon(icon, null, tint = Gold) },
                            singleLine = true, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            colors = authFieldColors()
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = password, onValueChange = { password = it; authVM.clearError() },
                            label = { Text("Password", color = Color.White.copy(alpha = 0.6f)) },
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = Gold) },
                            visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true, modifier = Modifier.weight(1f), colors = authFieldColors()
                        )
                        OutlinedTextField(
                            value = confirm, onValueChange = { confirm = it; authVM.clearError() },
                            label = { Text("Confirm", color = Color.White.copy(alpha = 0.6f)) },
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = Gold) },
                            visualTransformation = PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passVisible = !passVisible }) {
                                    Icon(if (passVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        null, tint = Color.White.copy(alpha = 0.5f))
                                }
                            },
                            singleLine = true, modifier = Modifier.weight(1f), colors = authFieldColors()
                        )
                    }
                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = { authVM.signup(name, email, password, confirm, phone, onSignupSuccess) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !state.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = Gold)
                    ) {
                        if (state.isLoading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        else { Icon(Icons.Default.PersonAdd, null); Spacer(Modifier.width(8.dp)); Text("Create Account", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                    }
                    Spacer(Modifier.height(16.dp))
                    TextButton(onClick = onLoginClick, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text("Have an account? ", color = Color.White.copy(alpha = 0.5f))
                        Text("Sign in", color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
