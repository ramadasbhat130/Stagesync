package `in`.snapdreams.stagesync.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "stagesync_prefs")

class UserPreferences(private val context: Context) {
    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_ID      = intPreferencesKey("user_id")
        val USER_NAME    = stringPreferencesKey("user_name")
        val USER_EMAIL   = stringPreferencesKey("user_email")
        val USER_ROLE    = stringPreferencesKey("user_role")
        val USER_AVATAR  = stringPreferencesKey("user_avatar")
        val USER_PHONE   = stringPreferencesKey("user_phone")
        val DARK_THEME   = booleanPreferencesKey("dark_theme")
    }

    val isLoggedIn = context.dataStore.data.map { it[IS_LOGGED_IN] ?: false }
    val userId     = context.dataStore.data.map { it[USER_ID] ?: 0 }
    val userName   = context.dataStore.data.map { it[USER_NAME] ?: "" }
    val userEmail  = context.dataStore.data.map { it[USER_EMAIL] ?: "" }
    val userRole   = context.dataStore.data.map { it[USER_ROLE] ?: "manager" }
    val userAvatar = context.dataStore.data.map { it[USER_AVATAR] ?: "" }
    val userPhone  = context.dataStore.data.map { it[USER_PHONE] ?: "" }
    val darkTheme  = context.dataStore.data.map { it[DARK_THEME] ?: false }

    suspend fun saveUser(id: Int, name: String, email: String, role: String, avatar: String?, phone: String?) {
        context.dataStore.edit { p ->
            p[IS_LOGGED_IN] = true
            p[USER_ID]      = id
            p[USER_NAME]    = name
            p[USER_EMAIL]   = email
            p[USER_ROLE]    = role
            p[USER_AVATAR]  = avatar ?: ""
            p[USER_PHONE]   = phone ?: ""
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { p ->
            p[IS_LOGGED_IN] = false
            p[USER_ID]      = 0
            p[USER_NAME]    = ""
            p[USER_EMAIL]   = ""
        }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[DARK_THEME] = dark }
    }
}
