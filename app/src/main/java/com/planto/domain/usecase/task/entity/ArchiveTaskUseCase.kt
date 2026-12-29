package com.planto.domain.usecase.task.entity

import com.planto.data.repository.interfaces.ITaskRepository

class ArchiveTaskUseCase(
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(taskId: Int?, archived: Boolean) {
		val task = taskRepo.getItem(taskId ?: return)
		taskRepo.update(task.copy(isArchived = archived))
	}

	// Reverse the current archive state
	suspend operator fun invoke(taskId: Int?): Boolean? {
		val task = taskRepo.getItem(taskId ?: return null)
		taskRepo.update(task.copy(isArchived = !task.isArchived))
		return !task.isArchived
	}
}
