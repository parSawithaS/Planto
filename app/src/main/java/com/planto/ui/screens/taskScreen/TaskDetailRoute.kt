package com.planto.ui.screens.taskScreen

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.taskScreen.state.TaskDetailUiEvent
import com.planto.ui.screens.taskScreen.state.TaskDetailViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun TaskDetailRoute(
	taskId: Int?,
	onShowSnackbar: (UiEffect.ShowSnackbar) -> Unit,
	popBackStack: () -> Unit,
	modifier: Modifier = Modifier
) {
	val viewModel: TaskDetailViewModel = koinViewModel()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()
	val event: (TaskDetailUiEvent) -> Unit = { viewModel.onEvent(it) }

	BackHandler(enabled = uiState.hasChanges) {
		event(TaskDetailUiEvent.BackClicked)
	}

	LaunchedEffect(taskId) {
		event(TaskDetailUiEvent.LoadTask(taskId))
	}

	LaunchedEffect(Unit) {
		viewModel.uiEffect.collect { effect ->
			when (effect) {
				is UiEffect.ShowSnackbar -> onShowSnackbar(effect)
				is UiEffect.PopBackStack -> popBackStack()
				is UiEffect.Navigate -> Unit
			}
		}
	}

	TaskDetailModalEventHandler(state = uiState, onEvent = event)
	TaskDetailScreen(
		state = uiState,
		onEvent = event,
		modifier = modifier
	)
}
