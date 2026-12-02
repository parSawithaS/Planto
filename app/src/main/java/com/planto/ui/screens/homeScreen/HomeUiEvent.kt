package com.planto.ui.screens.homeScreen

import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.navigation.NavBottomDests

/** Every user intent the home screen can emit. */
sealed interface HomeUiEvent {

	data class CategorySelected(val categoryId: Int?) : HomeUiEvent

	data object AddCategoryClicked : HomeUiEvent

	data class SectionToggled(val section: TaskSectionType) : HomeUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : HomeUiEvent

	data class TaskStarToggled(val taskId: Int?) : HomeUiEvent

	data class TaskClicked(val taskId: Int?) : HomeUiEvent

	data class TaskOptionsClicked(val taskId: Int?) : HomeUiEvent

	data object SearchClicked : HomeUiEvent

	data object MoreClicked : HomeUiEvent

	data object AddTaskClicked : HomeUiEvent

	data class DestinationSelected(val destination: NavBottomDests) : HomeUiEvent

	data class AddTask(val task: TaskEntity) : HomeUiEvent
}
