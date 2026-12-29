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

import com.planto.ui.dialog.TaskDeleteDialog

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
		val allTasks = state.todaySection.tasks + state.overdueSection.tasks + state.upcomingSection.tasks + state.noDateSection.tasks + state.recentlyCompletedSection.tasks
		val selectedTask = allTasks.find { it.id == state.selectedTaskIdToDelete }
		val isRepeating = selectedTask?.seriesId != null && !selectedTask.isCompleted
		TaskDeleteDialog(
			isRepeating = isRepeating,
			onCancel = { onEvent(HomeUiEvent.TaskDeleteClicked(null, false)) },
			onConfirm = { scope -> onEvent(HomeUiEvent.ConfirmDeleteWithScope(scope)) }
		)
	}
}
