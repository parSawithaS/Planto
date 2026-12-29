@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.allTasks

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.ui.bsh.AddTaskBottomSheet
import com.planto.ui.bsh.SortOptionBottomSheet
import com.planto.ui.bsh.TextOptionBottomSheet
import com.planto.ui.dialog.DeleteDialog
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TextOptionUiModel
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent
import com.planto.ui.screens.allTasks.state.AllTasksUiState
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet

import com.planto.ui.dialog.TaskDeleteDialog

@Composable
fun AllTasksModalEventHandler(
	state: AllTasksUiState, onEvent: (AllTasksUiEvent) -> Unit
) {
	if (state.addTaskVisibilityState) ModalBottomSheet(
		{ onEvent(AllTasksUiEvent.AddTaskClicked(false)) },
		sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		AddTaskBottomSheet(
			state.categories,
			state.filters.selectedCategoryId,
			addCategoryClicked = { onEvent(AllTasksUiEvent.AddCategoryClicked(true)) },
			addTask = { onEvent(AllTasksUiEvent.AddTask(it)) })
	}
	if (state.addCategoryVisibilityState) ModalBottomSheet(
		{ onEvent(AllTasksUiEvent.AddCategoryClicked(false)) },
		sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		AddCategoryBottomSheet { onEvent(AllTasksUiEvent.AddCategory(it)) }
	}

	if (state.taskOptionVisibilityState) ModalBottomSheet(
		{ onEvent(AllTasksUiEvent.TaskOptionClicked(false, null)) },
		sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		TextOptionBottomSheet(TextOptionUiModel.getTaskOptionsList()) {
			when (it.id) {
				1 -> onEvent(AllTasksUiEvent.TaskDeleteClicked(true))
				2 -> onEvent(AllTasksUiEvent.TaskArchiveClicked(true))
			}
		}
	}

	if (state.sortOptionVisibilityState) {
		SortOptionBottomSheet(
			currentSort = state.sortOption,
			onSortSelected = { onEvent(AllTasksUiEvent.SortOptionSelected(it)) },
			onDismissRequest = { onEvent(AllTasksUiEvent.SortOptionClicked(false)) }
		)
	}

	if (state.taskDeleteVisibilityState) Dialog({ onEvent(AllTasksUiEvent.TaskDeleteClicked(false)) }) {
		val selectedTask = state.tasks.find { it.id == state.selectedTaskId }
		val isRepeating = selectedTask?.seriesId != null && !selectedTask.isCompleted
		TaskDeleteDialog(
			isRepeating = isRepeating,
			onCancel = { onEvent(AllTasksUiEvent.TaskDeleteClicked(false)) },
			onConfirm = { scope -> onEvent(AllTasksUiEvent.ConfirmDeleteWithScope(scope)) }
		)
	}
}
