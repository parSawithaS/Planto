package com.planto.domain.usecase.task.entity

import com.planto.data.mapper.TaskMapper.toEntity
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.domain.usecase.recurrence.StartSeriesUseCase
import com.planto.domain.usecase.recurrence.StopSeriesUseCase
import com.planto.domain.usecase.recurrence.UpdateSeriesFromUseCase
import com.planto.domain.usecase.task.TaskEditScope
import com.planto.ui.model.task.TaskUiModel
import java.time.LocalDate


class SaveTaskUseCase(
	private val taskRepo: ITaskRepository,
	private val startSeriesUseCase: StartSeriesUseCase,
	private val updateSeriesFromUseCase: UpdateSeriesFromUseCase,
	private val stopSeriesUseCase: StopSeriesUseCase
) {
	suspend operator fun invoke(
		task: TaskUiModel,
		scope: TaskEditScope = TaskEditScope.ONLY_THIS
	): Int {
		val entity = task.toEntity()
		val recurrence = task.recurrence

		return when {
			recurrence != null && task.seriesId == null -> {
				startSeriesUseCase(
					initialTask = task,
					today = LocalDate.now()
				)
			}

			task.seriesId != null && (scope == TaskEditScope.STOP_REPEAT || (recurrence == null && scope == TaskEditScope.THIS_AND_FUTURE)) -> {
				stopSeriesUseCase(task.id!!)
				if (taskRepo.exists(task.id)) {
					taskRepo.update(entity.copy(seriesId = null, occurrenceDay = null))
				} else {
					taskRepo.add(entity.copy(seriesId = null, occurrenceDay = null))
				}
				task.id
			}

			task.seriesId != null && scope == TaskEditScope.THIS_AND_FUTURE && recurrence != null -> {
				updateSeriesFromUseCase(
					task = entity,
					title = task.title,
					description = task.description,
					categoryId = task.category?.id,
					isStarred = task.isStarred,
					dueDate = task.dueDate,
					recurrence = recurrence
				)
				task.id!!
			}

			task.recurrence == null && scope == TaskEditScope.ONLY_THIS -> {
				val id = entity.copy(seriesId = null).let {
					if (taskRepo.exists(task.id)) {
						taskRepo.update(it)
						entity.id!!
					} else {
						taskRepo.add(it).toInt()
					}
				}
				id
			}

			else -> {
				val id = if (taskRepo.exists(task.id)) {
					taskRepo.update(entity)
					entity.id!!
				} else {
					taskRepo.add(entity).toInt()
				}
				id
			}
		}
	}
}
