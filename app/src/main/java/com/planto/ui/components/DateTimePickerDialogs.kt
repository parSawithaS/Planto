package com.planto.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.text.util.LocalePreferences
import com.planto.utils.date.SimpleDate
import com.planto.utils.date.SimpleDate.Companion.toShamsiDate
import com.planto.utils.date.SimpleDate.Companion.toSimpleDate
import io.github.alirezajavan.shamsipicker.calendar.CalendarType
import io.github.alirezajavan.shamsipicker.model.ShamsiDate
import io.github.alirezajavan.shamsipicker.model.ShamsiDatePickerConfig
import io.github.alirezajavan.shamsipicker.model.ShamsiDatePickerStyle
import io.github.alirezajavan.shamsipicker.model.ShamsiTime
import io.github.alirezajavan.shamsipicker.model.ShamsiTimePickerConfig
import io.github.alirezajavan.shamsipicker.ui.ShamsiDatePickerDialog
import io.github.alirezajavan.shamsipicker.ui.ShamsiTimePickerDialog
import kotlin.math.min

@Composable
fun DatePickerDialog(initialDate: SimpleDate = SimpleDate.now.stripTimeDetails(), onChooseDate: (SimpleDate) -> Unit, onDismiss: () -> Unit) {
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
fun TimePickerDialog(initialTime: SimpleDate = SimpleDate.now, onChooseTime: (SimpleDate) -> Unit, onDismiss: () -> Unit) {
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