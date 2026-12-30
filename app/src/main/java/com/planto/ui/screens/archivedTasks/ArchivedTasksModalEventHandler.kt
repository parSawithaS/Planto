@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.archivedTasks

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
import com.planto.ui.bsh.SectionOptionBottomSheet
import com.planto.ui.bsh.SectionOptionEvent
import com.planto.ui.dialog.ConfirmationDialog
import com.planto.ui.dialog.ConfirmationDialogData
import com.planto.ui.dialog.TaskDeleteDialog
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent.DeleteAllCompletedOfSection
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent.DeleteAllOfSection
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent.TaskSectionOptionClicked
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent.UnarchiveAllCompletedOfSection
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent.UnarchiveAllOfSection
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiState
import com.planto.utils.isNotNull

@Composable
fun ArchivedTasksModalEventHandler(
	state: ArchivedTasksUiState,
	onEvent: (ArchivedTasksUiEvent) -> Unit
) {
	val deleteAllConfirmationDialogData = ConfirmationDialogData.getDefaultDeleteAllDialog {}
	val archiveAllConfirmationDialogData = ConfirmationDialogData.getDefaultArchiveAllDialog {}

	var confirmationRequestData by remember { mutableStateOf<ConfirmationDialogData?>(null) }

	if (confirmationRequestData.isNotNull()) ConfirmationDialog(
		confirmationRequestData!!
	) {
		confirmationRequestData = null
	}

	if (state.taskDeleteVisibilityState) Dialog({
		onEvent(
			ArchivedTasksUiEvent.TaskDeleteClicked(
				false,
				null
			)
		)
	}) {
		val archivedTasks = state.archivedSections.flatMap { it.tasks }
		val selectedTask = archivedTasks.find { it.id == state.selectedTaskIdToDelete }
		val isRepeating = selectedTask?.seriesId != null && !selectedTask.isCompleted
		TaskDeleteDialog(
			isRepeating = isRepeating,
			onCancel = { onEvent(ArchivedTasksUiEvent.TaskDeleteClicked(false, null)) },
			onConfirm = { scope -> onEvent(ArchivedTasksUiEvent.ConfirmDeleteWithScope(scope)) }
		)
	}

	if (state.visibleTaskOptionMenu.isNotNull()) ModalBottomSheet(
		{ onEvent(TaskSectionOptionClicked(null)) },
		sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	) {
		SectionOptionBottomSheet(state.visibleTaskOptionMenu!!, true) {
			val section = state.visibleTaskOptionMenu

			when (it) {
				SectionOptionEvent.SeeAll -> {
					onEvent(TaskSectionOptionClicked(null))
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
						titleRes = R.string.unarchive_completed_tasks,
						subtitleRes = R.string.archive_completed_tasks_subtitle,
						confirmButtonRes = R.string.unarchive,
						onConfirm = {
							onEvent(TaskSectionOptionClicked(null))
							onEvent(UnarchiveAllCompletedOfSection(section))
						}
					)

				SectionOptionEvent.ArchiveAll -> confirmationRequestData =
					archiveAllConfirmationDialogData.copy(
						titleRes = R.string.unarchive_all_tasks,
						confirmButtonRes = R.string.unarchive,
						onConfirm = {
							onEvent(TaskSectionOptionClicked(null))
							onEvent(UnarchiveAllOfSection(section))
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
