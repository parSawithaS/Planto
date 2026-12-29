package com.planto.domain.usecase.task.entity

import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.stripTimeDetails

class ToggleTaskCompletionUseCase(
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(taskId: Int) {
		val task = taskRepo.getItem(taskId)
		val newCompletionState = !task.isCompleted
		val newCompletionDate =
			if (newCompletionState) PlantoDate.NormalDate(now.stripTimeDetails()) else null
		taskRepo.update(
			task.copy(
				isCompleted = newCompletionState,
				completedDate = newCompletionDate
			)
		)
	}
}
