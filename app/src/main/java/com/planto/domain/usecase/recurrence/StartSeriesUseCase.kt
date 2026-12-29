package com.planto.domain.usecase.recurrence

import com.planto.data.localDB.entity.TaskSeriesEntity
import com.planto.data.mapper.RecurrenceMapper
import com.planto.data.mapper.TaskMapper.toEntity
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.helpers.now
import java.time.LocalDate

/**
 * Initiates a new task repetition series by calculating its first occurrence, inserting the [TaskSeriesEntity],
 * and creating the initial task instance attached to that series.
 */
class StartSeriesUseCase(
	private val seriesRepo: ITaskSeriesRepository,
	private val taskRepo: ITaskRepository
) {
	suspend operator fun invoke(
		initialTask: TaskUiModel,
		today: LocalDate
	): Int {
		if (initialTask.recurrence == null) return -1

		val anchor = initialTask.dueDate ?: PlantoDate.NormalDate(now)
		val anchorLocalDate = RecurrenceMapper.plantoDateToLocalDate(anchor)
		val calendar = RecurrenceMapper.calendarSystemFromPlantoDate(anchor)

		val searchFrom = maxOf(anchorLocalDate, today).minusDays(1)
		val firstOccurrence =
			initialTask.recurrence.rule.nextAfter(searchFrom, anchorLocalDate, calendar)
				?: throw IllegalArgumentException("Recurrence rule has no occurrence")

		val firstEpoch = firstOccurrence.toEpochDay()
		val firstDueDate = RecurrenceMapper.epochDayToPlantoDate(firstEpoch, anchor)

		return seriesRepo.transaction {
			val seriesEntity = TaskSeriesEntity(
				rule = initialTask.recurrence.rule,
				missedPolicy = initialTask.recurrence.missedPolicy,
				anchorDate = anchor,
				title = initialTask.title,
				description = initialTask.description,
				categoryId = initialTask.category?.id,
				isStarred = initialTask.isStarred,
				generatedUntil = firstEpoch,
				lastSyncDay = today.toEpochDay()
			)
			val seriesId = seriesRepo.add(seriesEntity).toInt()

			val taskEntity = initialTask.copy(
				dueDate = firstDueDate,
				createdDate = firstDueDate,
				seriesId = seriesId,
				occurrenceDay = firstEpoch
			).toEntity()
			if (taskRepo.exists(taskEntity.id)) {
				taskRepo.update(taskEntity)
				taskEntity.id!!
			} else taskRepo.add(taskEntity).toInt()

		}
	}
}
