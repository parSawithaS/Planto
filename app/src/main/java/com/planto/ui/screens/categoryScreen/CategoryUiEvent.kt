package com.planto.ui.screens.categoryScreen

import com.planto.ui.navigation.NavDest

sealed interface CategoryUiEvent {
	data class NavigationRequest(val destination: NavDest? = null) : CategoryUiEvent
	data object PopBackStack : CategoryUiEvent
}
