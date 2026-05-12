package `in`.snapdreams.stagesync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import `in`.snapdreams.stagesync.ui.screens.concerts.*
import `in`.snapdreams.stagesync.ui.screens.dashboard.DashboardScreen
import `in`.snapdreams.stagesync.ui.screens.importexport.ImportExportScreen
import `in`.snapdreams.stagesync.ui.screens.organizers.OrganizersScreen
import `in`.snapdreams.stagesync.ui.screens.payments.PaymentsScreen
import `in`.snapdreams.stagesync.ui.screens.reports.ReportsScreen
import `in`.snapdreams.stagesync.ui.screens.settings.SettingsScreen
import `in`.snapdreams.stagesync.ui.screens.travel.TravelScreen
import `in`.snapdreams.stagesync.ui.theme.Gold
import `in`.snapdreams.stagesync.viewmodel.*
import kotlinx.coroutines.launch

data class NavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

val bottomNavItems = listOf(
    NavItem("dashboard",  "Dashboard",  Icons.Default.Home),
    NavItem("concerts",   "Concerts",   Icons.Default.MusicNote),
    NavItem("upcoming",   "Upcoming",   Icons.Default.CalendarMonth),
    NavItem("payments",   "Payments",   Icons.Default.CurrencyRupee),
    NavItem("travel",     "Travel",     Icons.Default.Flight),
)

val drawerNavItems = listOf(
    NavItem("reports",       "Reports",        Icons.Default.BarChart),
    NavItem("organizers",    "Organizers",     Icons.Default.People),
    NavItem("bulk",          "Bulk Editor",    Icons.Default.TableRows),
    NavItem("importexport",  "Import / Export",Icons.Default.SwapVert),
    NavItem("settings",      "Settings",       Icons.Default.Settings),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(authVM: AuthViewModel, onLogout: () -> Unit) {
    val navController   = rememberNavController()
    val backstackEntry  by navController.currentBackStackEntryAsState()
    val currentRoute    = backstackEntry?.destination?.route
    val drawerState     = rememberDrawerState(DrawerValue.Closed)
    val scope           = rememberCoroutineScope()
    val userName        by authVM.userName.collectAsState(initial = "")
    val userRole        by authVM.userRole.collectAsState(initial = "manager")

    // Shared ViewModels — created once, passed down
    val concertVM  = remember { ConcertViewModel() }
    val travelVM   = remember { TravelViewModel() }
    val orgVM      = remember { OrganizerViewModel() }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
                Spacer(Modifier.height(24.dp))
                // Brand header
                Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                        color = Gold, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                            Icon(Icons.Default.MusicNote, null,
                                tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("StageSync", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(userName, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                drawerNavItems.forEach { item ->
                    NavigationDrawerItem(
                        icon    = { Icon(item.icon, null) },
                        label   = { Text(item.label) },
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) { launchSingleTop = true }
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    icon     = { Icon(Icons.Default.Logout, null, tint = MaterialTheme.colorScheme.error) },
                    label    = { Text("Logout", color = MaterialTheme.colorScheme.error) },
                    selected = false,
                    onClick  = { authVM.logout(onLogout) },
                    modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        val title = (bottomNavItems + drawerNavItems).find { it.route == currentRoute }?.label ?: "StageSync"
                        Text(title, fontWeight = FontWeight.Bold)
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = { concertVM.refresh(); travelVM.load(); orgVM.load() }) {
                            Icon(Icons.Default.Refresh, "Refresh")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon     = { Icon(item.icon, item.label) },
                            label    = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                            selected = currentRoute == item.route,
                            onClick  = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController      = navController,
                startDestination   = "dashboard",
                modifier           = Modifier.padding(padding)
            ) {
                composable("dashboard")   { DashboardScreen(concertVM) }
                composable("concerts")    { ConcertsScreen(concertVM) }
                composable("upcoming")    { UpcomingScreen(concertVM) }
                composable("payments")    { PaymentsScreen(concertVM) }
                composable("reports")     { ReportsScreen(concertVM) }
                composable("travel")      { TravelScreen(travelVM, concertVM) }
                composable("organizers")  { OrganizersScreen(orgVM, concertVM) }
                composable("bulk")        { BulkEditorScreen(concertVM) }
                composable("importexport"){ ImportExportScreen(concertVM) }
                composable("settings")    { SettingsScreen(authVM, onLogout) }
            }
        }
    }
}
