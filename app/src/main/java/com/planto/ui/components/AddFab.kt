package com.planto.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent

@Composable
fun AddFab(onClick: () -> Unit) {
	FloatingActionButton(
		onClick = onClick,
		shape = RoundedCornerShape(18.dp),
		containerColor = MaterialTheme.colorScheme.primary,
		contentColor = MaterialTheme.colorScheme.onPrimary,
	) {
		Icon(
			imageVector = Icons.Filled.Add,
			contentDescription = null,
			modifier = Modifier.size(28.dp),
		)
	}
}
