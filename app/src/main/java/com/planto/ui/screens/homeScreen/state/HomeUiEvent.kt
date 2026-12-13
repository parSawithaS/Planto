package com.planto.ui.screens.homeScreen.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest

sealed interface HomeUiEvent {
	data class CategorySelected(val categoryId: Int?) : HomeUiEvent
	data class ArchivedCategorySelected(val categoryId: Int?) : HomeUiEvent
	data class AddCategoryClicked(val visibility: Boolean) : HomeUiEvent
	data class AddCategory(val category: CategoryUiModel) : HomeUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : HomeUiEvent
	data class TaskStarToggled(val taskId: Int?) : HomeUiEvent
	data class TaskClicked(val taskId: Int?) : HomeUiEvent
	data class TaskOptionClicked(val visibility: Boolean, val taskId: Int?) : HomeUiEvent
	data class AddTaskClicked(val visibility: Boolean) : HomeUiEvent
	data class TaskDeleteClicked(val visibility: Boolean) : HomeUiEvent
	data class TaskArchiveClicked(val archived: Boolean) : HomeUiEvent
	data class AddTask(val task: TaskUiModel) : HomeUiEvent
	data object DeleteTask : HomeUiEvent

	data class SectionToggled(val section: TaskSectionType) : HomeUiEvent
	data object ArchivedClicked : HomeUiEvent
	data class SearchClicked(val visibility: Boolean) : HomeUiEvent
	data class SearchTextChanged(val text: String) : HomeUiEvent
	data class ArchivedSearchTextChanged(val text: String) : HomeUiEvent

	data class NavigationRequest(val destination: NavDest? = null) : HomeUiEvent
	data object PopBackStack : HomeUiEvent
}
