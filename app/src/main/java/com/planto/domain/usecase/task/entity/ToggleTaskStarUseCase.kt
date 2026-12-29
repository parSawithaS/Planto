package com.planto.domain.usecase.task.entity

import com.planto.data.repository.interfaces.ITaskRepository

class ToggleTaskStarUseCase(
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(taskId: Int) {
		val task = taskRepo.getItem(taskId) ?: return
		taskRepo.update(task.copy(isStarred = !task.isStarred))
	}
}
