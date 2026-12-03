package com.planto.ui.components


import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

data class TextOptionUiModel(
	val text: String,
	val enabled: Boolean = true,
	val textStyle: TextStyle? = null,
	val textColor: Color? = null,
	val disabledTextColor: Color? = null
)
