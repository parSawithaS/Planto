package com.planto.ui.screens.allTasks.state

import com.planto.domain.usecase.task.TaskDeleteScope
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest

sealed interface AllTasksUiEvent {
	data class StatusSelected(val status: TaskStatusFilter) : AllTasksUiEvent
	data class DateFilterSelected(val dateFilter: TaskDateFilter) : AllTasksUiEvent
	data class CategorySelected(val categoryId: Int?) : AllTasksUiEvent
	data class SortOptionSelected(val sortOption: SortOption) : AllTasksUiEvent
	data class DateSectionToggled(val dateFilter: TaskDateFilter) : AllTasksUiEvent
	data class AddCategoryClicked(val visibility: Boolean) : AllTasksUiEvent
	data class AddCategory(val category: CategoryUiModel) : AllTasksUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : AllTasksUiEvent
	data class TaskStarToggled(val taskId: Int?) : AllTasksUiEvent
	data class TaskClicked(val taskId: Int?) : AllTasksUiEvent
	data class AddTaskClicked(val visibility: Boolean) : AllTasksUiEvent
	data class TaskDeleteClicked(val visibility: Boolean) : AllTasksUiEvent
	data class TaskArchiveClicked(val archived: Boolean) : AllTasksUiEvent
	data class AddTask(val task: TaskUiModel) : AllTasksUiEvent
	data object DeleteTask : AllTasksUiEvent
	data class ConfirmDeleteWithScope(val scope: TaskDeleteScope) : AllTasksUiEvent
	data object ClearFiltersClicked : AllTasksUiEvent

	data class SearchClicked(val visibility: Boolean) : AllTasksUiEvent
	data class SearchTextChanged(val text: String) : AllTasksUiEvent
	data class SortOptionClicked(val visibility: Boolean) : AllTasksUiEvent

	data class TaskSectionOptionClicked(val section: TaskSectionUiModel?) : AllTasksUiEvent
	data class DeleteAllCompletedOfSection(val section: TaskSectionUiModel?) : AllTasksUiEvent
	data class DeleteAllOfSection(val section: TaskSectionUiModel?) : AllTasksUiEvent
	data class ArchiveAllCompletedOfSection(val section: TaskSectionUiModel?) : AllTasksUiEvent
	data class ArchiveAllOfSection(val section: TaskSectionUiModel?) : AllTasksUiEvent

	data class NavigationRequest(val destination: NavDest? = null) : AllTasksUiEvent
	data object PopBackStack : AllTasksUiEvent
}
