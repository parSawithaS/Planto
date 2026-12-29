package com.planto.domain.usecase.recurrence

import com.planto.data.mapper.RecurrenceMapper
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import java.time.LocalDate

/**
 * Stops task repetition ("does not repeat") from a given instance onward: deletes later pristine instances,
 * detaches all remaining instances from the series, and deletes the series entity.
 */
class StopSeriesUseCase(
	private val seriesRepo: ITaskSeriesRepository,
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(taskId: Int) {
		val task = taskRepo.getItem(taskId)
		val seriesId = task.seriesId ?: return
		val occurrenceDay = task.occurrenceDay ?: return

		seriesRepo.transaction {
			val series = seriesRepo.getItem(seriesId)
			val instances = seriesRepo.getInstances(seriesId)
			val occurrences = instances.map { RecurrenceMapper.toOccurrence(it, series) }

			val pristineLater =
				occurrences.filter { it.occurrenceDay >= LocalDate.ofEpochDay(occurrenceDay) && it.isPristine && it.taskId != taskId.toLong() }
			if (pristineLater.isNotEmpty()) {
				seriesRepo.deleteTasksByIds(pristineLater.map { it.taskId.toInt() })
			}

			val remaining = seriesRepo.getInstances(seriesId)
			for (inst in remaining) {
				val detached = inst.copy(seriesId = null, occurrenceDay = null)
				taskRepo.update(detached)
			}

			seriesRepo.deleteSeries(seriesId)
		}
	}
}
