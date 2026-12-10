@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.homeScreen.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.ui.components.bsh.TextOptionBottomSheet
import com.planto.ui.components.dialog.DeleteDialog
import com.planto.ui.model.SnackbarType
import com.planto.ui.model.task.TextOptionUiModel
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.ui.screens.taskListScreen.AddTaskBottomSheet
import com.planto.ui.screens.homeScreen.state.HomeUiEvent
import com.planto.ui.screens.homeScreen.state.HomeUiState

@Composable
fun HomeModalEventHandler(
	state: HomeUiState, onEvent: (HomeUiEvent) -> Unit
) {
	if (state.addTaskVisibilityState) ModalBottomSheet(
		{ onEvent(HomeUiEvent.AddTaskClicked(false)) }, sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		AddTaskBottomSheet(
			state.categories,
			state.selectedCategoryId,
			{ onEvent(HomeUiEvent.AddCategoryClicked(true)) },
			{ onEvent(HomeUiEvent.AddTask(it)) })
	}
	if (state.addCategoryVisibilityState) ModalBottomSheet(
		{ onEvent(HomeUiEvent.AddCategoryClicked(false)) },
		sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		AddCategoryBottomSheet { onEvent(HomeUiEvent.AddCategory(it)) }
	}

	if (state.taskOptionVisibilityState) ModalBottomSheet(
		{ onEvent(HomeUiEvent.TaskOptionClicked(false, null)) },
		sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		TextOptionBottomSheet(
			if (state.archivedTasksVisibilityState) TextOptionUiModel.getArchivedTaskOptionsList() else TextOptionUiModel.getTaskOptionsList()
		) {
			when (it.id) {
				1 -> onEvent(HomeUiEvent.TaskDeleteClicked(true))
				2 -> {
					// Fixed: ViewModel captures selectedTaskId before dismissing options
					onEvent(HomeUiEvent.TaskArchiveClicked(!state.archivedTasksVisibilityState))
				}
			}
		}
	}

	if (state.taskDeleteVisibilityState) Dialog({ onEvent(HomeUiEvent.TaskDeleteClicked(false)) }) {
		DeleteDialog({ onEvent(HomeUiEvent.TaskDeleteClicked(false)) }) {
			onEvent(HomeUiEvent.DeleteTask)
		}
	}
}
