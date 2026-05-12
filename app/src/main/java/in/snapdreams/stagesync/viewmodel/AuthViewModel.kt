package `in`.snapdreams.stagesync.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.snapdreams.stagesync.data.api.RetrofitClient
import `in`.snapdreams.stagesync.data.model.*
import `in`.snapdreams.stagesync.data.preferences.UserPreferences
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val user: User? = null
)

class AuthViewModel(private val context: Context) : ViewModel() {
    private val api   = RetrofitClient.api
    private val prefs = UserPreferences(context)

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    val isLoggedIn = prefs.isLoggedIn
    val darkTheme  = prefs.darkTheme
    val userName   = prefs.userName
    val userEmail  = prefs.userEmail
    val userRole   = prefs.userRole
    val userAvatar = prefs.userAvatar
    val userPhone  = prefs.userPhone

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(error = "Email and password required") }; return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val resp = api.login(LoginRequest(email.trim(), password))
                val body = resp.body()
                if (resp.isSuccessful && body?.user != null) {
                    val u = body.user
                    prefs.saveUser(u.id, u.name, u.email, u.role, u.avatarPath, u.phone)
                    _state.update { it.copy(isLoading = false, user = u) }
                    onSuccess()
                } else {
                    _state.update { it.copy(isLoading = false, error = body?.error ?: "Invalid credentials") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = "Cannot connect to server. Check internet.") }
            }
        }
    }

    fun signup(name: String, email: String, password: String, confirm: String, phone: String, onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _state.update { it.copy(error = "Name, email and password required") }; return
        }
        if (password.length < 6) { _state.update { it.copy(error = "Password minimum 6 characters") }; return }
        if (password != confirm) { _state.update { it.copy(error = "Passwords do not match") }; return }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val resp = api.signup(SignupRequest(name.trim(), email.trim(), password, confirm, phone.trim()))
                val body = resp.body()
                if (resp.isSuccessful && body?.user != null) {
                    val u = body.user
                    prefs.saveUser(u.id, u.name, u.email, u.role, u.avatarPath, u.phone)
                    _state.update { it.copy(isLoading = false, user = u) }
                    onSuccess()
                } else {
                    _state.update { it.copy(isLoading = false, error = body?.error ?: "Signup failed") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = "Cannot connect to server") }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            try { api.logout() } catch (_: Exception) {}
            RetrofitClient.cookieJar.clear()
            prefs.clearSession()
            onDone()
        }
    }

    fun saveProfile(name: String, email: String, phone: String, note: String,
                    curPass: String, newPass: String, confPass: String,
                    onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val resp = api.updateProfile(UpdateProfileRequest(name, email, phone, note, curPass, newPass, confPass))
                val body = resp.body()
                if (resp.isSuccessful && body?.user != null) {
                    val u = body.user
                    prefs.saveUser(u.id, u.name, u.email, u.role, u.avatarPath, u.phone)
                    _state.update { it.copy(isLoading = false, user = u) }
                    onSuccess()
                } else {
                    _state.update { it.copy(isLoading = false) }
                    onError(body?.error ?: "Update failed")
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
                onError("Network error")
            }
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val cur = darkTheme.first()
            prefs.setDarkTheme(!cur)
            try { api.setTheme(ThemeRequest(if (!cur) "dark" else "light")) } catch (_: Exception) {}
        }
    }

    fun clearError() = _state.update { it.copy(error = null) }
}
