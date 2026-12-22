package com.planto.ui.screens.taskScreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.domain.rules.TaskRules
import com.planto.ui.bsh.SelectCategoryBottomSheet
import com.planto.ui.dialog.DatePickerDialog
import com.planto.ui.dialog.DeleteDialog
import com.planto.ui.dialog.SaveChangesDialog
import com.planto.ui.dialog.TimePickerDialog
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.ui.screens.taskScreen.state.DateFieldType
import com.planto.ui.screens.taskScreen.state.TaskDetailUiEvent
import com.planto.ui.screens.taskScreen.state.TaskDetailUiState
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.hasTime
import com.planto.utils.simpleDate.helpers.stripTimeDetails
import com.planto.utils.simpleDate.isDateNone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailModalEventHandler(
	state: TaskDetailUiState,
	onEvent: (TaskDetailUiEvent) -> Unit
) {
	if (state.deleteDialogVisible) {
		Dialog(onDismissRequest = { onEvent(TaskDetailUiEvent.DeleteClicked(false)) }) {
			DeleteDialog(
				onCancel = { onEvent(TaskDetailUiEvent.DeleteClicked(false)) },
				onConfirm = { onEvent(TaskDetailUiEvent.ConfirmDelete) }
			)
		}
	}

	if (state.saveDiscardDialogVisible) {
		SaveChangesDialog(
			onDismiss = { onEvent(TaskDetailUiEvent.DismissSaveDiscardDialog) },
			onDiscard = { onEvent(TaskDetailUiEvent.DiscardAndExit) },
			onSave = { onEvent(TaskDetailUiEvent.SaveAndExit) }
		)
	}

	val activeDateField = state.activeDatePickerField
	if (activeDateField != null) {
		val currentDate = when (activeDateField) {
			DateFieldType.CREATED -> state.task?.createdDate
			DateFieldType.DUE -> state.task?.dueDate
			DateFieldType.COMPLETED -> state.task?.completedDate
		}?.takeIf { !it.isDateNone() } ?: TaskRules.DefaultTaskDate

		DatePickerDialog(
			initialDate = currentDate.startDate.stripTimeDetails(),
			onChooseDate = { onEvent(TaskDetailUiEvent.DatePicked(PlantoDate.NormalDate(it))) },
			onDismiss = { onEvent(TaskDetailUiEvent.DismissDateTimePicker) }
		)
	}

	val activeTimeField = state.activeTimePickerField
	if (activeTimeField != null) {
		val currentTime = when (activeTimeField) {
			DateFieldType.CREATED -> state.task?.createdDate
			DateFieldType.DUE -> state.task?.dueDate
			DateFieldType.COMPLETED -> state.task?.completedDate
		}?.takeIf { it.hasTime() } ?: TaskRules.DefaultTaskTime

		TimePickerDialog(
			initialTime = currentTime.startDate,
			onChooseTime = { onEvent(TaskDetailUiEvent.TimePicked(it)) },
			onDismiss = { onEvent(TaskDetailUiEvent.DismissDateTimePicker) }
		)
	}

	if (state.categoryPickerVisible) {
		ModalBottomSheet(
			onDismissRequest = { onEvent(TaskDetailUiEvent.CategoryClicked(false)) },
			sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
		) {
			SelectCategoryBottomSheet(
				categories = state.categories,
				selectedCategoryId = state.task?.categoryId,
				onCategorySelected = { onEvent(TaskDetailUiEvent.CategorySelected(it)) },
				onAddCategoryClicked = { onEvent(TaskDetailUiEvent.AddCategoryClicked(true)) }
			)
		}
	}

	if (state.addCategoryVisible) {
		ModalBottomSheet(
			onDismissRequest = { onEvent(TaskDetailUiEvent.AddCategoryClicked(false)) },
			sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
		) {
			AddCategoryBottomSheet { category ->
				onEvent(TaskDetailUiEvent.AddCategory(category))
			}
		}
	}
}
