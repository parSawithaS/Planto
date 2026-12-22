package com.planto.utils.simpleDate.helpers

import com.planto.utils.DAY_TO_MILLISECONDS
import com.planto.utils.simpleDate.SimpleDate
import java.util.Calendar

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