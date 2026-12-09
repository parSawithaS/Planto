package com.planto.domain.usecase

import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.utils.date.SimpleDate

class ToggleTaskCompletionUseCase(
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(taskId: Int) {
		val task = taskRepo.getItem(taskId) ?: return
		val newCompletionState = !task.isCompleted
		val newCompletionDate = if (newCompletionState) SimpleDate.now.stripTimeDetails() else null
		taskRepo.update(task.copy(isCompleted = newCompletionState, completedDate = newCompletionDate))
	}
}
