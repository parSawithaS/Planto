package com.planto.ui.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

data class UiFilterModel(
	val id: Int,
	@StringRes val nameRes: Int
)
