package com.planto.utils.simpleDate.helpers

import com.planto.utils.isNotNull
import com.planto.utils.isNull
import com.planto.utils.simpleDate.SimpleDate
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

fun SimpleDate?.isDateNone(): Boolean =
	this.isNull() || (this?.day == 0 && month == 0 && year == 0)
fun SimpleDate?.hasTime(): Boolean = this.isNotNull() && (this!!.min >= 0 && this.hour >= 0)

fun SimpleDate.isNow(includeTime: Boolean = false): Boolean =
	this.year == now.year && this.month == now.month && this.day == now.day && (!includeTime || this.hour == now.hour && this.min == now.min)

operator fun SimpleDate.minus(value: SimpleDate): SimpleDate = SimpleDate(
	this.day - value.day,
	this.month - value.month,
	this.year - value.year,
	this.min - value.min,
	this.hour - value.hour
)

operator fun SimpleDate.plus(value: SimpleDate): SimpleDate = SimpleDate(
	this.day + value.day,
	this.month + value.month,
	this.year + value.year,
	this.min + value.min,
	this.hour + value.hour
)

fun SimpleDate.isInThisWeek(): Boolean {
	val date = toGregorianLocalDate()
	val today = LocalDate.now()
	val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY))
	val weekEndExclusive = weekStart.plusDays(7)
	return !date.isBefore(weekStart) && date.isBefore(weekEndExclusive)
}

fun SimpleDate.isBefore(other: SimpleDate = now): Boolean =
	!(isDateNone() || other.isDateNone()) && toGregorianLocalDate().isBefore(other.toGregorianLocalDate())

fun SimpleDate.isAfter(other: SimpleDate = now): Boolean =
	!(isDateNone() || other.isDateNone()) && toGregorianLocalDate().isAfter(other.toGregorianLocalDate())
