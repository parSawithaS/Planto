package com.planto.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.planto.ui.screens.calendarScreen.CalendarRoute
import com.planto.ui.screens.homeScreen.HomeRoute

@Composable
fun AppNavHost(
	navController: NavHostController,
	modifier: Modifier = Modifier
) {
	NavHost(
		navController = navController,
		startDestination = NavDest.Home.toStringRoute(),
		modifier = modifier
	) {
		composable(NavDest.Home.toStringRoute()) {
			HomeRoute(
				onNavigate = { route ->
					navController.navigate(route)
				}
			)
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