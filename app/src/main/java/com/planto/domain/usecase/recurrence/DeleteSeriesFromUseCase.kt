package com.planto.domain.usecase.recurrence

import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.utils.debugLog

/**
 * Use case to delete a repeating series from a specific task instance onward ("this and future"):
 * removes later uncompleted instances, detaches remaining instances, and deletes the series.
 */
class DeleteSeriesFromUseCase(
	private val seriesRepo: ITaskSeriesRepository,
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(taskId: Int) {
		val task = taskRepo.getItem(taskId)
		val seriesId = task.seriesId ?: return
		val occurrenceDay = task.occurrenceDay ?: return

		seriesRepo.transaction {
			val instances = seriesRepo.getInstances(seriesId)
			val toDelete =
				instances.filter { it.occurrenceDay != null && it.occurrenceDay >= occurrenceDay && !it.isCompleted }
			if (toDelete.isNotEmpty()) {
				seriesRepo.deleteTasksByIds(toDelete.map { it.id!! })
			}

			val remaining = seriesRepo.getInstances(seriesId)
			toDelete.forEach {
				debugLog("deleted : $it")
			}
			debugLog("\n")
			debugLog("\n")
			remaining.forEach {
				debugLog("remaining : $it")
			}
			if (remaining.isEmpty()) {
				seriesRepo.deleteSeries(seriesId)
			} else {
				for (inst in remaining) {
					taskRepo.update(inst.copy(seriesId = null, occurrenceDay = null))
				}
				seriesRepo.deleteSeries(seriesId)
			}
		}
	}
}
