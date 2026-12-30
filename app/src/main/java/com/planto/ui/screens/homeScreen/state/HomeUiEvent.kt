package com.planto.ui.screens.homeScreen.state

import com.planto.domain.other.FilterTasksConfig
import com.planto.domain.usecase.task.TaskDeleteScope
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest

sealed interface HomeUiEvent {
	data class AddCategoryClicked(val visibility: Boolean) : HomeUiEvent
	data class AddCategory(val category: CategoryUiModel) : HomeUiEvent
	data class DateFilterSelected(val filter: TaskDateFilter) : HomeUiEvent
	data class CategorySelected(val categoryId: Int?) : HomeUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : HomeUiEvent
	data class TaskStarToggled(val taskId: Int?) : HomeUiEvent
	data class TaskClicked(val taskId: Int?) : HomeUiEvent
	data class AddTaskClicked(val visibility: Boolean) : HomeUiEvent
	data class TaskDeleteClicked(val id: Int?, val visibility: Boolean) : HomeUiEvent
	data class TaskArchiveClicked(val id: Int?) : HomeUiEvent
	data object ClearFiltersClicked : HomeUiEvent
	data class AddTask(val task: TaskUiModel) : HomeUiEvent
	data object DeleteTask : HomeUiEvent
	data class ConfirmDeleteWithScope(val scope: TaskDeleteScope) : HomeUiEvent

	data class TaskSectionToggled(val section: TaskSectionUiModel) : HomeUiEvent
	data class TaskSectionOptionClicked(val section: TaskSectionUiModel?) : HomeUiEvent

	data class DeleteAllCompletedOfSection(val section: TaskSectionUiModel?) : HomeUiEvent
	data class DeleteAllOfSection(val section: TaskSectionUiModel?) : HomeUiEvent
	data class ArchiveAllCompletedOfSection(val section: TaskSectionUiModel?) : HomeUiEvent
	data class ArchiveAllOfSection(val section: TaskSectionUiModel?) : HomeUiEvent

	data class SearchClicked(val visibility: Boolean) : HomeUiEvent
	data class SearchTextChanged(val text: String) : HomeUiEvent
	data object ArchivedClicked : HomeUiEvent

	data class NavigateToAllTasks(
		val filters: FilterTasksConfig
	) : HomeUiEvent

	data class NavigationRequest(val destination: NavDest? = null) : HomeUiEvent
}
