@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.homeScreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.ui.bsh.AddTaskBottomSheet
import com.planto.ui.dialog.DeleteDialog
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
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
			addCategoryClicked = { onEvent(HomeUiEvent.AddCategoryClicked(true)) },
			addTask = { onEvent(HomeUiEvent.AddTask(it)) })
	}
	if (state.addCategoryVisibilityState) ModalBottomSheet(
		{ onEvent(HomeUiEvent.AddCategoryClicked(false)) },
		sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		AddCategoryBottomSheet { onEvent(HomeUiEvent.AddCategory(it)) }
	}

	if (state.taskDeleteVisibilityState) Dialog({
		onEvent(
			HomeUiEvent.TaskDeleteClicked(
				null,
				false
			)
		)
	}) {
		DeleteDialog({ onEvent(HomeUiEvent.TaskDeleteClicked(null, false)) }) {
			onEvent(HomeUiEvent.DeleteTask)
		}
	}
}
