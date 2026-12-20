package com.planto.ui.screens.homeScreen.state

import com.planto.domain.config.AllTasksScreenFilterConfig
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest

sealed interface HomeUiEvent {
	data class AddCategoryClicked(val visibility: Boolean) : HomeUiEvent
	data class AddCategory(val category: CategoryUiModel) : HomeUiEvent
	data class FilterSelected(val id: Int) : HomeUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : HomeUiEvent
	data class TaskStarToggled(val taskId: Int?) : HomeUiEvent
	data class TaskClicked(val taskId: Int?) : HomeUiEvent
	data class TaskOptionClicked(val visibility: Boolean, val taskId: Int?) : HomeUiEvent
	data class AddTaskClicked(val visibility: Boolean) : HomeUiEvent
	data class TaskDeleteClicked(val visibility: Boolean) : HomeUiEvent
	data class TaskArchiveClicked(val archived: Boolean) : HomeUiEvent
	data object ClearFiltersClicked : HomeUiEvent
	data class AddTask(val task: TaskUiModel) : HomeUiEvent
	data object DeleteTask : HomeUiEvent

	data class TaskSectionToggled(val section: TaskSectionUiModel) : HomeUiEvent

	data class SearchClicked(val visibility: Boolean) : HomeUiEvent
	data class SearchTextChanged(val text: String) : HomeUiEvent
	data object ArchivedClicked : HomeUiEvent

	data class NavigateToAllTasks(
		val filters: AllTasksScreenFilterConfig
	) : HomeUiEvent

	data class NavigationRequest(val destination: NavDest? = null) : HomeUiEvent
}
