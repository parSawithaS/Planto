package com.planto.domain.recurrence

import com.planto.utils.simpleDate.helpers.PersianDateConvertor
import java.io.Serializable
import java.time.LocalDate

/**
 * Defines calendar systems (GREGORIAN and JALALI) and handles date arithmetic such as adding months
 * with clamping to month length and handling Jalali leap years.
 */
enum class CalendarSystem : Serializable {
	JALALI, GREGORIAN;

	fun addMonths(anchor: LocalDate, totalMonths: Int): LocalDate {
		if (totalMonths == 0) return anchor
		return when (this) {
			GREGORIAN -> anchor.plusMonths(totalMonths.toLong())
			JALALI -> {
				val (anchorJd, anchorJm, anchorJy) = PersianDateConvertor.gregorianToJalali(
					anchor.year, anchor.monthValue, anchor.dayOfMonth
				)
				val newJmZeroBased = (anchorJm - 1) + totalMonths
				val newJy = anchorJy + Math.floorDiv(newJmZeroBased, 12)
				val newJm = Math.floorMod(newJmZeroBased, 12) + 1
				val maxDays = getJalaliMonthLength(newJy, newJm)
				val newJd = minOf(anchorJd, maxDays)
				val (gy, gm, gd) = PersianDateConvertor.jalaliToGregorian(newJy, newJm, newJd)
				LocalDate.of(gy, gm, gd)
			}
		}
	}

	private fun getJalaliMonthLength(jy: Int, jm: Int): Int {
		return when (jm) {
			in 1..6 -> 31
			in 7..11 -> 30
			12 -> {
				val (gy, gm, gd) = PersianDateConvertor.jalaliToGregorian(jy, 12, 30)
				val (jd, jmResult, jyResult) = PersianDateConvertor.gregorianToJalali(gy, gm, gd)
				if (jd == 30 && jmResult == 12 && jyResult == jy) 30 else 29
			}
			else -> throw IllegalArgumentException("Invalid Jalali month: $jm")
		}
	}
}
