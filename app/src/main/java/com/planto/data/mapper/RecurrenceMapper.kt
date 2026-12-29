package com.planto.data.mapper

import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.localDB.entity.TaskSeriesEntity
import com.planto.domain.recurrence.CalendarSystem
import com.planto.domain.recurrence.Occurrence
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.SimpleDate
import com.planto.utils.simpleDate.helpers.PersianDateConvertor
import com.planto.utils.simpleDate.model.SimpleDateType
import java.time.LocalDate

/**
 * Utility object for mapping between PlantoDate, LocalDate, CalendarSystem, and task Occurrence models
 * used across recurrence planning, use cases, and data entities.
 */
object RecurrenceMapper {

	fun plantoDateToLocalDate(plantoDate: PlantoDate): LocalDate {
		val sd = when (plantoDate) {
			is PlantoDate.NormalDate -> plantoDate.date
			is PlantoDate.DateRange -> plantoDate.range.start
		}
		return if (sd.type.isJalali()) {
			val g = PersianDateConvertor.jalaliToGregorian(sd.year, sd.month, sd.day)
			LocalDate.of(g[0], g[1], g[2])
		} else {
			LocalDate.of(sd.year, sd.month, sd.day)
		}
	}

	fun epochDayToPlantoDate(epochDay: Long, anchorDate: PlantoDate): PlantoDate {
		val localDate = LocalDate.ofEpochDay(epochDay)
		val anchorSd = when (anchorDate) {
			is PlantoDate.NormalDate -> anchorDate.date
			is PlantoDate.DateRange -> anchorDate.range.start
		}
		val hour = anchorSd.hour
		val min = anchorSd.min

		val simpleDate = if (anchorSd.type.isJalali()) {
			val j = PersianDateConvertor.gregorianToJalali(localDate.year, localDate.monthValue, localDate.dayOfMonth)
			SimpleDate(day = j[0], month = j[1], year = j[2], min = min, hour = hour, type = SimpleDateType.Jalali)
		} else {
			SimpleDate(day = localDate.dayOfMonth, month = localDate.monthValue, year = localDate.year, min = min, hour = hour, type = SimpleDateType.Georgian)
		}
		return PlantoDate.NormalDate(simpleDate)
	}

	fun calendarSystemFromPlantoDate(plantoDate: PlantoDate): CalendarSystem {
		val sd = when (plantoDate) {
			is PlantoDate.NormalDate -> plantoDate.date
			is PlantoDate.DateRange -> plantoDate.range.start
		}
		return if (sd.type.isJalali()) CalendarSystem.JALALI else CalendarSystem.GREGORIAN
	}

	fun toOccurrence(entity: TaskEntity, series: TaskSeriesEntity): Occurrence {
		val taskId = entity.id!!.toLong()
		val occurrenceDay = LocalDate.ofEpochDay(entity.occurrenceDay!!)
		val dueDay = entity.dueDate?.let { plantoDateToLocalDate(it) } ?: occurrenceDay
		val expectedDueDate = epochDayToPlantoDate(entity.occurrenceDay, series.anchorDate)

		val isPristine = !entity.isCompleted &&
				!entity.isArchived &&
				entity.title == series.title &&
				entity.description == series.description &&
				entity.categoryId == series.categoryId &&
				entity.isStarred == series.isStarred &&
				entity.dueDate == expectedDueDate

		return Occurrence(
			taskId = taskId,
			occurrenceDay = occurrenceDay,
			dueDay = dueDay,
			isCompleted = entity.isCompleted,
			isArchived = entity.isArchived,
			isPristine = isPristine
		)
	}
}
