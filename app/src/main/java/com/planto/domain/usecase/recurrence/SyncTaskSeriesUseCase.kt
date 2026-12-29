package com.planto.domain.usecase.recurrence

import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.mapper.RecurrenceMapper
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.domain.recurrence.SeriesPlanner
import java.time.LocalDate

/**
 * Synchronizes all task series by loading their fresh instances, running [SeriesPlanner] to determine
 * necessary creations and removals, and applying the plan within a database transaction.
 */
class SyncTaskSeriesUseCase(
	private val seriesRepo: ITaskSeriesRepository,
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(today: LocalDate) {
		val seriesList = seriesRepo.getAllSeriesList()
		for (series in seriesList) {
			seriesRepo.transaction {
				val freshInstances = seriesRepo.getInstances(series.id!!)
				val occurrences = freshInstances.map { RecurrenceMapper.toOccurrence(it, series) }
				val calendar = RecurrenceMapper.calendarSystemFromPlantoDate(series.anchorDate)

				val plan = SeriesPlanner.plan(
					rule = series.rule,
					anchor = RecurrenceMapper.plantoDateToLocalDate(series.anchorDate),
					calendar = calendar,
					missedPolicy = series.missedPolicy,
					generatedUntil = LocalDate.ofEpochDay(series.generatedUntil),
					lastSyncDay = LocalDate.ofEpochDay(series.lastSyncDay),
					today = today,
					occurrences = occurrences
				)

				val hasChanges =
					plan.removeIds.isNotEmpty() || plan.createDays.isNotEmpty() || plan.generatedUntil != LocalDate.ofEpochDay(
						series.generatedUntil
					) || plan.lastSyncDay != today
				if (hasChanges) {
					if (plan.removeIds.isNotEmpty()) {
						seriesRepo.deleteTasksByIds(plan.removeIds.map { it.toInt() })
					}
					for (day in plan.createDays) {
						val dueDate = RecurrenceMapper.epochDayToPlantoDate(
							day.toEpochDay(),
							series.anchorDate
						)
						val newEntity = TaskEntity(
							title = series.title,
							description = series.description,
							categoryId = series.categoryId,
							dueDate = dueDate,
							createdDate = dueDate,
							isStarred = series.isStarred,
							isCompleted = false,
							isArchived = false,
							seriesId = series.id,
							occurrenceDay = day.toEpochDay()
						)
						taskRepo.add(newEntity)
					}
					val updatedSeries = series.copy(
						generatedUntil = plan.generatedUntil.toEpochDay(),
						lastSyncDay = plan.lastSyncDay.toEpochDay()
					)
					seriesRepo.update(updatedSeries)
				}
			}
		}
	}
}
