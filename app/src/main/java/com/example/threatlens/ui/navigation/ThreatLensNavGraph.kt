package com.example.threatlens.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.threatlens.ui.components.ClearFocusOnImeDismiss
import com.example.threatlens.ui.components.HairlineDivider
import com.example.threatlens.ui.screens.auth.LoginScreen
import com.example.threatlens.ui.screens.auth.RegisterScreen
import com.example.threatlens.ui.screens.dashboard.AdminDashboardScreen
import com.example.threatlens.ui.screens.dashboard.UserHomeScreen
import com.example.threatlens.ui.screens.master.MasterManageScreen
import com.example.threatlens.ui.screens.master.NotesHistoryScreen
import com.example.threatlens.ui.screens.profile.ProfileScreen
import com.example.threatlens.ui.screens.reports.CreateReportScreen
import com.example.threatlens.ui.screens.reports.ReportDetailScreen
import com.example.threatlens.ui.screens.reports.ReportListScreen
import com.example.threatlens.ui.screens.watchlist.SavedFilesScreen
import com.example.threatlens.ui.screens.watchlist.WatchlistScreen
import com.example.threatlens.ui.theme.*
import com.example.threatlens.viewmodel.AuthViewModel
import com.example.threatlens.viewmodel.MasterViewModel
import com.example.threatlens.viewmodel.ReportViewModel
import com.example.threatlens.viewmodel.WatchlistViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"

    // User Tabs
    const val USER_HOME = "user_home"
    const val USER_REPORTS = "user_reports"
    const val USER_CREATE_REPORT = "user_create_report"
    const val USER_PROFILE = "user_profile"

    // Admin Tabs
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_REPORTS = "admin_reports"
    const val ADMIN_WATCHLIST = "admin_watchlist"
    const val ADMIN_MASTER = "admin_master"
    const val ADMIN_PROFILE = "admin_profile"

    // Shared Detail / Sub-screens
    const val WATCHLIST_VIEW = "watchlist_view"
    const val REPORT_DETAIL = "report_detail/{reportId}"
    const val SAVED_FILES = "saved_files"
    const val NOTES_HISTORY = "notes_history"

    fun reportDetail(id: Int) = "report_detail/$id"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun ThreatLensApp(
    authViewModel: AuthViewModel,
    reportViewModel: ReportViewModel,
    watchlistViewModel: WatchlistViewModel,
    masterViewModel: MasterViewModel
) {
    val session by authViewModel.session.collectAsState()
    val navController = rememberNavController()
    ClearFocusOnImeDismiss()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isAdmin = session?.role == "admin"

    LaunchedEffect(session?.userId, session?.role) {
        val currentSession = session
        if (currentSession == null) {
            if (currentRoute != Routes.LOGIN && currentRoute != Routes.REGISTER) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            val targetStart = if (currentSession.role == "admin") Routes.ADMIN_DASHBOARD else Routes.USER_HOME
            if (currentRoute == null || currentRoute == Routes.LOGIN || currentRoute == Routes.REGISTER) {
                navController.navigate(targetStart) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    // Minimalist outlined icons matching the reference template bottom bar
    val userNavItems = listOf(
        BottomNavItem(Routes.USER_HOME, "Beranda", Icons.Outlined.Home),
        BottomNavItem(Routes.USER_REPORTS, "Laporan", Icons.Outlined.Description),
        BottomNavItem(Routes.USER_CREATE_REPORT, "Lapor", Icons.Outlined.AddBox),
        BottomNavItem(Routes.USER_PROFILE, "Profil", Icons.Outlined.Person)
    )

    val adminNavItems = listOf(
        BottomNavItem(Routes.ADMIN_DASHBOARD, "Dashboard", Icons.Outlined.Dashboard),
        BottomNavItem(Routes.ADMIN_REPORTS, "Laporan", Icons.Outlined.Inbox),
        BottomNavItem(Routes.ADMIN_WATCHLIST, "Watchlist", Icons.Outlined.Shield),
        BottomNavItem(Routes.ADMIN_MASTER, "Master", Icons.Outlined.AdminPanelSettings),
        BottomNavItem(Routes.ADMIN_PROFILE, "Profil", Icons.Outlined.Person)
    )

    val bottomItems = if (isAdmin) adminNavItems else userNavItems
    val showBottomBar = session != null && bottomItems.any { it.route == currentRoute }

    Scaffold(
        containerColor = SurfaceCanvas,
        bottomBar = {
            if (showBottomBar) {
                // Seamless dark minimalist bottom navigation bar (matches template layout)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCanvas)
                        .navigationBarsPadding()
                ) {
                    HairlineDivider(color = HairlineBorder.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bottomItems.forEach { item ->
                            val isSelected = currentRoute == item.route
                            val contentColor = if (isSelected) Color.White else TextMuted

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = contentColor,
                                    modifier = Modifier.size(23.dp)
                                )
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = contentColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Auth
            composable(Routes.LOGIN) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onNavigateBackToLogin = { navController.popBackStack() }
                )
            }

            // User Screens
            composable(Routes.USER_HOME) {
                session?.let { s ->
                    UserHomeScreen(
                        session = s,
                        masterViewModel = masterViewModel,
                        watchlistViewModel = watchlistViewModel,
                        onOpenWatchlist = { navController.navigate(Routes.WATCHLIST_VIEW) },
                        onOpenCreateReport = { navController.navigate(Routes.USER_CREATE_REPORT) },
                        onOpenNotesHistory = { navController.navigate(Routes.NOTES_HISTORY) },
                        onOpenSavedFiles = { navController.navigate(Routes.SAVED_FILES) }
                    )
                }
            }
            composable(Routes.USER_REPORTS) {
                ReportListScreen(
                    isAdmin = false,
                    reportViewModel = reportViewModel,
                    onOpenDetail = { id -> navController.navigate(Routes.reportDetail(id)) }
                )
            }
            composable(Routes.USER_CREATE_REPORT) {
                CreateReportScreen(
                    reportViewModel = reportViewModel,
                    masterViewModel = masterViewModel,
                    onReportSubmitted = {
                        navController.navigate(Routes.USER_REPORTS) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Routes.USER_PROFILE) {
                session?.let { s ->
                    ProfileScreen(
                        session = s,
                        masterViewModel = masterViewModel,
                        authViewModel = authViewModel,
                        onOpenSavedFiles = { navController.navigate(Routes.SAVED_FILES) },
                        onLoggedOut = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }

            // Admin Screens
            composable(Routes.ADMIN_DASHBOARD) {
                session?.let { s ->
                    AdminDashboardScreen(
                        session = s,
                        masterViewModel = masterViewModel,
                        reportViewModel = reportViewModel,
                        onOpenReportDetail = { id -> navController.navigate(Routes.reportDetail(id)) },
                        onOpenAllReports = { navController.navigate(Routes.ADMIN_REPORTS) },
                        onOpenNotesHistory = { navController.navigate(Routes.NOTES_HISTORY) }
                    )
                }
            }
            composable(Routes.ADMIN_REPORTS) {
                ReportListScreen(
                    isAdmin = true,
                    reportViewModel = reportViewModel,
                    onOpenDetail = { id -> navController.navigate(Routes.reportDetail(id)) }
                )
            }
            composable(Routes.ADMIN_WATCHLIST) {
                WatchlistScreen(
                    isAdmin = true,
                    showBackButton = false,
                    watchlistViewModel = watchlistViewModel,
                    onOpenSavedFiles = { navController.navigate(Routes.SAVED_FILES) }
                )
            }
            composable(Routes.ADMIN_MASTER) {
                MasterManageScreen(
                    masterViewModel = masterViewModel,
                    reportViewModel = reportViewModel
                )
            }
            composable(Routes.ADMIN_PROFILE) {
                session?.let { s ->
                    ProfileScreen(
                        session = s,
                        masterViewModel = masterViewModel,
                        authViewModel = authViewModel,
                        onOpenSavedFiles = { navController.navigate(Routes.SAVED_FILES) },
                        onLoggedOut = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }

            // Shared Sub-screens
            composable(Routes.WATCHLIST_VIEW) {
                WatchlistScreen(
                    isAdmin = isAdmin,
                    showBackButton = true,
                    watchlistViewModel = watchlistViewModel,
                    onOpenSavedFiles = { navController.navigate(Routes.SAVED_FILES) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Routes.REPORT_DETAIL,
                arguments = listOf(navArgument("reportId") { type = NavType.IntType })
            ) { backStackEntry ->
                val reportId = backStackEntry.arguments?.getInt("reportId") ?: return@composable
                ReportDetailScreen(
                    reportId = reportId,
                    isAdmin = isAdmin,
                    reportViewModel = reportViewModel,
                    masterViewModel = masterViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Routes.SAVED_FILES) {
                SavedFilesScreen(
                    watchlistViewModel = watchlistViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Routes.NOTES_HISTORY) {
                NotesHistoryScreen(
                    reportViewModel = reportViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
