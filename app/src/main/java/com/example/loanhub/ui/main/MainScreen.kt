package com.example.loanhub.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.loanhub.navigation.LoanHubNavGraph
import com.example.loanhub.navigation.Routes

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in listOf(Routes.APPLICATIONS, Routes.CREDITS)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentDestination?.route == Routes.APPLICATIONS,
                        onClick = {
                            navController.navigate(Routes.APPLICATIONS) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.List, contentDescription = "Мои заявки") },
                        label = { Text("Мои заявки") }
                    )
                    NavigationBarItem(
                        selected = currentDestination?.route == Routes.CREDITS,
                        onClick = {
                            navController.navigate(Routes.CREDITS) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Star, contentDescription = "Кредиты") },
                        label = { Text("Кредиты") }
                    )
                }
            }
        }
    ) { innerPadding ->
        LoanHubNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
