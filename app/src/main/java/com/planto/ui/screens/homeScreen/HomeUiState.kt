package com.planto.ui.screens.homeScreen

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.TaskSectionUiModel
import com.planto.ui.model.TaskUiModel
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.screens.homeScreen.TaskSectionType.*

/** Complete immutable state of the home screen. */
data class HomeUiState(
	val tasks: List<TaskUiModel> = emptyList(),
	val categories: List<CategoryUiModel> = emptyList(),
	val selectedCategoryId: Int = CategoryUiModel.ALL_ID,
	val sections: List<TaskSectionUiModel> = emptyList(),
	val selectedDestination: NavBottomDests = NavBottomDests.Home,
	val addTaskVisibilityState: Boolean = false,
	val addCategoryVisibilityState: Boolean = false,
	val searchVisibilityState: Boolean = false,
	val searchText: String = "",
	val moreOptionVisibilityState: Boolean = false,
	val taskDeleteVisibilityState: Boolean = false,
	val taskIdToDelete: Int? = null,
	val navigateToRoute: String? = null
) {
	val totalTaskCount: Int
		get() = tasks.size

	val completedTaskCount: Int
		get() = tasks.count { it.isCompleted }

	val tasksForSection : (TaskSectionUiModel) -> List<TaskUiModel> = { section -> tasks.filter {
		when(section.type) {
			Doing -> !it.isCompleted
			Completed -> it.isCompleted
		}
	} }
}
