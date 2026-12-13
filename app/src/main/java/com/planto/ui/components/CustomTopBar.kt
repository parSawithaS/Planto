package com.planto.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CustomTopBar(
	title: String,
	modifier: Modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
	homeButton: Boolean = false,
	homeAction: () -> Unit = {}
) {
	Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
		if (homeButton) CustomIconButton(
			imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
			onClick = homeAction
		)

		Text(
			title,
			style = MaterialTheme.typography.titleLarge,
			modifier = Modifier.padding(horizontal = 4.dp)
		)
	}
}