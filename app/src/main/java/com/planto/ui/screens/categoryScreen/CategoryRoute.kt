package com.planto.ui.screens.categoryScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.ui.screens.UiEffect
import org.koin.androidx.compose.koinViewModel

@Composable
fun CategoryRoute(
	onNavigate: (String) -> Unit,
	onShowSnackbar: (UiEffect.ShowSnackbar) -> Unit,
	popBackStack: () -> Unit,
	modifier: Modifier = Modifier,
	onFabClickProvided: (((() -> Unit)) -> Unit)? = null,
) {
	val viewModel: CategoryViewModel = koinViewModel()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()
	val event: (CategoryUiEvent) -> Unit = { viewModel.onEvent(it) }

	LaunchedEffect(event) {
		onFabClickProvided?.invoke {}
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

	CategoryScreen(
		state = uiState,
		onEvent = event,
		modifier = modifier
	)
}
