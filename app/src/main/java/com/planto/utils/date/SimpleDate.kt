package com.planto.utils.date

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.planto.R
import com.planto.utils.DAY_TO_MILLISECONDS
import com.planto.utils.HOUR_TO_MILLISECONDS
import com.planto.utils.LocalLocale
import com.planto.utils.MINUTE_TO_MILLISECONDS
import com.planto.utils.MONTH_TO_MILLISECONDS
import com.planto.utils.YEAR_TO_MILLISECONDS
import com.planto.utils.date.DateDisplayFormat.ABSOLUTE
import com.planto.utils.date.DateDisplayFormat.COMPACT
import com.planto.utils.date.DateDisplayFormat.NORMAL
import com.planto.utils.date.DateDisplayFormat.NORMAL_RELATIVE
import com.planto.utils.date.DateDisplayFormat.RELATIVE_AGO_FUTURE
import com.planto.utils.date.DateDisplayFormat.SMART_RELATIVE
import com.planto.utils.date.Days.Companion.toDays
import com.planto.utils.isNull
import io.github.alirezajavan.shamsipicker.model.ShamsiDate
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Calendar
import kotlin.math.abs

enum class DateDisplayFormat {
	SMART_RELATIVE, COMPACT, NORMAL, NORMAL_RELATIVE, ABSOLUTE, RELATIVE_AGO_FUTURE
}

