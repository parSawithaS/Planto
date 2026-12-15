package com.planto.ui.screens.allTasks.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType.Completed
import com.planto.ui.model.task.TaskSectionType.Doing
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel

data class AllTasksUiState(
	val tasks: List<TaskUiModel> = emptyList(),
	val categories: List<CategoryUiModel> = emptyList(),
	val selectedCategoryId: Int? = CategoryUiModel.ALL_ID,
	val archivedSelectedCategoryId: Int? = CategoryUiModel.ALL_ID,
	val sections: List<TaskSectionUiModel> = listOf(
		TaskSectionUiModel(emptyList(), Doing, Doing.defaultSortOption(), true),
		TaskSectionUiModel(emptyList(), Completed, Completed.defaultSortOption(), true)
	),
	val archivedSections: List<TaskSectionUiModel> = listOf(
		TaskSectionUiModel(emptyList(), Doing, Doing.defaultSortOption(), true),
		TaskSectionUiModel(emptyList(), Completed, Completed.defaultSortOption(), true)
	),
	val totalTaskCount: Int = 0,
	val completedTaskCount: Int = 0,

	val addTaskVisibilityState: Boolean = false,
	val addCategoryVisibilityState: Boolean = false,
	val searchVisibilityState: Boolean = false,
	val archivedTasksVisibilityState: Boolean = false,
	val taskOptionVisibilityState: Boolean = false,
	val taskDeleteVisibilityState: Boolean = false,

	val searchText: String = "",
	val archivedSearchText: String = "",
	val selectedTaskId: Int? = null
)
