package com.planto.ui.screens.archivedTasks

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.ui.dialog.TaskDeleteDialog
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
		val archivedTasks = state.archivedSections.flatMap { it.tasks }
		val selectedTask = archivedTasks.find { it.id == state.selectedTaskIdToDelete }
		val isRepeating = selectedTask?.seriesId != null && !selectedTask.isCompleted
		TaskDeleteDialog(
			isRepeating = isRepeating,
			onCancel = { onEvent(ArchivedTasksUiEvent.TaskDeleteClicked(false, null)) },
			onConfirm = { scope -> onEvent(ArchivedTasksUiEvent.ConfirmDeleteWithScope(scope)) }
		)
	}
}
