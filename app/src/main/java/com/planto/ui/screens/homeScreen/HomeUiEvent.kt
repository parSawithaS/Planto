package com.planto.ui.screens.homeScreen

import com.planto.data.localDB.entity.CategoryEntity
import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.model.TaskUiModel
import com.planto.ui.navigation.NavBottomDests

/** Every user intent the home screen can emit. */
sealed interface HomeUiEvent {

	data class CategorySelected(val categoryId: Int?) : HomeUiEvent

	data class SectionToggled(val section: TaskSectionType) : HomeUiEvent

	data object AddCategoryClicked : HomeUiEvent
	data object AddTaskClicked : HomeUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : HomeUiEvent
	data class TaskStarToggled(val taskId: Int?) : HomeUiEvent
	data class TaskClicked(val taskId: Int?) : HomeUiEvent
	data class TaskDeleteClicked(val taskId: Int?) : HomeUiEvent

	data object SearchClicked : HomeUiEvent
	data object MoreClicked : HomeUiEvent

	data class DestinationSelected(val destination: NavBottomDests) : HomeUiEvent

	data class AddTask(val task: TaskEntity) : HomeUiEvent
	data class DeleteTask(val taskId: Int?) : HomeUiEvent
	data class AddCategory(val category: CategoryEntity) : HomeUiEvent

	data object ScreenEventDismissed : HomeUiEvent
}
