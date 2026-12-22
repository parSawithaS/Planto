package com.planto.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.simpleDate.SimpleDate
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.stripTimeDetails
import com.planto.utils.simpleDate.helpers.toShamsiDate
import com.planto.utils.simpleDate.helpers.toSimpleDate
import io.github.alirezajavan.shamsipicker.calendar.CalendarType
import io.github.alirezajavan.shamsipicker.model.ShamsiDatePickerConfig
import io.github.alirezajavan.shamsipicker.model.ShamsiDatePickerStyle
import io.github.alirezajavan.shamsipicker.model.ShamsiTime
import io.github.alirezajavan.shamsipicker.model.ShamsiTimePickerConfig
import io.github.alirezajavan.shamsipicker.ui.ShamsiDatePickerDialog
import io.github.alirezajavan.shamsipicker.ui.ShamsiTimePickerDialog

@Composable
fun DatePickerDialog(
	initialDate: SimpleDate = now.stripTimeDetails(),
	onChooseDate: (SimpleDate) -> Unit,
	onDismiss: () -> Unit
) {
	ShamsiDatePickerDialog(
		onConfirm = {
			onChooseDate(it.toSimpleDate())
		},
		onDismiss = onDismiss,
		config = ShamsiDatePickerConfig(
			initialDate = initialDate.toShamsiDate(),
			style = ShamsiDatePickerStyle.Calendar,
			calendarType = CalendarType.Shamsi
		),
	)
}

@Composable
fun TimePickerDialog(
	initialTime: SimpleDate = now,
	onChooseTime: (SimpleDate) -> Unit,
	onDismiss: () -> Unit
) {
	ShamsiTimePickerDialog(
		onConfirm = {
			onChooseTime(SimpleDate(hour = it.hour, min = it.minute))
		},
		onDismiss = onDismiss,
		config = ShamsiTimePickerConfig(
			initialTime = ShamsiTime(hour = initialTime.hour, minute = initialTime.min),
			calendarType = CalendarType.Shamsi
		),
	)
}

@Preview
@Composable
private fun DatePickerDialogPreview() {
	PlantoTheme {
		DatePickerDialog(
			onChooseDate = {},
			onDismiss = {}
		)
	}
}