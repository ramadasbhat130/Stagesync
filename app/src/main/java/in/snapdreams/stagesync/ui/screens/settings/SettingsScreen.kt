package `in`.snapdreams.stagesync.ui.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import `in`.snapdreams.stagesync.data.api.RetrofitClient
import `in`.snapdreams.stagesync.ui.components.InitialsAvatar
import `in`.snapdreams.stagesync.ui.theme.*
import `in`.snapdreams.stagesync.viewmodel.AuthViewModel
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

@Composable
fun SettingsScreen(authVM: AuthViewModel, onLogout: () -> Unit) {
    val context   = LocalContext.current
    val scope     = rememberCoroutineScope()
    val userName  by authVM.userName.collectAsState(initial = "")
    val userEmail by authVM.userEmail.collectAsState(initial = "")
    val userRole  by authVM.userRole.collectAsState(initial = "manager")
    val userPhone by authVM.userPhone.collectAsState(initial = "")
    val userAvatar by authVM.userAvatar.collectAsState(initial = "")
    val darkTheme  by authVM.darkTheme.collectAsState(initial = false)

    var nameInp   by remember(userName)  { mutableStateOf(userName) }
    var emailInp  by remember(userEmail) { mutableStateOf(userEmail) }
    var phoneInp  by remember(userPhone) { mutableStateOf(userPhone) }
    var noteInp   by remember { mutableStateOf("") }
    var curPass   by remember { mutableStateOf("") }
    var newPass   by remember { mutableStateOf("") }
    var confPass  by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }

    var profileMsg by remember { mutableStateOf("") }
    var profileOk  by remember { mutableStateOf(true) }
    var isSaving   by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }

    // Avatar picker
    val avatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isUploading = true
            try {
                val stream = context.contentResolver.openInputStream(uri) ?: return@launch
                val tmpFile = File(context.cacheDir, "avatar_upload.jpg")
                tmpFile.outputStream().use { stream.copyTo(it) }
                stream.close()
                val reqBody = tmpFile.asRequestBody("image/*".toMediaTypeOrNull())
                val part    = MultipartBody.Part.createFormData("avatar", tmpFile.name, reqBody)
                val resp    = RetrofitClient.api.uploadAvatar(part)
                if (resp.isSuccessful) {
                    profileMsg = "Avatar updated ✓"
                    profileOk  = true
                    // Reload user
                    val me = RetrofitClient.api.me()
                    if (me.isSuccessful && me.body()?.user != null) {
                        val u = me.body()!!.user!!
                        `in`.snapdreams.stagesync.data.preferences.UserPreferences(context)
                            .saveUser(u.id, u.name, u.email, u.role, u.avatarPath, u.phone)
                    }
                } else {
                    profileMsg = "Upload failed"
                    profileOk  = false
                }
            } catch (e: Exception) {
                profileMsg = "Upload error: ${e.message}"
                profileOk  = false
            }
            isUploading = false
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar
                    Box(contentAlignment = Alignment.BottomEnd) {
                        if (userAvatar.isNotBlank()) {
                            AsyncImage(
                                model = "${RetrofitClient.AVATAR_BASE}$userAvatar",
                                contentDescription = "Avatar",
                                modifier = Modifier.size(84.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            InitialsAvatar(userName.ifBlank { "U" }, 84)
                        }
                        // Edit button
                        Surface(
                            shape = CircleShape,
                            color = Gold,
                            modifier = Modifier.size(28.dp)
                        ) {
                            IconButton(
                                onClick = { avatarPicker.launch("image/*") },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                if (isUploading) {
                                    CircularProgressIndicator(
                                        Modifier.size(14.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.CameraAlt, "Upload",
                                        modifier = Modifier.size(14.dp), tint = Color.White)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(userName, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold)
                    Text(userEmail, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Surface(shape = RoundedCornerShape(50), color = GoldLight) {
                        Text(
                            userRole.uppercase(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldDark, fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        // Profile form
        item {
            SettingsSection(title = "Profile Information", icon = Icons.Default.Person) {
                if (profileMsg.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (profileOk) EmeraldLight else RubyLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            profileMsg,
                            modifier = Modifier.padding(12.dp),
                            color = if (profileOk) Emerald else Ruby,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = nameInp, onValueChange = { nameInp = it },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = emailInp, onValueChange = { emailInp = it },
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Default.Email, null) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phoneInp, onValueChange = { phoneInp = it },
                    label = { Text("Phone") },
                    leadingIcon = { Icon(Icons.Default.Phone, null) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = noteInp, onValueChange = { noteInp = it },
                    label = { Text("Profile Note (optional)") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        isSaving = true
                        authVM.saveProfile(
                            nameInp, emailInp, phoneInp, noteInp, "", "", "",
                            onSuccess = {
                                profileMsg = "Profile saved ✓"; profileOk = true; isSaving = false
                            },
                            onError = { err ->
                                profileMsg = err; profileOk = false; isSaving = false
                            }
                        )
                    },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                ) {
                    if (isSaving) CircularProgressIndicator(
                        Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    else { Icon(Icons.Default.Save, null); Spacer(Modifier.width(6.dp))
                        Text("Save Profile", fontWeight = FontWeight.Bold) }
                }
            }
        }

        // Change password
        item {
            SettingsSection(title = "Change Password", icon = Icons.Default.Lock) {
                OutlinedTextField(
                    value = curPass, onValueChange = { curPass = it },
                    label = { Text("Current Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, null) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newPass, onValueChange = { newPass = it },
                        label = { Text("New Password") },
                        visualTransformation = if (passVisible) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = confPass, onValueChange = { confPass = it },
                        label = { Text("Confirm") },
                        visualTransformation = PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passVisible = !passVisible }) {
                                Icon(if (passVisible) Icons.Default.VisibilityOff
                                    else Icons.Default.Visibility, null)
                            }
                        },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        if (newPass.isBlank()) { profileMsg = "Enter new password"; profileOk = false; return@OutlinedButton }
                        if (newPass != confPass) { profileMsg = "Passwords do not match"; profileOk = false; return@OutlinedButton }
                        isSaving = true
                        authVM.saveProfile(
                            nameInp, emailInp, phoneInp, noteInp, curPass, newPass, confPass,
                            onSuccess = {
                                profileMsg = "Password updated ✓"; profileOk = true
                                curPass = ""; newPass = ""; confPass = ""; isSaving = false
                            },
                            onError = { err -> profileMsg = err; profileOk = false; isSaving = false }
                        )
                    }
                ) {
                    Icon(Icons.Default.Key, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Update Password")
                }
            }
        }

        // Appearance
        item {
            SettingsSection(title = "Appearance", icon = Icons.Default.Palette) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (darkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                            null, tint = Gold
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(if (darkTheme) "Dark Mode" else "Light Mode",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold)
                            Text("Toggle app theme",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = darkTheme,
                        onCheckedChange = { authVM.toggleTheme() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Gold,
                            checkedTrackColor = GoldLight)
                    )
                }
            }
        }

        // App info
        item {
            SettingsSection(title = "About", icon = Icons.Default.Info) {
                InfoSettingRow("App", "StageSync v4.0")
                InfoSettingRow("Backend", "snapdreams.in/stagesync")
                InfoSettingRow("Developer", "Ramadas Bhat")
                InfoSettingRow("Contact", "8050430188")
            }
        }

        // Logout
        item {
            Button(
                onClick = { authVM.logout(onLogout) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Logout, null)
                Spacer(Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        item { Spacer(Modifier.height(40.dp)) }
    }
}

@Composable
fun SettingsSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp)
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun InfoSettingRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
