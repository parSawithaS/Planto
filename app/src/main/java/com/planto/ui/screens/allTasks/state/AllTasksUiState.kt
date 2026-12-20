package com.planto.ui.screens.allTasks.state

import com.planto.domain.config.AllTasksScreenFilterConfig
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel

data class AllTasksUiState(
	val tasks: List<TaskUiModel> = emptyList(),
	val categories: List<CategoryUiModel> = emptyList(),

	val filters: AllTasksScreenFilterConfig = AllTasksScreenFilterConfig(),

	val groupedActiveSections: List<TaskSectionUiModel> = emptyList(),
	val filteredTasks: List<TaskUiModel> = emptyList(),
	val archivedSections: List<TaskSectionUiModel> = listOf(
		TaskSectionUiModel(emptyList(), TaskSectionType.Doing),
		TaskSectionUiModel(emptyList(), TaskSectionType.Completed)
	),

	val totalTaskCount: Int = 0,
	val activeTaskCount: Int = 0,
	val completedTaskCount: Int = 0,

	val addTaskVisibilityState: Boolean = false,
	val addCategoryVisibilityState: Boolean = false,
	val searchVisibilityState: Boolean = false,
	val archivedTasksVisibilityState: Boolean = false,
	val sortOptionVisibilityState: Boolean = false,
	val taskOptionVisibilityState: Boolean = false,
	val taskDeleteVisibilityState: Boolean = false,

	val archivedSearchText: String = "",
	val selectedTaskId: Int? = null
)
