package com.planto.ui.model.task

import com.planto.R

enum class TaskDateFilter {
	AllDates,
	Overdue,
	Today,
	Upcoming,
	Past,
	NoDate;

	fun getLabelRes() = when (this) {
		AllDates -> R.string.all_dates
		Overdue -> R.string.overdue
		Today -> R.string.today
		Upcoming -> R.string.upcoming
		Past -> R.string.past
		NoDate -> R.string.no_date
	}
}

