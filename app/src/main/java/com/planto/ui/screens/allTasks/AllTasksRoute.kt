package com.planto.ui.screens.allTasks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent
import com.planto.ui.screens.allTasks.state.AllTasksViewModel
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.Modifier

@Composable
fun AllTasksRoute(
	onNavigate: (String) -> Unit,
	onShowSnackbar: (UiEffect.ShowSnackbar) -> Unit,
	modifier: Modifier = Modifier,
	onFabClickProvided: (((() -> Unit)) -> Unit)? = null,
	popBackStack: () -> Unit,
) {
	val viewModel: AllTasksViewModel = koinViewModel()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		viewModel.uiEffect.collect { effect ->
			when (effect) {
				is UiEffect.Navigate -> onNavigate(effect.destination.toStringRoute())
				is UiEffect.ShowSnackbar -> onShowSnackbar(effect)
				is UiEffect.PopBackStack -> popBackStack()
			}
		}
	}

	val event: (AllTasksUiEvent) -> Unit = { viewModel.onEvent(it) }

	LaunchedEffect(event) {
		onFabClickProvided?.invoke { event(AllTasksUiEvent.AddTaskClicked(true)) }
	}

	AllTasksModalEventHandler(uiState, event)
	AllTasksScreen(
		state = uiState,
		onEvent = event,
		modifier = modifier
	)
}
