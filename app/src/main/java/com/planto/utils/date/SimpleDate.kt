package com.planto.utils.date

import android.os.Parcelable
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.planto.R
import com.planto.utils.DAY_TO_MILLISECONDS
import com.planto.utils.HOUR_TO_MILLISECONDS
import com.planto.utils.MINUTE_TO_MILLISECONDS
import com.planto.utils.MONTH_TO_MILLISECONDS
import com.planto.utils.YEAR_TO_MILLISECONDS
import com.planto.utils.date.Days.Companion.toDays
import io.github.alirezajavan.shamsipicker.model.ShamsiDate
import kotlinx.parcelize.Parcelize
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt

// A value equal or less than 0 for all fields means "without date"
@Parcelize
data class SimpleDate(
	val day: Int = 0,
	val month: Int = 0,
	val year: Int = 0,
	val min: Int = -1,
	val hour: Int = -1,
	val type: SimpleDateType = SimpleDateType.Jalali
) : Parcelable, Comparable<Any> {

	fun isNow(includeTime: Boolean = false): Boolean =
		this.year == now.year && this.month == now.month && this.day == now.day && if (includeTime) this.hour == now.hour && this.min == now.min else true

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
	fun toDisplayString(exactDate: Boolean = false, includeTime: Boolean = true): String {
		val absDistance = abs(this.toMillisecond() - now.toMillisecond())
		val dayMonth = " ${this.day} ${this.getMonthName()}"
		val separator = "  "
		val suffix =
			if (this.isAfter(now)) stringResource(R.string.later) else stringResource(R.string.ago)
		val time = if (includeTime && hasTime()) getTime() else ""

		return when {
			exactDate -> "${this.year}/${this.month}/${this.day}$separator$time"
			isNow() -> "${stringResource(R.string.today)}$separator$time"
			this == yesterday.stripTimeDetails() -> "${stringResource(R.string.yesterday)}$separator$time"
			this == tomorrow.stripTimeDetails() -> "${stringResource(R.string.tomorrow)}$separator$time"
			this.isInThisWeek() -> "$dayMonth$separator${this.day.toDays().toDayName()}"
			absDistance < MONTH_TO_MILLISECONDS -> {
				val weeksDistance = (distanceInDays() % 7)
				val weekText = if (weeksDistance > 1) stringResource(R.string.weeks) else stringResource(R.string.month)
				"$dayMonth$separator$weeksDistance $weekText $suffix"
			}

			absDistance < YEAR_TO_MILLISECONDS -> {
				val monthsDistance = (distanceInDays() % 30f).roundToInt()
				val monthText = if (monthsDistance > 1) stringResource(R.string.months) else stringResource(R.string.month)
				"$dayMonth$separator$monthsDistance $monthText $suffix"
			}

			absDistance > YEAR_TO_MILLISECONDS -> {
				val yearsDistance = round(distanceInDays() % 365f)
				"$dayMonth ${this.year}$separator$yearsDistance ${stringResource(R.string.year)} $suffix"
			}

			else -> stringResource(R.string.unknown_date)
		}.removeSurrounding(separator)
	}

	fun distanceInDays(value: SimpleDate = now) =
		abs((this.toMillisecond() - value.toMillisecond()) / DAY_TO_MILLISECONDS).toInt()

	fun isInThisWeek(): Boolean {
		val currentDay = now.day.toDays()
		val thisDay = this.day.toDays()
		val distance = distanceInDays()
		val weekDaysDistance = abs(currentDay.toInt() - thisDay.toInt())

		// Two dates can't be in the same week if their distance is more than 6 days or
		// their date distance is not equal to their week days distance
		return distance <= 6 && distance == weekDaysDistance
	}

	fun toJalali(): SimpleDate {
		val date = PersianDateConvertor.gregorianToJalali(this.year, this.month, this.day)
		return SimpleDate(date[0], date[1], date[2], this.min, this.hour, SimpleDateType.Jalali)
	}

	fun toGeorgian(): SimpleDate {
		val date = PersianDateConvertor.jalaliToGregorian(this.year, this.month, this.day)
		return SimpleDate(
			year = date[0], month = date[1], day = date[2], min = this.min, hour = this.hour, type= SimpleDateType.Georgian
		)
	}

	fun isBefore(other: SimpleDate = now): Boolean =
		this.toMillisecond() < other.toMillisecond() && !isDateNone()

	fun isAfter(other: SimpleDate = now): Boolean =
		this.toMillisecond() > other.toMillisecond() || isDateNone()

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

	override fun compareTo(other: Any): Int = when {
		this.isDateNone() -> -2
		this.isAfter(other as SimpleDate) -> 1
		this.isBefore(other) -> -1
		else -> 0
	}

	override fun toString(): String =
		"${this.year}/${this.month}/${this.day}  ${this.hour}:${this.min}"

	companion object {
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

}