// A value equal or less than 0 for all fields means "without date"
data class SimpleDate(
	val day: Int = 0,
	val month: Int = 0,
	val year: Int = 0,
	val min: Int = -1,
	val hour: Int = -1,
	val type: SimpleDateType = SimpleDateType.Jalali
) : Comparable<Any> {

	fun isNow(includeTime: Boolean = false): Boolean =
		this.year == now.year && this.month == now.month && this.day == now.day && (!includeTime || this.hour == now.hour && this.min == now.min)

	fun toMillisecond(): Long {
		var time = 0L
		time += (this@SimpleDate.day * DAY_TO_MILLISECONDS)
		time += (this@SimpleDate.month * MONTH_TO_MILLISECONDS)
		time += (this@SimpleDate.year * YEAR_TO_MILLISECONDS)
		time += (this@SimpleDate.hour * HOUR_TO_MILLISECONDS)
		time += (this@SimpleDate.min * MINUTE_TO_MILLISECONDS)
		return time
	}

	fun isDateNone(): Boolean = day == 0 && month == 0 && year == 0

	operator fun minus(value: SimpleDate): SimpleDate = SimpleDate(
		this.day - value.day,
		this.month - value.month,
		this.year - value.year,
		this.min - value.min,
		this.hour - value.hour
	)

	operator fun plus(value: SimpleDate): SimpleDate = SimpleDate(
		this.day + value.day,
		this.month + value.month,
		this.year + value.year,
		this.min + value.min,
		this.hour + value.hour
	)

	fun stripTimeDetails(): SimpleDate = this.copy(min = -1, hour = -1)

	@Composable
	fun toDisplayString(
		format: DateDisplayFormat = SMART_RELATIVE,
		includeTime: Boolean = true,
		lowerRelatives: Boolean = false
	): String {
		if (isDateNone()) return stringResource(R.string.without_date)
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
							ChronoUnit.MONTHS.between(earlierDate, laterDate).toInt()
								.coerceAtLeast(1)
						val monthText = if (monthsDistance == 1) {
							stringResource(R.string.month)
						} else {
							stringResource(R.string.months)
						}
						" $dayMonth$separator$monthsDistance $monthText $suffix"
					}

					else -> {
						val yearsDistance = ChronoUnit.YEARS.between(earlierDate, laterDate).toInt()
							.coerceAtLeast(1)
						" $dayMonth ${this.year}$separator$yearsDistance ${stringResource(R.string.year)} $suffix"
					}
				}.removeSurrounding(separator)
			}

		}.let { if (lowerRelatives && isInThisWeek() && (format != COMPACT && format != ABSOLUTE)) it.lowercase() else it }
	}

	fun distanceInDays(value: SimpleDate = now): Int =
		abs(ChronoUnit.DAYS.between(toGregorianLocalDate(), value.toGregorianLocalDate())).toInt()

	fun isInThisWeek(): Boolean {
		val date = toGregorianLocalDate()
		val today = LocalDate.now()
		val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY))
		val weekEndExclusive = weekStart.plusDays(7)
		return !date.isBefore(weekStart) && date.isBefore(weekEndExclusive)
	}

	private fun toGregorianLocalDate(): LocalDate {
		val gregorianDate = if (type.isJalali()) {
			PersianDateConvertor.jalaliToGregorian(year, month, day)
		} else {
			intArrayOf(year, month, day)
		}
		return LocalDate.of(gregorianDate[0], gregorianDate[1], gregorianDate[2])
	}

	fun toJalali(): SimpleDate {
		val date = PersianDateConvertor.gregorianToJalali(this.year, this.month, this.day)
		return SimpleDate(date[0], date[1], date[2], this.min, this.hour, SimpleDateType.Jalali)
	}

	fun toGeorgian(): SimpleDate {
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

	fun isBefore(other: SimpleDate = now): Boolean {
		if (isDateNone() || other.isDateNone()) return false
		return toGregorianLocalDate().isBefore(other.toGregorianLocalDate())
	}

	fun isAfter(other: SimpleDate = now): Boolean {
		if (isDateNone() || other.isDateNone()) return false
		return toGregorianLocalDate().isAfter(other.toGregorianLocalDate())
	}

	@Composable
	fun getMonthName() = if (this.type.isJalali()) when (month) {
		1 -> stringResource(R.string.first_month_jalali)
		2 -> stringResource(R.string.second_month_jalali)
		3 -> stringResource(R.string.third_month_jalali)
		4 -> stringResource(R.string.fourth_month_jalali)
		5 -> stringResource(R.string.fifth_month_jalali)
		6 -> stringResource(R.string.sixth_month_jalali)
		7 -> stringResource(R.string.seventh_month_jalali)
		8 -> stringResource(R.string.eighth_month_jalali)
		9 -> stringResource(R.string.ninth_month_jalali)
		10 -> stringResource(R.string.tenth_month_jalali)
		11 -> stringResource(R.string.eleventh_month_jalali)
		12 -> stringResource(R.string.twelfth_month_jalali)
		else -> ""
	} else when (month) {
		1 -> stringResource(R.string.first_month_georgian)
		2 -> stringResource(R.string.second_month_georgian)
		3 -> stringResource(R.string.third_month_georgian)
		4 -> stringResource(R.string.fourth_month_georgian)
		5 -> stringResource(R.string.fifth_month_georgian)
		6 -> stringResource(R.string.sixth_month_georgian)
		7 -> stringResource(R.string.seventh_month_georgian)
		8 -> stringResource(R.string.eighth_month_georgian)
		9 -> stringResource(R.string.ninth_month_georgian)
		10 -> stringResource(R.string.tenth_month_georgian)
		11 -> stringResource(R.string.eleventh_month_georgian)
		12 -> stringResource(R.string.twelfth_month_georgian)
		else -> ""
	}

	fun hasTime(): Boolean = this.min >= 0 && this.hour >= 0
	fun getTime(): String =
		if (hasTime()) "${this.hour.takeIf { it > 9 } ?: "0${this.hour}"}:${this.min.takeIf { it > 9 } ?: "0${this.min}"}" else ""

	fun setTime(time: SimpleDate): SimpleDate = this.copy(
		min = time.min,
		hour = time.hour,
	)

	fun setTime(min: Int, hour: Int): SimpleDate = this.copy(
		min = min,
		hour = hour,
	)

	override fun compareTo(other: Any): Int = when {
		this.isDateNone() -> -2
		this.isAfter(other as SimpleDate) -> 1
		this.isBefore(other) -> -1
		else -> 0
	}

	override fun equals(other: Any?): Boolean {
		return other is SimpleDate && this.year == other.year && this.month == other.month && this.day == other.day && this.min == other.min && this.hour == other.hour
	}

	override fun toString(): String =
		"${this.year}/${this.month}/${this.day}  ${this.hour}:${this.min}"

	companion object {
		fun SimpleDate?.isDateNone(): Boolean = this.isNull() || (this?.day == 0 && month == 0 && year == 0)

		fun fromMillisecond(millisecond: Long): SimpleDate {
			val calendar = Calendar.getInstance().apply { timeInMillis = millisecond }
			return SimpleDate(
				year = calendar.get(Calendar.YEAR),
				month = calendar.get(Calendar.MONTH),
				day = calendar.get(Calendar.DAY_OF_MONTH),
				min = calendar.get(Calendar.MINUTE),
				hour = calendar.get(Calendar.HOUR_OF_DAY)
			)
		}

		fun ShamsiDate.toSimpleDate(): SimpleDate =
			SimpleDate(this.day, this.month, this.year, this.minute, this.hour)

		fun SimpleDate.toShamsiDate(): ShamsiDate =
			ShamsiDate(this.year, this.month, this.day, this.hour, this.min)

		val now: SimpleDate
			get() = Calendar.getInstance().let {
				SimpleDate(
					it.get(Calendar.DAY_OF_MONTH),
					(it.get(Calendar.MONTH) + 1),
					it.get(Calendar.YEAR),
					it.get(Calendar.MINUTE),
					it.get(Calendar.HOUR_OF_DAY)
				).toJalali()
			}

		val getNow = {
			Calendar.getInstance().let {
				fromMillisecond(it.timeInMillis).toJalali()
			}
		}

		val tomorrow: SimpleDate
			get() = Calendar.getInstance().let {
				it.timeInMillis += DAY_TO_MILLISECONDS
				SimpleDate(
					it.get(Calendar.DAY_OF_MONTH),
					(it.get(Calendar.MONTH) + 1),
					it.get(Calendar.YEAR),
					it.get(Calendar.MINUTE),
					it.get(Calendar.HOUR_OF_DAY)
				).toJalali()
			}

		val yesterday: SimpleDate
			get() = Calendar.getInstance().let {
				it.timeInMillis -= DAY_TO_MILLISECONDS
				SimpleDate(
					it.get(Calendar.DAY_OF_MONTH),
					(it.get(Calendar.MONTH) + 1),
					it.get(Calendar.YEAR),
					it.get(Calendar.MINUTE),
					it.get(Calendar.HOUR_OF_DAY)
				).toJalali()
			}
	}

	override fun hashCode(): Int {
		var result = day
		result = 31 * result + month
		result = 31 * result + year
		result = 31 * result + min
		result = 31 * result + hour
		result = 31 * result + type.hashCode()
		return result
	}

}
