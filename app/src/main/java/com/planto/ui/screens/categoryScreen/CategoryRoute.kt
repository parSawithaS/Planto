package com.planto.ui.screens.categoryScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.categoryScreen.components.CategoryModalEventHandler
import com.planto.ui.screens.categoryScreen.state.CategoryUiEvent
import com.planto.ui.screens.categoryScreen.state.CategoryViewModel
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
		onFabClickProvided?.invoke { event(CategoryUiEvent.AddCategoryClicked(true)) }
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
	CategoryScreen(
		state = uiState,
		onEvent = event,
		modifier = modifier
	)
}
