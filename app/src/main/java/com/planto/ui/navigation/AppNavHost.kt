package com.planto.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.planto.ui.screens.homeScreen.HomeRoute

@Composable
internal fun AppNavHost() {
	val navController = rememberNavController()

	NavHost(
		navController = navController, startDestination = NavDest.Home.toStringRoute()
	) {
		composable(NavDest.Home.toStringRoute()) {
			HomeRoute()
		}
	}
}