package com.planto.ui.screens.taskScreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.R
import com.planto.data.mapper.RecurrenceMapper
import com.planto.domain.other.TaskRules
import com.planto.domain.usecase.task.TaskEditScope
import com.planto.ui.bsh.SelectCategoryBottomSheet
import com.planto.ui.bsh.TaskRepetitionBsh
import com.planto.ui.dialog.ConfirmationDialog
import com.planto.ui.dialog.ConfirmationDialogData
import com.planto.ui.dialog.DatePickerDialog
import com.planto.ui.dialog.TaskDeleteDialog
import com.planto.ui.dialog.TaskEditScopeDialog
import com.planto.ui.dialog.TimePickerDialog
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.ui.screens.taskScreen.state.DateFieldType
import com.planto.ui.screens.taskScreen.state.TaskDetailUiEvent
import com.planto.ui.screens.taskScreen.state.TaskDetailUiState
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.hasTime
import com.planto.utils.simpleDate.helpers.stripTimeDetails
import com.planto.utils.simpleDate.isDateNone
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailModalEventHandler(
	state: TaskDetailUiState,
	onEvent: (TaskDetailUiEvent) -> Unit
) {
	if (state.deleteDialogVisible) {
		Dialog(onDismissRequest = { onEvent(TaskDetailUiEvent.DeleteClicked(false)) }) {
			val isRepeating = state.task?.seriesId != null && !state.task.isCompleted
			TaskDeleteDialog(
				isRepeating = isRepeating,
				onCancel = { onEvent(TaskDetailUiEvent.DeleteClicked(false)) },
				onConfirm = { scope -> onEvent(TaskDetailUiEvent.ConfirmDeleteWithScope(scope)) }
			)
		}
	}

	if (state.editScopeDialogVisible) {
		Dialog(onDismissRequest = { onEvent(TaskDetailUiEvent.ConfirmEditScope(TaskEditScope.ONLY_THIS)) }) {
			TaskEditScopeDialog(
				onCancel = { onEvent(TaskDetailUiEvent.ConfirmEditScope(TaskEditScope.ONLY_THIS)) },
				onConfirm = { scope -> onEvent(TaskDetailUiEvent.ConfirmEditScope(scope)) }
			)
		}
	}

	if (state.repeatPickerVisible) {
		ModalBottomSheet(
			onDismissRequest = { onEvent(TaskDetailUiEvent.RepeatClicked(false)) },
			sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
		) {
			val anchorDate = state.task?.dueDate?.let { RecurrenceMapper.plantoDateToLocalDate(it) }
				?: LocalDate.now()
			TaskRepetitionBsh(
				initialRecurrence = state.task?.recurrence,
				anchorDate = anchorDate,
				anchorPlantoDate = state.task?.dueDate,
				onDismiss = { onEvent(TaskDetailUiEvent.RepeatClicked(false)) },
				onApply = { recurrence ->
					onEvent(TaskDetailUiEvent.RecurrenceChanged(recurrence))
					onEvent(TaskDetailUiEvent.RepeatClicked(false))
				}
			)
		}
	}

	if (state.saveDiscardDialogVisible) {
		ConfirmationDialog(
			ConfirmationDialogData(
				titleRes = R.string.save_changes,
				subtitleRes = R.string.you_have_unsaved_changes_do_you_want_to_save_them_before_leaving,
				confirmButtonRes = R.string.save,
				cancelButtonRes = R.string.discard,
				onDismiss = { onEvent(TaskDetailUiEvent.DismissSaveDiscardDialog) },
				onCancel = { onEvent(TaskDetailUiEvent.DiscardAndExit) },
				onConfirm = { onEvent(TaskDetailUiEvent.SaveAndExit) }
			)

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
				selectedCategoryId = state.task?.category?.id,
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
