package com.planto.ui.screens.calendarScreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.ui.components.bsh.TextOptionBottomSheet
import com.planto.ui.components.dialog.DeleteDialog
import com.planto.ui.model.task.TextOptionUiModel
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent
import com.planto.ui.screens.calendarScreen.state.CalendarUiState
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.ui.screens.taskListScreen.AddTaskBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryModalEventHandler(state: CalendarUiState, onEvent: (CalendarUiEvent) -> Unit) {
	if (state.taskDeleteVisibilityState) Dialog({ onEvent(CalendarUiEvent.TaskDeleteClicked(false)) }) {
		DeleteDialog({ onEvent(CalendarUiEvent.TaskDeleteClicked(false)) }) {
			onEvent(CalendarUiEvent.DeleteTask)
		}
	}

	if (state.taskOptionVisibilityState) ModalBottomSheet(
		{ onEvent(CalendarUiEvent.TaskOptionClicked(false, null)) },
		sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		TextOptionBottomSheet(
			TextOptionUiModel.getTaskOptionsList()
		) {
			when (it.id) {
				1 -> onEvent(CalendarUiEvent.TaskDeleteClicked(true))
				2 -> onEvent(CalendarUiEvent.TaskArchiveClicked)
			}
		}
	}

	if (state.addTaskVisibilityState) ModalBottomSheet({
		onEvent(
			CalendarUiEvent.AddTaskClicked(
				false
			)
		)
	}) {
		AddTaskBottomSheet(
			state.categories,
			state.selectedCategoryId,
			state.selectedDate,
			{ onEvent(CalendarUiEvent.AddCategoryClicked(true)) },
			{ onEvent(CalendarUiEvent.AddTask(it)) })
	}
	if (state.addCategoryVisibilityState) ModalBottomSheet({
		onEvent(
			CalendarUiEvent.AddCategoryClicked(
				false
			)
		)
	}) {
		AddCategoryBottomSheet { onEvent(CalendarUiEvent.AddCategory(it)) }
	}
}