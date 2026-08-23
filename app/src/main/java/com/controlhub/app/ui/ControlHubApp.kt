package com.controlhub.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

/**
 * Navigation destinations for ControlHub.
 */
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object Connections : Screen("connections", "Connections", Icons.Default.Cloud)
    data object Terminal : Screen("terminal", "Terminal", Icons.Default.Terminal)
    data object Files : Screen("files", "Files", Icons.Default.Folder)
    data object Monitoring : Screen("monitoring", "Monitoring", Icons.Default.MonitorHeart)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Connections,
    Screen.Terminal,
    Screen.Files,
    Screen.Monitoring
)

/**
 * Root composable for ControlHub.
 * Provides bottom navigation and the main navigation graph.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlHubApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = bottomNavItems.any { screen ->
        currentDestination?.hierarchy?.any { it.route == screen.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == screen.route
                        } == true

                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(navController)
            }
            composable(Screen.Connections.route) {
                ConnectionsScreen(navController)
            }
            composable(Screen.Terminal.route) {
                TerminalScreen(navController)
            }
            composable(Screen.Files.route) {
                FilesScreen(navController)
            }
            composable(Screen.Monitoring.route) {
                MonitoringScreen(navController)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(navController)
            }
        }
    }
}

// ── Placeholder screens (each will be a full implementation) ────────────────

@Composable
fun DashboardScreen(navController: androidx.navigation.NavController) {
    // Dashboard with overview cards, quick-connect, recent sessions
}

@Composable
fun ConnectionsScreen(navController: androidx.navigation.NavController) {
    // Connection list with add/edit/delete, grouped by type
}

@Composable
fun TerminalScreen(navController: androidx.navigation.NavController) {
    // Integrated terminal emulator with tabbed sessions
}

@Composable
fun FilesScreen(navController: androidx.navigation.NavController) {
    // SFTP file browser with upload/download
}

@Composable
fun MonitoringScreen(navController: androidx.navigation.NavController) {
    // Server monitoring dashboard with real-time charts
}

@Composable
fun SettingsScreen(navController: androidx.navigation.NavController) {
    // App settings, security preferences, about
}
