package com.planto.ui.screens.calendarScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.ui.screens.UiEffect
import org.koin.androidx.compose.koinViewModel

import androidx.compose.ui.Modifier
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent
import com.planto.ui.screens.calendarScreen.state.CalendarViewModel

@Composable
fun CalendarRoute(
	onNavigate: (String) -> Unit,
	onShowSnackbar: (UiEffect.ShowSnackbar) -> Unit,
	popBackStack: () -> Unit,
	modifier: Modifier = Modifier,
	onFabClickProvided: (((() -> Unit)) -> Unit)? = null,
) {
	val viewModel: CalendarViewModel = koinViewModel()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()
	val event: (CalendarUiEvent) -> Unit = { viewModel.onEvent(it) }

	LaunchedEffect(event) {
		onFabClickProvided?.invoke { event(CalendarUiEvent.AddTaskClicked(true)) }
	}

	LaunchedEffect(Unit) {
		viewModel.uiEffect.collect { effect ->
			when (effect) {
				is UiEffect.Navigate -> onNavigate(effect.destination.toStringRoute())
				is UiEffect.ShowSnackbar -> onShowSnackbar(effect)
				is UiEffect.PopBackStack -> popBackStack()
			}
		}
	}

	CategoryModalEventHandler(uiState, event)
	CalendarScreen(
		state = uiState,
		onEvent = event,
		modifier = modifier
	)
}
