package com.planto.domain.usecase

import com.planto.domain.config.FilterTasksConfig
import com.planto.domain.operation.EnumerateTasksOperation
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.ui.model.task.TaskUiModel

data class TaskCounts(
	val total: Int,
	val active: Int,
	val completed: Int
)

class GetTaskCountsUseCase(
	private val enumerateTasks: EnumerateTasksOperation
) {
	operator fun invoke(
		tasks: List<TaskUiModel>,
		baseConfig: FilterTasksConfig
	): TaskCounts {
		val activeCount = enumerateTasks.countTasks(
			tasks, baseConfig.copy(
				selectedStatus = TaskStatusFilter.Doing,
				selectedCategoryId = CategoryUiModel.ALL_ID,
				dateFilter = TaskDateFilter.AllDates
			)
		)
		val completedCount = enumerateTasks.countTasks(
			tasks, baseConfig.copy(
				selectedStatus = TaskStatusFilter.Completed,
				selectedCategoryId = CategoryUiModel.ALL_ID,
				dateFilter = TaskDateFilter.AllDates
			)
		)
		return TaskCounts(
			total = tasks.size,
			active = activeCount,
			completed = completedCount
		)
	}
}
