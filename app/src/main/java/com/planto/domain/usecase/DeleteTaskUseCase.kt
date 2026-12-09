package com.planto.domain.usecase

import com.planto.data.repository.interfaces.ITaskRepository

class DeleteTaskUseCase(
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(taskId: Int) {
		val task = taskRepo.getItem(taskId) ?: return
		taskRepo.delete(task)
	}
}
