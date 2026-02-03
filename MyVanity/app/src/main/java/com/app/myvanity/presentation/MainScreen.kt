package com.app.myvanity.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.myvanity.data.model.UserData
import com.app.myvanity.presentation.dashboard.DashboardScreen
import com.app.myvanity.presentation.home.HomeScreen
import com.app.myvanity.presentation.profile.ProfileScreen

@Composable
fun MainScreen(
    userData: UserData?,
    onSignOut: () -> Unit,
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (String) -> Unit
) {
    val navController = rememberNavController()

    // Definisi Menu Navigasi
    val items = listOf(
        Triple("Home", "home_tab", Icons.Default.Home),
        Triple("Analisis", "dashboard_tab", Icons.Default.List),
        Triple("Profil", "profile_tab", Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface, // Warna Background Bar
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { (title, route, icon) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = title) },
                        label = { Text(title) },
                        selected = currentDestination?.hierarchy?.any { it.route == route } == true,
                        onClick = {
                            navController.navigate(route) {
                                // Logika Pindah Tab yang Benar (Agar tombol back berfungsi normal)
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home_tab",
            modifier = Modifier.padding(innerPadding)
        ) {
            // TAB 1: HOME
            composable("home_tab") {
                HomeScreen(
                    userData = userData,
                    onFabClick = onNavigateToAdd,
                    onProductClick = onNavigateToEdit,
                    // PERBAIKAN DISINI:
                    // Saat klik foto profil, kita perintahkan untuk PINDAH TAB ke "profile_tab"
                    // Bukan navigate biasa, tapi pakai logika Tab (popUpTo startDestination)
                    onProfileClick = {
                        navController.navigate("profile_tab") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            // TAB 2: DASHBOARD
            composable("dashboard_tab") {
                DashboardScreen(userData = userData)
            }

            // TAB 3: PROFIL
            composable("profile_tab") {
                ProfileScreen(
                    userData = userData,
                    onSignOut = onSignOut
                )
            }
        }
    }
}