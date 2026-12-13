package com.planto.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.planto.R
import com.planto.ui.animation.bottomBarEnterTransition
import com.planto.ui.animation.bottomBarExitTransition
import com.planto.ui.animation.fabEnterTransition
import com.planto.ui.animation.fabExitTransition
import com.planto.ui.animation.navigationEnterTransition
import com.planto.ui.animation.navigationExitTransition
import com.planto.ui.animation.navigationPopEnterTransition
import com.planto.ui.animation.navigationPopExitTransition
import com.planto.ui.animation.topBarEnterTransition
import com.planto.ui.animation.topBarExitTransition
import com.planto.ui.components.AddFab
import com.planto.ui.components.AppBottomBar
import com.planto.ui.components.appSnackbarHost
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.calendarScreen.CalendarRoute
import com.planto.ui.screens.homeScreen.ArchivedRoute
import com.planto.ui.screens.homeScreen.HomeRoute
import com.planto.ui.screens.settingsScreen.SettingsScreen
import com.planto.ui.screens.taskScreen.TaskDetailScreen

@OptIn(ExperimentalMaterial3Api::class)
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

	val navigateToRoute: (String) -> Unit = { route ->
		val targetDest = NavDest.fromStringRoute(route)
		if (targetDest.hasBottomBar()) {
			navController.navigate(targetDest.toStringRoute()) {
				popUpTo(navController.graph.findStartDestination().id) {
					saveState = true
				}
				launchSingleTop = true
				restoreState = true
			}
		} else {
			navController.navigate(route) {
				launchSingleTop = true
			}
		}
	}

	Scaffold(
		snackbarHost = { SnackbarHost(snackbarHostState) },
		topBar = {
			AnimatedVisibility(
				visible = currentDestination == NavDest.ArchivedTasks ||
					currentDestination == NavDest.Settings ||
					currentDestination is NavDest.Task,
				enter = topBarEnterTransition(),
				exit = topBarExitTransition()
			) {
				when (currentDestination) {
					NavDest.ArchivedTasks -> {
						TopAppBar(
							title = { Text(stringResource(R.string.archive_task)) },
							navigationIcon = {
								IconButton(onClick = { navController.popBackStack() }) {
									Icon(
										imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
										contentDescription = null
									)
								}
							}
						)
					}

					NavDest.Settings -> {
						TopAppBar(
							title = { Text(stringResource(R.string.nav_settings)) }
						)
					}

					is NavDest.Task -> {
						TopAppBar(
							title = { Text(stringResource(R.string.task_description_label)) },
							navigationIcon = {
								IconButton(onClick = { navController.popBackStack() }) {
									Icon(
										imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
										contentDescription = null
									)
								}
							}
						)
					}

					else -> {}
				}
			}
		},
		bottomBar = {
			AnimatedVisibility(
				visible = currentDestination.hasBottomBar(),
				enter = bottomBarEnterTransition(),
				exit = bottomBarExitTransition()
			) {
				AppBottomBar(
					selectedDestination = currentDestination,
					onDestinationSelected = { dest ->
						if (dest != currentDestination) {
							navController.navigate(dest.toStringRoute()) {
								popUpTo(navController.graph.findStartDestination().id) {
									saveState = true
								}
								launchSingleTop = true
								restoreState = true
							}
						}
					}
				)
			}
		},
		floatingActionButton = {
			AnimatedVisibility(
				visible = currentDestination.hasBottomBar() && currentDestination != NavDest.Settings,
				enter = fabEnterTransition(),
				exit = fabExitTransition()
			) {
				AddFab {
					fabAction?.invoke()
				}
			}
		}
	) { innerPadding ->
		NavHost(
			navController = navController,
			startDestination = NavDest.Home.toStringRoute(),
			modifier = Modifier.padding(innerPadding),
			enterTransition = { navigationEnterTransition() },
			exitTransition = { navigationExitTransition() },
			popEnterTransition = { navigationPopEnterTransition() },
			popExitTransition = { navigationPopExitTransition() }
		) {
			composable(NavDest.Home.toStringRoute()) {
				HomeRoute(
					onNavigate = navigateToRoute,
					onShowSnackbar = { activeSnackbarEffect = it },
					onFabClickProvided = { action -> fabAction = action }
				)
			}

			composable(NavDest.Calendar.toStringRoute()) {
				CalendarRoute(
					onNavigate = navigateToRoute,
					onShowSnackbar = { activeSnackbarEffect = it },
					onFabClickProvided = { action ->
						fabAction = action
					}
				)
			}

			composable(NavDest.Settings.toStringRoute()) {
				SettingsScreen()
			}

			composable(NavDest.ArchivedTasks.toStringRoute()) {
				ArchivedRoute(
					onNavigate = navigateToRoute,
					onShowSnackbar = { activeSnackbarEffect = it }
				)
			}

			composable(
				route = "taskScreen/{taskId}",
				arguments = listOf(
					navArgument("taskId") {
						type = NavType.IntType
						defaultValue = -1
					}
				)
			) { backStackEntry ->
				val taskIdArg = backStackEntry.arguments?.getInt("taskId")?.takeIf { it != -1 }
				TaskDetailScreen(taskId = taskIdArg)
			}
		}
	}
}
