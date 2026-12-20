package com.planto.ui.screens.allTasks.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest

sealed interface AllTasksUiEvent {
	data class StatusSelected(val status: TaskSectionType) : AllTasksUiEvent
	data class DateFilterSelected(val dateFilter: TaskDateFilter) : AllTasksUiEvent
	data class CategorySelected(val categoryId: Int?) : AllTasksUiEvent
	data class ArchivedCategorySelected(val categoryId: Int?) : AllTasksUiEvent
	data class SortOptionSelected(val sortOption: SortOption) : AllTasksUiEvent
	data class DateSectionToggled(val dateFilter: TaskDateFilter) : AllTasksUiEvent
	data class SectionToggled(val section: TaskSectionType) : AllTasksUiEvent

	data class AddCategoryClicked(val visibility: Boolean) : AllTasksUiEvent
	data class AddCategory(val category: CategoryUiModel) : AllTasksUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : AllTasksUiEvent
	data class TaskStarToggled(val taskId: Int?) : AllTasksUiEvent
	data class TaskClicked(val taskId: Int?) : AllTasksUiEvent
	data class TaskOptionClicked(val visibility: Boolean, val taskId: Int?) : AllTasksUiEvent
	data class AddTaskClicked(val visibility: Boolean) : AllTasksUiEvent
	data class TaskDeleteClicked(val visibility: Boolean) : AllTasksUiEvent
	data class TaskArchiveClicked(val archived: Boolean) : AllTasksUiEvent
	data class AddTask(val task: TaskUiModel) : AllTasksUiEvent
	data object DeleteTask : AllTasksUiEvent
	data object ClearFiltersClicked : AllTasksUiEvent

	data class SearchClicked(val visibility: Boolean) : AllTasksUiEvent
	data class SearchTextChanged(val text: String) : AllTasksUiEvent
	data class ArchivedSearchTextChanged(val text: String) : AllTasksUiEvent
	data class SortOptionClicked(val visibility: Boolean) : AllTasksUiEvent
	data object ArchivedClicked : AllTasksUiEvent

	data class NavigationRequest(val destination: NavDest? = null) : AllTasksUiEvent
	data object PopBackStack : AllTasksUiEvent
}
