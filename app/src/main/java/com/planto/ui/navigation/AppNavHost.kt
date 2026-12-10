package com.planto.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.planto.ui.screens.calendarScreen.CalendarRoute
import com.planto.ui.screens.homeScreen.HomeRoute
import com.planto.utils.debugLog

@Composable
fun AppNavHost() {
	val navController = rememberNavController()
	val onNavigate : (String) -> Unit = { route ->
		if (route != navController.currentDestination?.route)
			navController.navigate(route)
	}

	NavHost(
		navController = navController,
		startDestination = NavDest.Home.toStringRoute()
	) {
		composable(NavDest.Home.toStringRoute()) {
			HomeRoute(onNavigate)
		}

		composable(NavDest.Calendar.toStringRoute()) {
			CalendarRoute(
				onNavigate = { route ->
					navController.navigate(route)
				}
			)
		}
	}
}