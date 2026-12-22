package com.planto.domain.operation.impl

import com.planto.domain.config.FilterTasksConfig
import com.planto.domain.operation.EnumerateTasksOperation
import com.planto.domain.operation.FilterTasksOperation
import com.planto.ui.model.task.TaskUiModel

class EnumerateTasksOperationImpl(
	private val filterOp: FilterTasksOperation
) : EnumerateTasksOperation {
	override fun countTasks(tasks: List<TaskUiModel>, config: FilterTasksConfig): Int =
		tasks.count { task -> filterOp.matches(task, config) }
}
