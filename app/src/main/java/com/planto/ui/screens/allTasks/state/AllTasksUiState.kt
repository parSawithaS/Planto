package com.planto.ui.screens.allTasks.state

import com.planto.domain.other.FilterTasksConfig
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.ui.model.task.TaskUiModel

data class AllTasksUiState(
	val tasks: List<TaskUiModel> = emptyList(),
	val categories: List<CategoryUiModel> = emptyList(),

	val filters: FilterTasksConfig = FilterTasksConfig(selectedStatus = TaskStatusFilter.All),
	val sortOption: SortOption = SortOption.Default,

	val groupedActiveSections: List<TaskSectionUiModel> = emptyList(),
	val filteredTasks: List<TaskUiModel> = emptyList(),

	val totalTaskCount: Int = 0,
	val activeTaskCount: Int = 0,
	val completedTaskCount: Int = 0,

	val addTaskVisibilityState: Boolean = false,
	val addCategoryVisibilityState: Boolean = false,
	val searchVisibilityState: Boolean = false,
	val sortOptionVisibilityState: Boolean = false,
	val taskDeleteVisibilityState: Boolean = false,

	val selectedTaskId: Int? = null,
	val visibleTaskOptionMenu: TaskSectionUiModel? = null
)
