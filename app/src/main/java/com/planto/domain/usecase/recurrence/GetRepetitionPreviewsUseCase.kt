package com.planto.domain.usecase.recurrence

import com.planto.data.mapper.RecurrenceMapper
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.domain.recurrence.Recurrence
import com.planto.ui.model.task.TaskUiModel
import java.time.LocalDate

/**
 * Generates read-only preview occurrences for dates after generatedUntil where a series occurs,
 * allowing calendar views to display upcoming occurrences without storing them in the database.
 */
class GetRepetitionPreviewsUseCase(
	private val seriesRepo: ITaskSeriesRepository
) {
	suspend operator fun invoke(date: LocalDate, today: LocalDate): List<TaskUiModel> {
		if (!date.isAfter(today)) return emptyList()
		val seriesList = seriesRepo.getAllSeriesList()
		if (seriesList.isEmpty()) return emptyList()

		val previews = mutableListOf<TaskUiModel>()
		for (series in seriesList) {
			val anchor = RecurrenceMapper.plantoDateToLocalDate(series.anchorDate)
			val calendar = RecurrenceMapper.calendarSystemFromPlantoDate(series.anchorDate)
			val generatedUntil = LocalDate.ofEpochDay(series.generatedUntil)

			if (date > generatedUntil && series.rule.occursOn(date, anchor, calendar)) {
				val dueDate =
					RecurrenceMapper.epochDayToPlantoDate(date.toEpochDay(), series.anchorDate)
				previews.add(
					TaskUiModel(
						id = null,
						title = series.title,
						description = series.description,
						dueDate = dueDate,
						isStarred = series.isStarred,
						seriesId = series.id,
						occurrenceDay = date.toEpochDay(),
						recurrence = Recurrence(series.rule, series.missedPolicy)
					)
				)
			}
		}
		return previews
	}
}
