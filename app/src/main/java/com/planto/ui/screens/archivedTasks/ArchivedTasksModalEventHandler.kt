@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.archivedTasks

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.ui.dialog.DeleteDialog
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiState

@Composable
fun ArchivedTasksModalEventHandler(
	state: ArchivedTasksUiState,
	onEvent: (ArchivedTasksUiEvent) -> Unit
) {


	if (state.taskDeleteVisibilityState) Dialog({
		onEvent(
			ArchivedTasksUiEvent.TaskDeleteClicked(
				false,
				null
			)
		)
	}) {
		DeleteDialog({ onEvent(ArchivedTasksUiEvent.TaskDeleteClicked(false, null)) }) {
			onEvent(ArchivedTasksUiEvent.DeleteTask)
		}
	}
}
