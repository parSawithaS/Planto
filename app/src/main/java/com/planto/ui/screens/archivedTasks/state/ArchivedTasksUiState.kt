package com.planto.ui.screens.archivedTasks.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionUiModel

data class ArchivedTasksUiState(
	val categories: List<CategoryUiModel> = emptyList(),
	val selectedCategoryId: Int = CategoryUiModel.ALL_ID,
	val searchText: String = "",
	val archivedSections: List<TaskSectionUiModel> = emptyList(),

	val taskDeleteVisibilityState: Boolean = false,
	val selectedTaskIdToDelete: Int? = null,
	val visibleTaskOptionMenu: TaskSectionUiModel? = null
)
