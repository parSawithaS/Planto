package com.planto.domain.usecase.recurrence

import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.mapper.RecurrenceMapper
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.domain.recurrence.Recurrence
import com.planto.utils.simpleDate.PlantoDate
import java.time.LocalDate

/**
 * Updates a repeating series and its future instances ("this and future"): cleans up pristine instances
 * matching the old template, updates the series rule/anchor/template, and syncs remaining future instances.
 */
class UpdateSeriesFromUseCase(
	private val seriesRepo: ITaskSeriesRepository,
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(
		task: TaskEntity,
		title: String,
		description: String,
		categoryId: Int?,
		isStarred: Boolean,
		dueDate: PlantoDate?,
		recurrence: Recurrence
	) {
		val seriesId = task.seriesId ?: return
		val occurrenceDay = task.occurrenceDay ?: return

		seriesRepo.transaction {
			val series = seriesRepo.getItem(seriesId)
			val instances = seriesRepo.getInstances(seriesId)

			val oldOccurrences = instances.map { RecurrenceMapper.toOccurrence(it, series) }
			val pristineLater =
				oldOccurrences.filter { it.occurrenceDay >= LocalDate.ofEpochDay(occurrenceDay) && it.isPristine && it.taskId != task.id?.toLong() }
			if (pristineLater.isNotEmpty()) {
				seriesRepo.deleteTasksByIds(pristineLater.map { it.taskId.toInt() })
			}

			val anchor = dueDate ?: series.anchorDate
			val updatedSeries = series.copy(
				rule = recurrence.rule,
				missedPolicy = recurrence.missedPolicy,
				anchorDate = anchor,
				title = title,
				description = description,
				categoryId = categoryId,
				isStarred = isStarred
			)
			seriesRepo.update(updatedSeries)

			val remainingInstances = seriesRepo.getInstances(seriesId)
			for (inst in remainingInstances) {
				if (inst.occurrenceDay != null && inst.occurrenceDay >= occurrenceDay) {
					val updatedInst = inst.copy(
						title = title,
						description = description,
						categoryId = categoryId,
						isStarred = isStarred
					)
					taskRepo.update(updatedInst)
				}
			}

			val savedTask = task.copy(
				title = title,
				description = description,
				categoryId = categoryId,
				dueDate = dueDate ?: task.dueDate,
				isStarred = isStarred,
				occurrenceDay = occurrenceDay
			)
			taskRepo.update(savedTask)

			val newDueDateEpoch =
				dueDate?.let { RecurrenceMapper.plantoDateToLocalDate(it).toEpochDay() }
					?: occurrenceDay
			val newGeneratedUntil = maxOf(occurrenceDay, newDueDateEpoch)
			if (newGeneratedUntil > series.generatedUntil) {
				seriesRepo.update(updatedSeries.copy(generatedUntil = newGeneratedUntil))
			}
		}
	}
}
