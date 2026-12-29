package com.planto.domain.recurrence

import java.io.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

sealed interface RepetitionRule : Serializable {
	/** First occurrence strictly after [after] and not before [anchor]. Null if the series has ended. */
	fun nextAfter(after: LocalDate, anchor: LocalDate, calendar: CalendarSystem): LocalDate?

	fun occursOn(date: LocalDate, anchor: LocalDate, calendar: CalendarSystem): Boolean =
		nextAfter(date.minusDays(1), anchor, calendar) == date
}

data class Daily(val interval: Int = 1) : RepetitionRule {
	init {
		require(interval >= 1) { "Interval must be >= 1" }
	}

	override fun nextAfter(after: LocalDate, anchor: LocalDate, calendar: CalendarSystem): LocalDate? {
		if (after < anchor) return anchor
		val diffDays = ChronoUnit.DAYS.between(anchor, after)
		val k = (diffDays / interval) + 1
		return anchor.plusDays(k * interval)
	}
}

data class Weekly(val interval: Int = 1, val days: Set<DayOfWeek>) : RepetitionRule {
	init {
		require(interval >= 1) { "Interval must be >= 1" }
		require(days.isNotEmpty()) { "Days cannot be empty" }
	}

	override fun nextAfter(after: LocalDate, anchor: LocalDate, calendar: CalendarSystem): LocalDate? {
		val anchorWeekStart = startOfWeek(anchor)
		val minDate = if (after < anchor) anchor else after.plusDays(1)
		val minWeekStart = startOfWeek(minDate)
		val weeksBetween = ChronoUnit.WEEKS.between(anchorWeekStart, minWeekStart)

		var w = if (weeksBetween < 0) 0L else weeksBetween / interval
		while (true) {
			val currentWeekStart = anchorWeekStart.plusWeeks(w * interval)
			var bestCandidateInWeek: LocalDate? = null
			for (dayOfWeek in days) {
				val cand = currentWeekStart.plusDays(dayOffsetFromSaturday(dayOfWeek).toLong())
				if (cand >= anchor && cand > after) {
					if (bestCandidateInWeek == null || cand < bestCandidateInWeek) {
						bestCandidateInWeek = cand
					}
				}
			}
			if (bestCandidateInWeek != null) {
				return bestCandidateInWeek
			}
			w++
		}
	}

	private fun startOfWeek(date: LocalDate): LocalDate {
		val offset = dayOffsetFromSaturday(date.dayOfWeek)
		return date.minusDays(offset.toLong())
	}

	private fun dayOffsetFromSaturday(dayOfWeek: DayOfWeek): Int {
		return (dayOfWeek.value + 1) % 7
	}
}

data class Monthly(val interval: Int = 1) : RepetitionRule {
	init {
		require(interval >= 1) { "Interval must be >= 1" }
	}

	override fun nextAfter(after: LocalDate, anchor: LocalDate, calendar: CalendarSystem): LocalDate? {
		if (after < anchor) return anchor
		var k = 0
		while (true) {
			val cand = calendar.addMonths(anchor, k * interval)
			if (cand > after) return cand
			k++
		}
	}
}

data class Yearly(val interval: Int = 1) : RepetitionRule {
	init {
		require(interval >= 1) { "Interval must be >= 1" }
	}

	override fun nextAfter(after: LocalDate, anchor: LocalDate, calendar: CalendarSystem): LocalDate? {
		if (after < anchor) return anchor
		var k = 0
		while (true) {
			val cand = calendar.addMonths(anchor, k * interval * 12)
			if (cand > after) return cand
			k++
		}
	}
}

data class SelectedDates(val dates: Set<LocalDate>) : RepetitionRule {
	override fun nextAfter(after: LocalDate, anchor: LocalDate, calendar: CalendarSystem): LocalDate? {
		val minDate = if (after < anchor) anchor else after.plusDays(1)
		return dates.filter { it >= minDate }.minOrNull()
	}
}
