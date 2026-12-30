@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.calendarScreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import com.planto.R
import com.planto.domain.other.FilterTasksConfig
import com.planto.ui.bsh.AddTaskBottomSheet
import com.planto.ui.bsh.SectionOptionBottomSheet
import com.planto.ui.bsh.SectionOptionEvent
import com.planto.ui.dialog.ConfirmationDialog
import com.planto.ui.dialog.ConfirmationDialogData
import com.planto.ui.dialog.TaskDeleteDialog
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.ArchiveAllCompletedOfSection
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.ArchiveAllOfSection
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.DeleteAllCompletedOfSection
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.DeleteAllOfSection
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.NavigateToAllTasks
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.TaskSectionOptionClicked
import com.planto.ui.screens.calendarScreen.state.CalendarUiState
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.utils.isNotNull

@Composable
fun CalendarModalEventHandler(state: CalendarUiState, onEvent: (CalendarUiEvent) -> Unit) {
	val deleteAllConfirmationDialogData = ConfirmationDialogData.getDefaultDeleteAllDialog {}
	val archiveAllConfirmationDialogData = ConfirmationDialogData.getDefaultArchiveAllDialog {}

	var confirmationRequestData by remember { mutableStateOf<ConfirmationDialogData?>(null) }

	if (confirmationRequestData.isNotNull()) ConfirmationDialog(
		confirmationRequestData!!
	) {
		confirmationRequestData = null
	}

	if (state.taskDeleteVisibilityState) {
		val selectedTask = state.tasks.find { it.id == state.selectedTaskId }
		val isRepeating = selectedTask?.seriesId != null && !selectedTask.isCompleted
		Dialog({ onEvent(CalendarUiEvent.TaskDeleteClicked(false, null)) }) {
			TaskDeleteDialog(
				isRepeating = isRepeating,
				onCancel = { onEvent(CalendarUiEvent.TaskDeleteClicked(false, null)) },
				onConfirm = { scope -> onEvent(CalendarUiEvent.ConfirmDeleteWithScope(scope)) }
			)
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

	if (state.visibleTaskOptionMenu.isNotNull()) ModalBottomSheet(
		{ onEvent(TaskSectionOptionClicked(null)) },
		sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	) {
		SectionOptionBottomSheet(state.visibleTaskOptionMenu!!, false) {
			val section = state.visibleTaskOptionMenu

			when (it) {
				SectionOptionEvent.SeeAll -> {
					onEvent(TaskSectionOptionClicked(null))
					onEvent(
						NavigateToAllTasks(
							FilterTasksConfig.fromTaskSection(section)
								.copy(selectedCategoryId = state.selectedCategoryId)
						)
					)
				}

				SectionOptionEvent.DeleteAllCompleted -> {
					confirmationRequestData = deleteAllConfirmationDialogData.copy(
						titleRes = R.string.delete_all_completed_tasks,
						subtitleRes = R.string.this_action_deletes_all_completed_tasks_of_this_section_and_cannot_be_undo,
						centerTitle = false,
						icon = null,
						titleColor = null,
						onConfirm = {
							onEvent(TaskSectionOptionClicked(null))
							onEvent(DeleteAllCompletedOfSection(section))
						}
					)
				}

				SectionOptionEvent.ToggleArchiveAll -> confirmationRequestData =
					archiveAllConfirmationDialogData.copy(
						titleRes = R.string.archive_completed_tasks,
						subtitleRes = R.string.archive_completed_tasks_subtitle,
						onConfirm = {
							onEvent(TaskSectionOptionClicked(null))
							onEvent(ArchiveAllCompletedOfSection(section))
						}
					)

				SectionOptionEvent.ArchiveAll -> confirmationRequestData =
					archiveAllConfirmationDialogData.copy(
						onConfirm = {
							onEvent(TaskSectionOptionClicked(null))
							onEvent(ArchiveAllOfSection(section))
						}
					)

				SectionOptionEvent.DeleteAll -> confirmationRequestData =
					deleteAllConfirmationDialogData.copy(
						onConfirm = {
							onEvent(TaskSectionOptionClicked(null))
							onEvent(DeleteAllOfSection(section))
						}
					)
			}
		}
	}
}
