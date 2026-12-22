package com.planto.utils.simpleDate.helpers

import com.planto.utils.simpleDate.SimpleDateRange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

fun SimpleDateRange.isCurrentWeek(): Boolean {
	val sGreg = start.toGregorianLocalDate()
	val eGreg = end.toGregorianLocalDate()
	val today = LocalDate.now()
	val todaySaturday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY))
	val todayFriday = todaySaturday.plusDays(6)
	return (sGreg == todaySaturday) && (eGreg == todayFriday)
}

fun SimpleDateRange.isCurrentMonth(): Boolean {
	val sDate = if (start.type.isJalali()) start else start.toJalali()
	val nowDate = now
	return sDate.year == nowDate.year && sDate.month == nowDate.month
}

fun SimpleDateRange.isCurrentYear(): Boolean {
	val sDate = if (start.type.isJalali()) start else start.toJalali()
	val eDate = if (end.type.isJalali()) end else end.toJalali()
	val nowDate = now
	return sDate.year == nowDate.year && eDate.year == nowDate.year
}
