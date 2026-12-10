package com.planto.ui.screens.homeScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.ui.components.appSnackbarHost
import com.planto.ui.screens.homeScreen.components.HomeModalEventHandler
import com.planto.ui.screens.homeScreen.state.HomeUiEffect
import com.planto.ui.screens.homeScreen.state.HomeUiEvent
import com.planto.ui.screens.homeScreen.state.HomeViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(
	onNavigate: (String) -> Unit
) {
	val viewModel: HomeViewModel = koinViewModel()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()
	var activeSnackbarEffect by remember { mutableStateOf<HomeUiEffect.ShowSnackbar?>(null) }

	LaunchedEffect(Unit) {
		viewModel.uiEffect.collect { effect ->
			when (effect) {
				is HomeUiEffect.Navigate -> onNavigate(effect.destination.toStringRoute())
				is HomeUiEffect.ShowSnackbar -> activeSnackbarEffect = effect
			}
		}
	}

	val event: (HomeUiEvent) -> Unit = { viewModel.onEvent(it) }

	val snackbarHost = appSnackbarHost(
		snackbarEffect = activeSnackbarEffect,
		onDismiss = { activeSnackbarEffect = null }
	)

	HomeModalEventHandler(uiState, event)
	if (!uiState.archivedTasksVisibilityState) HomeScreen(uiState, snackbarHost, event)
	else ArchivedTasksScreen(uiState, snackbarHost, event) { event(HomeUiEvent.ArchivedClicked(false)) }
}
