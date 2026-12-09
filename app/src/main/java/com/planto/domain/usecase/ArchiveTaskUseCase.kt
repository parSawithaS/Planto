package com.planto.domain.usecase

import com.planto.data.repository.interfaces.ITaskRepository

class ArchiveTaskUseCase(
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(taskId: Int, archived: Boolean) {
		val task = taskRepo.getItem(taskId) ?: return
		taskRepo.update(task.copy(isArchived = archived))
	}
}
