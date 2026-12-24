package com.planto.ui.screens.categoryScreen.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel

data class CategoryUiState(
	val categories: List<CategoryUiModel> = emptyList(),
	val tasks: List<TaskUiModel> = emptyList(),
	val addTaskVisibilityState: Boolean = false,
	val addCategoryVisibilityState: Boolean = false,
	val selectedCategoryId: Int? = CategoryUiModel.ALL_ID,
	val totalTaskCount: Int = 0,
	val completedTaskCount: Int = 0,
	val categoryTaskCounts: Map<Int?, Pair<Int, Int>> = emptyMap(),
)
