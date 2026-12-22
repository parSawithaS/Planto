package com.planto.ui.screens.archivedTasks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ArchivedTasksRoute(
	onNavigate: (NavDest) -> Unit,
	onShowSnackbar: (UiEffect.ShowSnackbar) -> Unit,
	popBackStack: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val viewModel: ArchivedTasksViewModel = koinViewModel()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		viewModel.uiEffect.collect { effect ->
			when (effect) {
				is UiEffect.Navigate -> onNavigate(effect.destination)
				is UiEffect.ShowSnackbar -> onShowSnackbar(effect)
				is UiEffect.PopBackStack -> popBackStack()
			}
		}
	}

	val event: (ArchivedTasksUiEvent) -> Unit = { viewModel.onEvent(it) }

	ArchivedTasksModalEventHandler(uiState, event)
	ArchivedTasksScreen(
		state = uiState,
		onEvent = event,
		modifier = modifier
	)
}
