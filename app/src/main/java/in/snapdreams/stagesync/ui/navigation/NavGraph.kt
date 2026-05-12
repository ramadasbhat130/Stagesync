package `in`.snapdreams.stagesync.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import `in`.snapdreams.stagesync.data.preferences.UserPreferences
import `in`.snapdreams.stagesync.ui.screens.MainScaffold
import `in`.snapdreams.stagesync.ui.screens.auth.LoginScreen
import `in`.snapdreams.stagesync.ui.screens.auth.SignupScreen
import `in`.snapdreams.stagesync.ui.theme.StageSyncTheme
import `in`.snapdreams.stagesync.viewmodel.AuthViewModel

@Composable
fun NavGraph() {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }
    val authVM = remember { AuthViewModel(context) }
    val darkTheme by authVM.darkTheme.collectAsState(initial = false)
    val isLoggedIn by prefs.isLoggedIn.collectAsState(initial = false)
    val navController = rememberNavController()

    StageSyncTheme(darkTheme = darkTheme) {
        NavHost(
            navController = navController,
            startDestination = if (isLoggedIn) "main" else "login"
        ) {
            composable("login") {
                LoginScreen(
                    authVM = authVM,
                    onLoginSuccess = { navController.navigate("main") { popUpTo("login") { inclusive = true } } },
                    onSignupClick  = { navController.navigate("signup") }
                )
            }
            composable("signup") {
                SignupScreen(
                    authVM = authVM,
                    onSignupSuccess = { navController.navigate("main") { popUpTo("login") { inclusive = true } } },
                    onLoginClick = { navController.popBackStack() }
                )
            }
            composable("main") {
                MainScaffold(
                    authVM = authVM,
                    onLogout = { navController.navigate("login") { popUpTo("main") { inclusive = true } } }
                )
            }
        }
    }
}
