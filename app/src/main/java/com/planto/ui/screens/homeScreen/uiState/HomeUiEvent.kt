package com.planto.ui.screens.homeScreen.uiState

import androidx.transition.Visibility
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.model.task.TaskSectionType

/** Every user intent the home screen can emit. */
sealed interface HomeUiEvent {

	data class CategorySelected(val categoryId: Int?) : HomeUiEvent
	data class SectionToggled(val section: TaskSectionType) : HomeUiEvent

	data class AddCategoryClicked(val visibility: Boolean) : HomeUiEvent
	data class AddTaskClicked(val visibility: Boolean) : HomeUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : HomeUiEvent
	data class TaskStarToggled(val taskId: Int?) : HomeUiEvent
	data class TaskClicked(val taskId: Int?) : HomeUiEvent
	data class TaskDeleteClicked(val taskId: Int?) : HomeUiEvent

	data class SearchClicked(val visibility: Boolean) : HomeUiEvent
	data class SearchTextChanged(val text: String) : HomeUiEvent
	data class MoreClicked(val visibility: Boolean) : HomeUiEvent

	data class DestinationSelected(val destination: NavBottomDests) : HomeUiEvent

	data class AddTask(val task: TaskUiModel) : HomeUiEvent
	data object DeleteTask : HomeUiEvent
	data class AddCategory(val category: CategoryUiModel) : HomeUiEvent

	data object ScreenEventDismissed : HomeUiEvent
}
