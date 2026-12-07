package com.planto.ui.screens.homeScreen.uiState

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionType.Completed
import com.planto.ui.model.task.TaskSectionType.Doing

/** Complete immutable state of the home screen. */
data class HomeUiState(
	val tasks: List<TaskUiModel> = emptyList(),
	val categories: List<CategoryUiModel> = emptyList(),
	val selectedCategoryId: Int? = CategoryUiModel.ALL_ID,
	val sections: List<TaskSectionUiModel> = listOf(
		TaskSectionUiModel(
			emptyList(), Doing, Doing.defaultSortOption(),true
		), TaskSectionUiModel(
			emptyList(), Completed, Completed.defaultSortOption(),true
		)
	),
	/** Task count values are separated fields from tasks in the state model because they must show the size of all tasks in the database not just the current visible ones. **/
	val totalTaskCount: Int = tasks.size,
	val completedTaskCount: Int = tasks.count { it.isCompleted },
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
	val tasksForSection: (TaskSectionType) -> List<TaskUiModel> = { section ->
		tasks.filter {
			when (section) {
				Doing -> !it.isCompleted
				Completed -> it.isCompleted
			}
		}
	}
}
