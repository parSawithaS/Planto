package com.planto.ui.screens.categoryScreen.categoryDetailScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.ui.screens.UiEffect
import org.koin.androidx.compose.koinViewModel

@Composable
fun CategoryDetailRoute(
	categoryId: Int?,
	onNavigate: (String) -> Unit = {},
	popBackStack: () -> Unit = {},
	modifier: Modifier = Modifier,
	viewModel: CategoryDetailViewModel = koinViewModel(),
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()
	val event: (CategoryDetailUiEvent) -> Unit = { viewModel.onEvent(it) }

	LaunchedEffect(categoryId) {
		viewModel.onEvent(CategoryDetailUiEvent.LoadCategory(categoryId))
	}

	LaunchedEffect(Unit) {
		viewModel.uiEffect.collect { effect ->
			when (effect) {
				is UiEffect.Navigate -> onNavigate(effect.destination.toStringRoute())
				is UiEffect.PopBackStack -> popBackStack()
				else -> {}
			}
		}
	}

	CategoryDetailScreen(
		state = uiState,
		onEvent = viewModel::onEvent,
		popBackStack = popBackStack,
		modifier = modifier,
	)
	CategoryDetailModalEventHandler(
		state = uiState,
		onEvent = event
	)
}
