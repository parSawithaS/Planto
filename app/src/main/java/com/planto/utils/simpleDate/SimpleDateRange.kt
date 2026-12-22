package com.planto.utils.simpleDate

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.planto.R
import com.planto.utils.simpleDate.helpers.PersianDateConvertor
import com.planto.utils.simpleDate.helpers.getMonthName
import com.planto.utils.simpleDate.helpers.isDateNone
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.toDisplayString
import com.planto.utils.simpleDate.helpers.toGregorianLocalDate
import com.planto.utils.simpleDate.helpers.toJalali
import com.planto.utils.simpleDate.model.DateDisplayFormat
import com.planto.utils.simpleDate.model.SimpleDateType
import java.io.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class SimpleDateRange(
	val start: SimpleDate,
	val end: SimpleDate
) : Serializable {
	/**
	 * Returns true if both start and end dates are undefined or 0.
	 */
	fun isDateNone(): Boolean = start.isDateNone() && end.isDateNone()

	/**
	 * Returns true if [date] falls within this date range (inclusive).
	 */
	fun contains(date: SimpleDate): Boolean {
		if (date.isDateNone()) return false
		val target = date.toGregorianLocalDate()
		val s = start.toGregorianLocalDate()
		val e = end.toGregorianLocalDate()
		val minDate = if (s.isBefore(e)) s else e
		val maxDate = if (s.isBefore(e)) e else s
		return !target.isBefore(minDate) && !target.isAfter(maxDate)
	}

	@Composable
	fun toDisplayString(
		format: DateDisplayFormat = DateDisplayFormat.SMART_RELATIVE
	): String {
		if (isDateNone()) return stringResource(R.string.without_date)
		if (start.isDateNone()) return end.toDisplayString(format = format, includeTime = false)
		if (end.isDateNone()) return start.toDisplayString(format = format, includeTime = false)

		val startGregorian = start.toGregorianLocalDate()
		val endGregorian = end.toGregorianLocalDate()

		// Ensure chronological ordering
		val s: SimpleDate
		val e: SimpleDate
		val sGreg: LocalDate
		val eGreg: LocalDate
		if (startGregorian.isAfter(endGregorian)) {
			s = end
			e = start
			sGreg = endGregorian
			eGreg = startGregorian
		} else {
			s = start
			e = end
			sGreg = startGregorian
			eGreg = endGregorian
		}

		// Normalize dates to Jalali for field comparison (day, month, year)
		val sDate = if (s.type.isJalali()) s else s.toJalali()
		val eDate = if (e.type.isJalali()) e else e.toJalali()
		val nowDate = now

		val today = LocalDate.now()

		// 1. Same day
		if (sGreg == eGreg) {
			return sDate.toDisplayString(format = format, includeTime = false)
		}

		// 2. Consecutive days (1 day apart)
		if (eGreg == sGreg.plusDays(1)) {
			val yesterday = today.minusDays(1)
			val tomorrow = today.plusDays(1)
			when {
				sGreg == yesterday && eGreg == today -> return stringResource(R.string.yesterday_and_today)
				sGreg == today && eGreg == tomorrow -> return stringResource(R.string.today_and_tomorrow)
			}
		}

		// 3. Exact full week (Saturday to Friday)
		if (sGreg.dayOfWeek == DayOfWeek.SATURDAY && eGreg == sGreg.plusDays(6)) {
			val todaySaturday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY))
			when (sGreg) {
				todaySaturday -> return stringResource(R.string.this_week)
				todaySaturday.minusDays(7) -> return stringResource(R.string.last_week)
				todaySaturday.plusDays(7) -> return stringResource(R.string.next_week)
			}
		}

		// 4. Exact full month
		val isFullMonth =
			sDate.day == 1 && sDate.month == eDate.month && sDate.year == eDate.year && run {
				val nextMonthStart = if (sDate.month == 12) {
					SimpleDate(1, 1, sDate.year + 1, type = SimpleDateType.Jalali)
				} else {
					SimpleDate(1, sDate.month + 1, sDate.year, type = SimpleDateType.Jalali)
				}
				eGreg == nextMonthStart.toGregorianLocalDate().minusDays(1)
			}

		if (isFullMonth) {
			val isCurrentMonth = sDate.year == nowDate.year && sDate.month == nowDate.month
			val isLastMonth = if (nowDate.month == 1) {
				sDate.year == nowDate.year - 1 && sDate.month == 12
			} else {
				sDate.year == nowDate.year && sDate.month == nowDate.month - 1
			}
			val isNextMonth = if (nowDate.month == 12) {
				sDate.year == nowDate.year + 1 && sDate.month == 1
			} else {
				sDate.year == nowDate.year && sDate.month == nowDate.month + 1
			}

			return when {
				isCurrentMonth -> stringResource(R.string.this_month)
				isLastMonth -> stringResource(R.string.last_month)
				isNextMonth -> stringResource(R.string.next_month)
				sDate.year == nowDate.year -> sDate.getMonthName()
				else -> "${sDate.getMonthName()} ${sDate.year}"
			}
		}

		// 5. Exact full year
		val isFullYear =
			sDate.day == 1 && sDate.month == 1 && eDate.month == 12 && sDate.year == eDate.year && run {
				val nextYearStart = SimpleDate(1, 1, sDate.year + 1, type = SimpleDateType.Jalali)
				eGreg == nextYearStart.toGregorianLocalDate().minusDays(1)
			}

		if (isFullYear) {
			return when (sDate.year) {
				nowDate.year -> stringResource(R.string.this_year)
				nowDate.year - 1 -> stringResource(R.string.last_year)
				nowDate.year + 1 -> stringResource(R.string.next_year)
				else -> "${sDate.year}"
			}
		}

		// 6. General date range
		return when {
			sDate.month == eDate.month && sDate.year == eDate.year -> {
				if (sDate.year == nowDate.year) {
					stringResource(
						R.string.range_same_month,
						sDate.day,
						eDate.day,
						sDate.getMonthName()
					)
				} else {
					stringResource(
						R.string.range_same_month_year,
						sDate.day,
						eDate.day,
						sDate.getMonthName(),
						sDate.year
					)
				}
			}

			sDate.year == eDate.year -> {
				if (sDate.year == nowDate.year) {
					stringResource(
						R.string.range_different_month,
						sDate.day,
						sDate.getMonthName(),
						eDate.day,
						eDate.getMonthName()
					)
				} else {
					stringResource(
						R.string.range_different_month_year,
						sDate.day,
						sDate.getMonthName(),
						eDate.day,
						eDate.getMonthName(),
						sDate.year
					)
				}
			}

			else -> {
				stringResource(
					R.string.range_different_year,
					sDate.day,
					sDate.getMonthName(),
					sDate.year,
					eDate.day,
					eDate.getMonthName(),
					eDate.year
				)
			}
		}
	}

	companion object {
		private fun LocalDate.toJalaliSimpleDate(): SimpleDate {
			val j = PersianDateConvertor.gregorianToJalali(year, monthValue, dayOfMonth)
			return SimpleDate(day = j[0], month = j[1], year = j[2], min = -1, hour = -1, type = SimpleDateType.Jalali)
		}

		private val currentJalali: SimpleDate
			get() = if (now.type.isJalali()) now else now.toJalali()

		val thisWeek: SimpleDateRange
			get() {
				val today = LocalDate.now()
				val sat = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY))
				val fri = sat.plusDays(6)
				return SimpleDateRange(sat.toJalaliSimpleDate(), fri.toJalaliSimpleDate())
			}

		val lastWeek: SimpleDateRange
			get() {
				val today = LocalDate.now()
				val sat = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY)).minusDays(7)
				val fri = sat.plusDays(6)
				return SimpleDateRange(sat.toJalaliSimpleDate(), fri.toJalaliSimpleDate())
			}

		val nextWeek: SimpleDateRange
			get() {
				val today = LocalDate.now()
				val sat = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY)).plusDays(7)
				val fri = sat.plusDays(6)
				return SimpleDateRange(sat.toJalaliSimpleDate(), fri.toJalaliSimpleDate())
			}

		val thisMonth: SimpleDateRange
			get() {
				val cur = currentJalali
				val start = SimpleDate(1, cur.month, cur.year, type = SimpleDateType.Jalali)
				val nextMonthStart = if (cur.month == 12) {
					SimpleDate(1, 1, cur.year + 1, type = SimpleDateType.Jalali)
				} else {
					SimpleDate(1, cur.month + 1, cur.year, type = SimpleDateType.Jalali)
				}
				val end = nextMonthStart.toGregorianLocalDate().minusDays(1).toJalaliSimpleDate()
				return SimpleDateRange(start, end)
			}

		val lastMonth: SimpleDateRange
			get() {
				val cur = currentJalali
				val (lMonth, lYear) = if (cur.month == 12) 12 to (cur.year - 1) else (cur.month - 1) to cur.year
				val start = SimpleDate(1, lMonth, lYear, type = SimpleDateType.Jalali)
				val curMonthStart = SimpleDate(1, cur.month, cur.year, type = SimpleDateType.Jalali)
				val end = curMonthStart.toGregorianLocalDate().minusDays(1).toJalaliSimpleDate()
				return SimpleDateRange(start, end)
			}

		val nextMonth: SimpleDateRange
			get() {
				val cur = currentJalali
				val (nMonth, nYear) = if (cur.month == 12) 1 to (cur.year + 1) else (cur.month + 1) to cur.year
				val start = SimpleDate(1, nMonth, nYear, type = SimpleDateType.Jalali)
				val afterNextMonthStart = if (nMonth == 12) {
					SimpleDate(1, 1, nYear + 1, type = SimpleDateType.Jalali)
				} else {
					SimpleDate(1, nMonth + 1, nYear, type = SimpleDateType.Jalali)
				}
				val end = afterNextMonthStart.toGregorianLocalDate().minusDays(1).toJalaliSimpleDate()
				return SimpleDateRange(start, end)
			}

		val thisYear: SimpleDateRange
			get() {
				val cur = currentJalali
				val start = SimpleDate(1, 1, cur.year, type = SimpleDateType.Jalali)
				val nextYearStart = SimpleDate(1, 1, cur.year + 1, type = SimpleDateType.Jalali)
				val end = nextYearStart.toGregorianLocalDate().minusDays(1).toJalaliSimpleDate()
				return SimpleDateRange(start, end)
			}

		val lastYear: SimpleDateRange
			get() {
				val cur = currentJalali
				val lYear = cur.year - 1
				val start = SimpleDate(1, 1, lYear, type = SimpleDateType.Jalali)
				val thisYearStart = SimpleDate(1, 1, cur.year, type = SimpleDateType.Jalali)
				val end = thisYearStart.toGregorianLocalDate().minusDays(1).toJalaliSimpleDate()
				return SimpleDateRange(start, end)
			}

		val nextYear: SimpleDateRange
			get() {
				val cur = currentJalali
				val nYear = cur.year + 1
				val start = SimpleDate(1, 1, nYear, type = SimpleDateType.Jalali)
				val afterNextYearStart = SimpleDate(1, 1, nYear + 1, type = SimpleDateType.Jalali)
				val end = afterNextYearStart.toGregorianLocalDate().minusDays(1).toJalaliSimpleDate()
				return SimpleDateRange(start, end)
			}
	}
}
