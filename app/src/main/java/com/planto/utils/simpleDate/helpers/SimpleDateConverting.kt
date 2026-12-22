package com.planto.utils.simpleDate.helpers

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.planto.R
import com.planto.utils.DAY_TO_MILLISECONDS
import com.planto.utils.HOUR_TO_MILLISECONDS
import com.planto.utils.LocalLocale
import com.planto.utils.MINUTE_TO_MILLISECONDS
import com.planto.utils.MONTH_TO_MILLISECONDS
import com.planto.utils.YEAR_TO_MILLISECONDS
import com.planto.utils.simpleDate.SimpleDate
import com.planto.utils.simpleDate.model.DateDisplayFormat
import com.planto.utils.simpleDate.model.DateDisplayFormat.ABSOLUTE
import com.planto.utils.simpleDate.model.DateDisplayFormat.COMPACT
import com.planto.utils.simpleDate.model.DateDisplayFormat.NORMAL
import com.planto.utils.simpleDate.model.DateDisplayFormat.NORMAL_RELATIVE
import com.planto.utils.simpleDate.model.DateDisplayFormat.RELATIVE_AGO_FUTURE
import com.planto.utils.simpleDate.model.DateDisplayFormat.SMART_RELATIVE
import com.planto.utils.simpleDate.model.Days.Companion.toDays
import com.planto.utils.simpleDate.model.SimpleDateType
import io.github.alirezajavan.shamsipicker.model.ShamsiDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

fun SimpleDate.toMillisecond(): Long {
	var time = 0L
	time += (this.day * DAY_TO_MILLISECONDS)
	time += (this.month * MONTH_TO_MILLISECONDS)
	time += (this.year * YEAR_TO_MILLISECONDS)
	time += (this.hour * HOUR_TO_MILLISECONDS)
	time += (this.min * MINUTE_TO_MILLISECONDS)
	return time
}

fun fromMillisecond(millisecond: Long, type: SimpleDateType): SimpleDate = SimpleDate(
	year = (millisecond / YEAR_TO_MILLISECONDS).toInt(),
	month = (millisecond / MONTH_TO_MILLISECONDS).toInt(),
	day = (millisecond / DAY_TO_MILLISECONDS).toInt(),
	hour = (millisecond / HOUR_TO_MILLISECONDS).toInt(),
	min = (millisecond / MINUTE_TO_MILLISECONDS).toInt(),
	type = type
)

fun SimpleDate.stripTimeDetails(): SimpleDate = this.copy(min = -1, hour = -1)

