package com.planto.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.planto.domain.config.FilterTasksConfig
import com.planto.ui.animation.bottomBarEnterTransition
import com.planto.ui.animation.bottomBarExitTransition
import com.planto.ui.animation.fabEnterTransition
import com.planto.ui.animation.fabExitTransition
import com.planto.ui.animation.navigationEnterTransition
import com.planto.ui.animation.navigationExitTransition
import com.planto.ui.animation.navigationPopEnterTransition
import com.planto.ui.animation.navigationPopExitTransition
import com.planto.ui.components.scaffoldItems.AddFab
import com.planto.ui.components.scaffoldItems.AppBottomBar
import com.planto.ui.components.scaffoldItems.appSnackbarHost
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.allTasks.AllTasksRoute
import com.planto.ui.screens.archivedTasks.ArchivedTasksRoute
import com.planto.ui.screens.calendarScreen.CalendarRoute
import com.planto.ui.screens.categoryScreen.categoryDetailScreen.CategoryDetailRoute
import com.planto.ui.screens.categoryScreen.CategoryRoute
import com.planto.ui.screens.homeScreen.HomeRoute
import com.planto.ui.screens.categoryScreen.categoryDetailScreen.CategoryDetailRoute
import com.planto.ui.screens.categoryScreen.CategoryRoute
import com.planto.ui.screens.homeScreen.HomeRoute
import com.planto.ui.screens.settingsScreen.SettingsScreen
import com.planto.ui.screens.taskScreen.TaskDetailRoute

@Composable
fun AppNavHost() {
	val navController = rememberNavController()
	val backstackEntry by navController.currentBackStackEntryAsState()
	val currentDestination = NavDest.fromStringRoute(backstackEntry?.destination?.route)

	var fabAction by remember { mutableStateOf<(() -> Unit)?>(null) }
	var activeSnackbarEffect by remember { mutableStateOf<UiEffect.ShowSnackbar?>(null) }
	val snackbarHostState = appSnackbarHost(
		snackbarEffect = activeSnackbarEffect
	)

	val navigateToRoute: (NavDest) -> Unit = { targetDest ->
		if (targetDest is NavDest.AllTasks) {
			navController.currentBackStackEntry?.savedStateHandle?.set(
				"allTasksFilter", targetDest.filter
			)
		}
		if (targetDest.hasBottomBar()) {
			navController.navigate(targetDest.toStringRoute()) {
				popUpTo(navController.graph.findStartDestination().id) {
					saveState = true
				}
				launchSingleTop = true
				restoreState = true
			}
		} else {
			navController.navigate(targetDest.toStringRoute())
		}
	}
	val popBackStack: () -> Unit = { navController.popBackStack() }

	Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }, bottomBar = {
		AnimatedVisibility(
			visible = currentDestination.hasBottomBar(),
			enter = bottomBarEnterTransition(),
			exit = bottomBarExitTransition()
		) {
			AppBottomBar(
				selectedDestination = currentDestination, onDestinationSelected = { dest ->
					if (dest != currentDestination) {
						navigateToRoute(dest)
					}
				})
		}
	}, floatingActionButton = {
		AnimatedVisibility(
			visible = currentDestination.hasBottomBar() && currentDestination != NavDest.Settings,
			enter = fabEnterTransition(),
			exit = fabExitTransition()
		) {
			AddFab {
				fabAction?.invoke()
			}
		}
	}) { innerPadding ->
		NavHost(
			navController = navController,
			startDestination = NavDest.Home.toStringRoute(),
			modifier = Modifier.padding(innerPadding),
			enterTransition = { navigationEnterTransition() },
			exitTransition = { navigationExitTransition() },
			popEnterTransition = { navigationPopEnterTransition() },
			popExitTransition = { navigationPopExitTransition() }) {

			composable(NavDest.Home.toStringRoute()) {
				HomeRoute(
					onNavigate = navigateToRoute,
					onShowSnackbar = { activeSnackbarEffect = it },
					onFabClickProvided = { action -> fabAction = action },
					popBackStack = popBackStack
				)
			}

			composable(
				NavDest.AllTasks(FilterTasksConfig(completedStatus = false)).toStringRoute()
			) { backStackEntry ->
				val filter =
					navController.previousBackStackEntry?.savedStateHandle?.get<FilterTasksConfig>(
						"allTasksFilter"
					)
						?: backStackEntry.savedStateHandle.get<FilterTasksConfig>(
							"allTasksFilter"
						) ?: FilterTasksConfig(completedStatus = false)

				AllTasksRoute(
					filter = filter,
					onNavigate = navigateToRoute,
					onShowSnackbar = { activeSnackbarEffect = it },
					onFabClickProvided = { action -> fabAction = action },
					popBackStack = popBackStack
				)
			}

			composable(
				NavDest.AllTasks(FilterTasksConfig(completedStatus = false)).toStringRoute()
			) { backStackEntry ->
				val filter =
					navController.previousBackStackEntry?.savedStateHandle?.get<FilterTasksConfig>(
						"allTasksFilter"
					)
						?: backStackEntry.savedStateHandle.get<FilterTasksConfig>(
							"allTasksFilter"
						) ?: FilterTasksConfig(completedStatus = false)

				AllTasksRoute(
					filter = filter,
					onNavigate = navigateToRoute,
					onShowSnackbar = { activeSnackbarEffect = it },
					onFabClickProvided = { action -> fabAction = action },
					popBackStack = popBackStack
				)
			}

			composable(NavDest.Calendar.toStringRoute()) {
				CalendarRoute(
					onNavigate = navigateToRoute,
					onShowSnackbar = { activeSnackbarEffect = it },
					popBackStack = popBackStack,
					onFabClickProvided = { action ->
						fabAction = action
					})
			}

			composable(NavDest.Category.toStringRoute()) {
				CategoryRoute(
					onNavigate = navigateToRoute,
					onShowSnackbar = { activeSnackbarEffect = it },
					popBackStack = popBackStack,
					onFabClickProvided = { action ->
						fabAction = action
					}
				)
			}

			composable(NavDest.Settings.toStringRoute()) {
				SettingsScreen()
			}

			composable(NavDest.ArchivedTasks.toStringRoute()) {
				ArchivedTasksRoute(
					onNavigate = navigateToRoute,
					onShowSnackbar = { activeSnackbarEffect = it },
					popBackStack = popBackStack
				)
			}

			composable(
				route = "taskScreen/{taskId}", arguments = listOf(
					navArgument("taskId") {
						type = NavType.IntType
						defaultValue = -1
					})
			) { backStackEntry ->
				val taskIdArg = backStackEntry.arguments?.getInt("taskId")?.takeIf { it != -1 }
				TaskDetailRoute(
					taskId = taskIdArg,
					onShowSnackbar = { activeSnackbarEffect = it },
					popBackStack = popBackStack
				)
			}

			composable(
				route = "categoryDetailScreen/{categoryId}", arguments = listOf(
					navArgument("categoryId") {
						type = NavType.IntType
						defaultValue = -1
					})) { backStackEntry ->
				val categoryIdArg = backStackEntry.arguments?.getInt("categoryId")?.takeIf { it != -1 }
				CategoryDetailRoute(
					categoryId = categoryIdArg,
					onNavigate = navigateToRoute,
					popBackStack = popBackStack
				)
			}
		}
	}
}
