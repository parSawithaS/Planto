package com.planto.ui.screens.homeScreen.state

import com.planto.ui.model.SnackbarType
import com.planto.ui.navigation.NavDest

sealed interface HomeUiEffect {
	data class Navigate(val destination: NavDest) : HomeUiEffect
	data class ShowSnackbar(
		val snackbarType: SnackbarType,
		val action: (() -> Unit)? = null
	) : HomeUiEffect
}
