package com.planto.ui.screens.homeScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.homeScreen.components.HomeModalEventHandler
import com.planto.ui.screens.homeScreen.state.HomeUiEvent
import com.planto.ui.screens.homeScreen.state.HomeViewModel
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.Modifier

@Composable
fun HomeRoute(
	onNavigate: (String) -> Unit,
	onShowSnackbar: (UiEffect.ShowSnackbar) -> Unit,
	modifier: Modifier = Modifier,
	onFabClickProvided: (((() -> Unit)) -> Unit)? = null,
	popBackStack: () -> Unit,
) {
	val viewModel: HomeViewModel = koinViewModel()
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

	val event: (HomeUiEvent) -> Unit = { viewModel.onEvent(it) }

	LaunchedEffect(event) {
		onFabClickProvided?.invoke { event(HomeUiEvent.AddTaskClicked(true)) }
	}

	HomeModalEventHandler(uiState, event)
	HomeScreen(
		state = uiState,
		onEvent = event,
		modifier = modifier
	)
}