@Composable
fun SimpleDate.toDisplayString(
	format: DateDisplayFormat = SMART_RELATIVE,
	includeTime: Boolean = true,
	lowerRelatives: Boolean = false
): String {
	if (isDateNone()) return stringResource(R.string.no_date)
	val isRtl = LocalLocale.current.language == "fa"

	val date = toGregorianLocalDate()
	val today = LocalDate.now()
	val timeStr = if (includeTime && hasTime()) " • ${getTime()}" else ""
	val dayMonth =
		if (isRtl) "${this.day} ${this.getMonthName()}" else "${this.getMonthName()} ${this.day}"

	return when (format) {
		SMART_RELATIVE -> {
			when {
				date == today -> "${stringResource(R.string.today)}$timeStr"
				date == today.minusDays(1) -> "${stringResource(R.string.yesterday)}$timeStr"
				date == today.plusDays(1) -> "${stringResource(R.string.tomorrow)}$timeStr"
				isInThisWeek() -> "${(date.dayOfWeek.value + 1).toDays().toDayName()}$timeStr"
				else -> "$dayMonth${if (this.year != now.year) " ${this.year}" else ""}$timeStr"
			}
		}

		COMPACT -> {
			"${if (abs(year - now.year) > 0) "$year " else ""}$dayMonth${if (includeTime && hasTime()) " • ${getTime()}" else ""}"
		}

		NORMAL, NORMAL_RELATIVE -> {
			val dayName = if (format == NORMAL_RELATIVE) when (date) {
				today -> "${stringResource(R.string.today)}$timeStr"
				today.minusDays(1) -> "${stringResource(R.string.yesterday)}$timeStr"
				today.plusDays(1) -> "${stringResource(R.string.tomorrow)}$timeStr"
				else -> day.toDays().toDayName()
			} else day.toDays().toDayName()

			"$dayName, ${if (abs(year - now.year) > 0) "$year " else ""}$dayMonth${if (includeTime && hasTime()) " • ${getTime()}" else ""}"
		}

		ABSOLUTE -> {
			val yr = if (this.year > 0) "${this.year}/" else ""
			val mo = if (this.month > 0) "${this.month.toString().padStart(2, '0')}/" else ""
			val dy = if (this.day > 0) this.day.toString().padStart(2, '0') else ""
			"$yr$mo$dy${if (includeTime && hasTime()) "  ${getTime()}" else ""}".trim()
		}

		RELATIVE_AGO_FUTURE -> {
			val daysDistance = abs(ChronoUnit.DAYS.between(date, today))
			val earlierDate = minOf(date, today)
			val laterDate = maxOf(date, today)
			val separator = "  "
			val suffix = if (date.isAfter(today)) {
				stringResource(R.string.later)
			} else {
				stringResource(R.string.ago)
			}
			val time = if (includeTime && hasTime()) getTime() else ""

			when {
				date == today -> "${stringResource(R.string.today)}$separator$time"
				date == today.minusDays(1) -> "${stringResource(R.string.yesterday)}$separator$time"
				date == today.plusDays(1) -> "${stringResource(R.string.tomorrow)}$separator$time"
				isInThisWeek() -> " $dayMonth$separator${
					(date.dayOfWeek.value + 1).toDays().toDayName()
				}"

				daysDistance < 30 -> {
					val weeksDistance = (daysDistance / 7).toInt().coerceAtLeast(1)
					val weekText = if (weeksDistance == 1) {
						stringResource(R.string.week)
					} else {
						stringResource(R.string.weeks)
					}
					" $dayMonth$separator$weeksDistance $weekText $suffix"
				}

				ChronoUnit.MONTHS.between(earlierDate, laterDate) < 12 -> {
					val monthsDistance =
						ChronoUnit.MONTHS.between(earlierDate, laterDate).toInt().coerceAtLeast(1)
					val monthText = if (monthsDistance == 1) {
						stringResource(R.string.month)
					} else {
						stringResource(R.string.months)
					}
					" $dayMonth$separator$monthsDistance $monthText $suffix"
				}

				else -> {
					val yearsDistance =
						ChronoUnit.YEARS.between(earlierDate, laterDate).toInt().coerceAtLeast(1)
					" $dayMonth ${this.year}$separator$yearsDistance ${stringResource(R.string.year)} $suffix"
				}
			}.removeSurrounding(separator)
		}

	}.let { if (lowerRelatives && isInThisWeek() && (format != COMPACT && format != ABSOLUTE)) it.lowercase() else it }
}


fun SimpleDate.toJalali(): SimpleDate {
	val date = PersianDateConvertor.gregorianToJalali(this.year, this.month, this.day)
	return SimpleDate(date[0], date[1], date[2], this.min, this.hour, SimpleDateType.Jalali)
}

fun SimpleDate.toGeorgian(): SimpleDate {
	val date = PersianDateConvertor.jalaliToGregorian(this.year, this.month, this.day)
	return SimpleDate(
		year = date[0],
		month = date[1],
		day = date[2],
		min = this.min,
		hour = this.hour,
		type = SimpleDateType.Georgian
	)
}

fun SimpleDate.toGregorianLocalDate(): LocalDate {
	val gregorianDate = if (type.isJalali()) {
		PersianDateConvertor.jalaliToGregorian(year, month, day)
	} else {
		intArrayOf(year, month, day)
	}
	return LocalDate.of(gregorianDate[0], gregorianDate[1], gregorianDate[2])
}


fun ShamsiDate.toSimpleDate(): SimpleDate =
	SimpleDate(this.day, this.month, this.year, this.minute, this.hour)

fun SimpleDate.toShamsiDate(): ShamsiDate =
	ShamsiDate(this.year, this.month, this.day, this.hour, this.min)