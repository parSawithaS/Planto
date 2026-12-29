package com.planto.ui.screens.archivedTasks.state

import com.planto.domain.usecase.task.TaskDeleteScope
import com.planto.ui.model.task.TaskSectionType

sealed interface ArchivedTasksUiEvent {
	data class CategorySelected(val categoryId: Int?) : ArchivedTasksUiEvent
	data class SearchTextChanged(val text: String) : ArchivedTasksUiEvent
	data class SectionToggled(val sectionType: TaskSectionType) : ArchivedTasksUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : ArchivedTasksUiEvent
	data class TaskStarToggled(val taskId: Int?) : ArchivedTasksUiEvent
	data class TaskClicked(val taskId: Int?) : ArchivedTasksUiEvent
	data class TaskDeleteClicked(val visibility: Boolean, val taskId: Int?) : ArchivedTasksUiEvent
	data class TaskUnarchiveClicked(val taskId: Int?) : ArchivedTasksUiEvent
	data object DeleteTask : ArchivedTasksUiEvent
	data class ConfirmDeleteWithScope(val scope: TaskDeleteScope) : ArchivedTasksUiEvent

	data object PopBackStack : ArchivedTasksUiEvent
}
