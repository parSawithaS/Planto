@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.allTasks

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
import com.planto.ui.bsh.AddTaskBottomSheet
import com.planto.ui.bsh.SectionOptionBottomSheet
import com.planto.ui.bsh.SectionOptionEvent
import com.planto.ui.bsh.SortOptionBottomSheet
import com.planto.ui.dialog.ConfirmationDialog
import com.planto.ui.dialog.ConfirmationDialogData
import com.planto.ui.dialog.TaskDeleteDialog
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.ArchiveAllCompletedOfSection
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.ArchiveAllOfSection
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.DateFilterSelected
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.DeleteAllCompletedOfSection
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.DeleteAllOfSection
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.TaskSectionOptionClicked
import com.planto.ui.screens.allTasks.state.AllTasksUiState
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.utils.isNotNull

@Composable
fun AllTasksModalEventHandler(
	state: AllTasksUiState, onEvent: (AllTasksUiEvent) -> Unit
) {
	val deleteAllConfirmationDialogData = ConfirmationDialogData.getDefaultDeleteAllDialog {}
	val archiveAllConfirmationDialogData = ConfirmationDialogData.getDefaultArchiveAllDialog {}

	var confirmationRequestData by remember { mutableStateOf<ConfirmationDialogData?>(null) }

	if (confirmationRequestData.isNotNull()) ConfirmationDialog(
		confirmationRequestData!!
	) {
		confirmationRequestData = null
	}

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

	if (state.visibleTaskOptionMenu.isNotNull()) ModalBottomSheet(
		{ onEvent(TaskSectionOptionClicked(null)) },
		sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	) {
		SectionOptionBottomSheet(state.visibleTaskOptionMenu!!, false) {
			val section = state.visibleTaskOptionMenu

			when (it) {
				SectionOptionEvent.SeeAll -> {
					onEvent(TaskSectionOptionClicked(null))
					onEvent(DateFilterSelected(section.type))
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
