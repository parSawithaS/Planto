package com.planto.ui.screens.categoryScreen.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest

sealed interface CategoryUiEvent {
	data class CategoryClicked(val categoryId: Int?) : CategoryUiEvent
	data class AddCategoryClicked(val visibility: Boolean) : CategoryUiEvent
	data class AddCategory(val category: CategoryUiModel) : CategoryUiEvent
	data class AddTaskClicked(val visibility: Boolean) : CategoryUiEvent
	data class AddTask(val task: TaskUiModel) : CategoryUiEvent
	data class NavigationRequest(val destination: NavDest? = null) : CategoryUiEvent
	data object PopBackStack : CategoryUiEvent
}
