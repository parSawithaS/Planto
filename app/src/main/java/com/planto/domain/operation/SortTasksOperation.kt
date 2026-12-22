package com.planto.domain.operation

import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskUiModel

interface SortTasksOperation {
	fun sortTasks(tasks: List<TaskUiModel>, option: SortOption): List<TaskUiModel>
}