package com.planto.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.planto.ui.components.AppBottomBar
import com.planto.ui.navigation.AppNavHost
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.navigation.NavDest

@Composable
fun AppScreen() {

    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val selectedDestination = when (currentRoute) {
        NavDest.Home.toStringRoute() -> NavBottomDests.Home
        NavDest.Calendar.toStringRoute() -> NavBottomDests.Calendar
        NavDest.Settings.toStringRoute() -> NavBottomDests.Settings
        else -> null
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,

        bottomBar = {
            if (selectedDestination != null) {
                AppBottomBar(
                    selectedDestination = selectedDestination,
                    onDestinationSelected = { destination ->

                        val route = when (destination) {
                            NavBottomDests.Home ->
                                NavDest.Home.toStringRoute()

                            NavBottomDests.Calendar ->
                                NavDest.Calendar.toStringRoute()

                            NavBottomDests.Settings ->
                                NavDest.Settings.toStringRoute()
                        }

                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(
                                    navController.graph.findStartDestination().id
                                ) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }

    ) { innerPadding ->

        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
