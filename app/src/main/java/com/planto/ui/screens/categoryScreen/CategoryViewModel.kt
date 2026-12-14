package com.planto.ui.screens.categoryScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.ui.screens.UiEffect
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoryViewModel : ViewModel() {

	private val _uiState = MutableStateFlow(CategoryUiState())
	val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	fun onEvent(event: CategoryUiEvent) {
		viewModelScope.launch {
			when (event) {
				is CategoryUiEvent.NavigationRequest -> {
					event.destination?.let { _uiEffect.emit(UiEffect.Navigate(it)) }
				}

				CategoryUiEvent.PopBackStack -> _uiEffect.emit(UiEffect.PopBackStack())
			}
		}
	}
}
