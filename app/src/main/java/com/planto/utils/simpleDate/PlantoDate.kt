package com.planto.utils.simpleDate

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.planto.R
import com.planto.utils.simpleDate.helpers.hasTime
import com.planto.utils.simpleDate.helpers.isDateNone
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.setTime
import com.planto.utils.simpleDate.helpers.stripTimeDetails
import com.planto.utils.simpleDate.helpers.toDisplayString
import com.planto.utils.simpleDate.helpers.toGregorianLocalDate
import com.planto.utils.simpleDate.model.DateDisplayFormat
import java.io.Serializable
import java.time.LocalDate

sealed class PlantoDate : Serializable, Comparable<Any> {
	data class NormalDate(val date: SimpleDate) : PlantoDate()
	data class DateRange(val range: SimpleDateRange) : PlantoDate()

	val startDate: SimpleDate
		get() = when (this) {
			is NormalDate -> date
			is DateRange -> range.start
		}

	val endDate: SimpleDate
		get() = when (this) {
			is NormalDate -> date
			is DateRange -> range.end
		}

	fun toStartGregorianLocalDate(): LocalDate = startDate.toGregorianLocalDate()
	fun toEndGregorianLocalDate(): LocalDate = endDate.toGregorianLocalDate()

	override fun compareTo(other: Any): Int {
		if (other !is PlantoDate) return 0
		return this.toStartGregorianLocalDate().compareTo(other.toStartGregorianLocalDate())
	}
}

fun PlantoDate?.isDateNone(): Boolean = when (this) {
	null -> true
	is PlantoDate.NormalDate -> date.isDateNone()
	is PlantoDate.DateRange -> range.isDateNone()
}

fun PlantoDate.stripTimeDetails(): PlantoDate = when (this) {
	is PlantoDate.NormalDate -> PlantoDate.NormalDate(date.stripTimeDetails())
	is PlantoDate.DateRange -> PlantoDate.DateRange(
		SimpleDateRange(range.start.stripTimeDetails(), range.end.stripTimeDetails())
	)
}

fun PlantoDate?.hasTime(): Boolean = when (this) {
	null -> false
	is PlantoDate.NormalDate -> date.hasTime()
	is PlantoDate.DateRange -> range.start.hasTime() || range.end.hasTime()
}

fun PlantoDate.setTime(min: Int, hour: Int): PlantoDate = when (this) {
	is PlantoDate.NormalDate -> PlantoDate.NormalDate(date.setTime(min = min, hour = hour))
	is PlantoDate.DateRange -> PlantoDate.DateRange(
		SimpleDateRange(
			range.start.setTime(min = min, hour = hour),
			range.end.setTime(min = min, hour = hour)
		)
	)
}

fun PlantoDate.setTime(time: SimpleDate): PlantoDate = setTime(time.min, time.hour)
fun PlantoDate.setTime(time: PlantoDate): PlantoDate =
	setTime(time.startDate.min, time.startDate.hour)

fun PlantoDate.isBefore(other: SimpleDate = now): Boolean =
	!isDateNone() && toEndGregorianLocalDate().isBefore(other.toGregorianLocalDate())

fun PlantoDate.isBefore(other: PlantoDate): Boolean =
	!isDateNone() && !other.isDateNone() && toEndGregorianLocalDate().isBefore(other.toStartGregorianLocalDate())

fun PlantoDate.isAfter(other: SimpleDate = now): Boolean =
	!isDateNone() && toStartGregorianLocalDate().isAfter(other.toGregorianLocalDate())

fun PlantoDate.isAfter(other: PlantoDate): Boolean =
	!isDateNone() && !other.isDateNone() && toStartGregorianLocalDate().isAfter(other.toEndGregorianLocalDate())

fun PlantoDate.containsDate(singleDate: SimpleDate): Boolean {
	return !(isDateNone() || singleDate.isDateNone()) && when (this) {
		is PlantoDate.NormalDate -> date.stripTimeDetails() == singleDate.stripTimeDetails()
		is PlantoDate.DateRange -> range.contains(singleDate)
	}
}

fun PlantoDate.matchesDate(other: PlantoDate): Boolean {
	return !(isDateNone() || other.isDateNone()) && when (other) {
		is PlantoDate.NormalDate -> containsDate(other.date)
		is PlantoDate.DateRange -> when (this) {
			is PlantoDate.NormalDate -> other.range.contains(this.date)
			is PlantoDate.DateRange -> {
				val s1 = toStartGregorianLocalDate()
				val e1 = toEndGregorianLocalDate()
				val s2 = other.toStartGregorianLocalDate()
				val e2 = other.toEndGregorianLocalDate()
				!s1.isAfter(e2) && !s2.isAfter(e1)
			}
		}
	}
}

@Composable
fun PlantoDate?.toDisplayString(
	format: DateDisplayFormat = DateDisplayFormat.SMART_RELATIVE,
	includeTime: Boolean = hasTime(),
	lowerRelatives: Boolean = false
): String = when (this) {
	null -> stringResource(R.string.no_date)
	is PlantoDate.NormalDate -> date.toDisplayString(format, includeTime, lowerRelatives)
	is PlantoDate.DateRange -> range.toDisplayString(format)
}
