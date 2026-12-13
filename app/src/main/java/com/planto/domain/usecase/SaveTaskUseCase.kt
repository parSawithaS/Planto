package com.planto.domain.usecase

import com.planto.data.mapper.TaskMapper.toEntity
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.ui.model.task.TaskUiModel

class SaveTaskUseCase(private val taskRepo: ITaskRepository) {
	suspend operator fun invoke(task: TaskUiModel) : Int {
		val entity = task.toEntity()
		val id = if (taskRepo.exists(task.id)) {
			taskRepo.update(entity)
			entity.id!!
		}
		else
			taskRepo.add(entity).toInt()
		return id
	}
}