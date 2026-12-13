package com.planto.ui.screens

import com.planto.ui.model.SnackbarType
import com.planto.ui.navigation.NavDest
import java.util.UUID

sealed class UiEffect(val id: String) {

	data class Navigate(val destination: NavDest, val navigationId: String = generateId()) : UiEffect(navigationId)
	data class ShowSnackbar(
		val snackbarType: SnackbarType,
		val action: (() -> Unit)? = null,
		val snackbarId: String = generateId()
	) : UiEffect(snackbarId)
	data class PopBackStack(
		val popId: String = generateId()
	) : UiEffect(popId)

	companion object {
		private val generateId : () -> String = { UUID.randomUUID().toString() }

	}

}