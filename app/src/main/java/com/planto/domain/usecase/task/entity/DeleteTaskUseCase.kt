package com.planto.domain.usecase.task.entity

import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.domain.usecase.recurrence.DeleteSeriesFromUseCase
import com.planto.domain.usecase.task.TaskDeleteScope
import com.planto.utils.isNull


class DeleteTaskUseCase(
	private val taskRepo: ITaskRepository,
	private val deleteSeriesFromUseCase: DeleteSeriesFromUseCase
) {
	suspend operator fun invoke(taskId: Int?, scope: TaskDeleteScope = TaskDeleteScope.ONLY_THIS) {
		if (taskId.isNull()) return
		val task = taskRepo.getItem(taskId!!)
		if (task.seriesId != null && scope == TaskDeleteScope.THIS_AND_FUTURE) {
			deleteSeriesFromUseCase(taskId)
		} else {
			taskRepo.delete(task)
		}
	}
}

