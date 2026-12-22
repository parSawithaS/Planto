package com.planto.utils.simpleDate.helpers

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.planto.R
import com.planto.utils.simpleDate.SimpleDate

fun SimpleDate.getTime(): String =
	if (hasTime()) "${this.hour.takeIf { it > 9 } ?: "0${this.hour}"}:${this.min.takeIf { it > 9 } ?: "0${this.min}"}" else ""

fun SimpleDate.setTime(time: SimpleDate): SimpleDate = this.copy(
	min = time.min,
	hour = time.hour,
)

fun SimpleDate.setTime(min: Int, hour: Int): SimpleDate = this.copy(
	min = min,
	hour = hour,
)

@Composable
fun SimpleDate.getMonthName() = if (this.type.isJalali()) when (month) {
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