package com.continuum.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Remote : Screen("remote", "Remote", Icons.Filled.DesktopWindows)
    object Contacts : Screen("contacts", "Address Book", Icons.Filled.Contacts)
    object History : Screen("history", "History", Icons.Filled.History)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings)
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val items = listOf(Screen.Remote, Screen.Contacts, Screen.History, Screen.Settings)
    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEach { s ->
                    NavigationBarItem(
                        selected = navController.currentBackStackEntry?.destination?.route == s.route,
                        onClick = {
                            navController.navigate(s.route) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(s.icon, contentDescription = s.label) },
                        label = { Text(s.label) },
                    )
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = Screen.Remote.route, modifier = Modifier.padding(padding)) {
            composable(Screen.Remote.route) { RemoteScreen() }
            composable(Screen.Contacts.route) { AddressBookScreen() }
            composable(Screen.History.route) { HistoryScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
