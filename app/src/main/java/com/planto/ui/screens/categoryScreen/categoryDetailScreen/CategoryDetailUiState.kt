package com.planto.ui.screens.categoryScreen.categoryDetailScreen

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskUiModel

data class CategoryDetailUiState(
	val category: CategoryUiModel? = null,
	val tasks: List<TaskUiModel> = emptyList(),
	val selectedSection: TaskSectionType = TaskSectionType.Doing,
	val isLoading: Boolean = true,
	val isNotFound: Boolean = false,
	val categoryId: Int? = null,
	val taskOptionVisibilityState: Boolean = false,
	val taskDeleteVisibilityState: Boolean = false,
	val selectedTaskId: Int? = null,
) {
	val doingTasks: List<TaskUiModel>
		get() = tasks.filter { !it.isCompleted }

	val completedTasks: List<TaskUiModel>
		get() = tasks.filter { it.isCompleted }

	val currentSectionTasks: List<TaskUiModel>
		get() = when (selectedSection) {
			TaskSectionType.Doing -> doingTasks
			TaskSectionType.Completed -> completedTasks
			else -> doingTasks
		}

	val totalTaskCount: Int
		get() = tasks.size

	val completedTaskCount: Int
		get() = completedTasks.size

	val progressRatio: Float
		get() = if (totalTaskCount > 0) {
			completedTaskCount.toFloat() / totalTaskCount
		} else {
			0f
		}
}
