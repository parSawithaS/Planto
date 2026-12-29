package com.planto.ui.model.task

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.planto.R
import com.planto.domain.recurrence.Daily
import com.planto.domain.recurrence.Monthly
import com.planto.domain.recurrence.Recurrence
import com.planto.domain.recurrence.SelectedDates
import com.planto.domain.recurrence.Weekly
import com.planto.domain.recurrence.Yearly
import java.time.DayOfWeek

val OrderedWeekDays: List<DayOfWeek> = listOf(
	DayOfWeek.SATURDAY,
	DayOfWeek.SUNDAY,
	DayOfWeek.MONDAY,
	DayOfWeek.TUESDAY,
	DayOfWeek.WEDNESDAY,
	DayOfWeek.THURSDAY,
	DayOfWeek.FRIDAY
)

@Composable
fun DayOfWeek.toLocalizedLabel(): String = when (this) {
	DayOfWeek.SATURDAY -> stringResource(R.string.saturday)
	DayOfWeek.SUNDAY -> stringResource(R.string.sunday)
	DayOfWeek.MONDAY -> stringResource(R.string.monday)
	DayOfWeek.TUESDAY -> stringResource(R.string.tuesday)
	DayOfWeek.WEDNESDAY -> stringResource(R.string.wednesday)
	DayOfWeek.THURSDAY -> stringResource(R.string.thursday)
	DayOfWeek.FRIDAY -> stringResource(R.string.friday)
}

@Composable
fun Recurrence?.toSummaryString(): String {
	if (this == null) return stringResource(R.string.does_not_repeat)
	return when (val r = rule) {
		is Daily -> if (r.interval == 1) {
			stringResource(R.string.every_day)
		} else {
			stringResource(R.string.repeat_summary_daily, r.interval)
		}

		is Weekly -> {
			if (r.interval == 1 && r.days.size == 7) {
				stringResource(R.string.every_day)
			} else {
				val sortedDays = OrderedWeekDays.filter { it in r.days }
				val dayNames = sortedDays.map { it.toLocalizedLabel() }.joinToString(", ")
				if (r.interval == 1) {
					stringResource(R.string.repeat_summary_weekly, dayNames)
				} else {
					stringResource(R.string.repeat_summary_weekly_interval, r.interval, dayNames)
				}
			}
		}

		is Monthly -> if (r.interval == 1) {
			stringResource(R.string.every_month)
		} else {
			stringResource(R.string.repeat_summary_monthly, r.interval)
		}

		is Yearly -> if (r.interval == 1) {
			stringResource(R.string.every_year)
		} else {
			stringResource(R.string.repeat_summary_yearly, r.interval)
		}

		is SelectedDates -> if (r.dates.size == 1) {
			stringResource(R.string.repeat_summary_single_date)
		} else {
			stringResource(R.string.repeat_summary_dates, r.dates.size)
		}
	}
}
