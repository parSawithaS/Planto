@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.archivedTasks

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.ui.bsh.TextOptionBottomSheet
import com.planto.ui.dialog.DeleteDialog
import com.planto.ui.model.task.TextOptionUiModel
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiState

@Composable
fun ArchivedTasksModalEventHandler(
	state: ArchivedTasksUiState,
	onEvent: (ArchivedTasksUiEvent) -> Unit
) {
	if (state.taskOptionVisibilityState) ModalBottomSheet(
		{ onEvent(ArchivedTasksUiEvent.TaskOptionClicked(false, null)) },
		sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		TextOptionBottomSheet(TextOptionUiModel.getArchivedTaskOptionsList()) {
			when (it.id) {
				1 -> onEvent(ArchivedTasksUiEvent.TaskDeleteClicked(true))
				2 -> onEvent(ArchivedTasksUiEvent.TaskUnarchiveClicked)
			}
		}
	}

	if (state.taskDeleteVisibilityState) Dialog({ onEvent(ArchivedTasksUiEvent.TaskDeleteClicked(false)) }) {
		DeleteDialog({ onEvent(ArchivedTasksUiEvent.TaskDeleteClicked(false)) }) {
			onEvent(ArchivedTasksUiEvent.DeleteTask)
		}
	}
}
